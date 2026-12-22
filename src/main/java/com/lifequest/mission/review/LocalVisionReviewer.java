package com.lifequest.mission.review;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Service
public class LocalVisionReviewer {
    private final ObjectMapper json;
    private final URI endpoint;
    private final String model;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(4)).build();

    public LocalVisionReviewer(ObjectMapper json,
            @Value("${app.proof.verification.url:http://localhost:11434/api/generate}") String endpoint,
            @Value("${app.proof.verification.model:gemma3:4b}") String model) {
        this.json = json;
        this.endpoint = URI.create(endpoint);
        this.model = model;
    }

    public ProofReviewService.Verdict evaluate(ProofReviewService.Input input) {
        List<String> images;
        try {
            images = images(input.fileType(), input.content());
        } catch (IOException | IllegalArgumentException ex) {
            return new ProofReviewService.Verdict("REVIEW",
                    "This file could not be fully inspected automatically. A reviewer must check it.", "");
        }
        if (images.isEmpty()) {
            return new ProofReviewService.Verdict("REVIEW",
                    "The PDF has more than six pages. A reviewer must inspect the full document.", "");
        }

        String prompt = """
                Review the attached evidence for a learning mission.
                Goal: %s
                Category: %s
                Mission: %s
                Requirements: %s

                Inspect all supplied pages or images. Decide APPROVE only when the visible work
                directly demonstrates the mission requirements. A title, filename, claim of completion,
                or unrelated material is insufficient. Decide REJECT when the work clearly does not
                meet the requirements. Decide REVIEW when the evidence is unclear, incomplete,
                unreadable, or requires running code or checking facts you cannot observe.
                Give concise, specific feedback explaining what is present and what is missing.
                Describe the visible evidence in the evidence field. Return the requested JSON.
                """.formatted(input.goal(), input.category(), input.title(), input.description());

        Map<String, Object> schema = Map.of(
                "type", "object",
                "properties", Map.of(
                        "decision", Map.of("type", "string", "enum", List.of("APPROVE", "REJECT", "REVIEW")),
                        "reason", Map.of("type", "string"),
                        "evidence", Map.of("type", "string")),
                "required", List.of("decision", "reason", "evidence"));
        Map<String, Object> body = Map.of("model", model, "prompt", prompt, "images", images,
                "format", schema, "stream", false, "options", Map.of("temperature", 0));

        try {
            HttpRequest request = HttpRequest.newBuilder(endpoint)
                    .timeout(Duration.ofMinutes(3))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body))).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) throw new IllegalStateException("Model unavailable");
            Map<?, ?> envelope = json.readValue(response.body(), Map.class);
            if (!Boolean.TRUE.equals(envelope.get("done")) || !(envelope.get("response") instanceof String output)) {
                throw new IllegalStateException("Incomplete model response");
            }
            Map<?, ?> result = json.readValue(output, Map.class);
            String decision = result.get("decision") instanceof String v ? v : "REVIEW";
            String reason = result.get("reason") instanceof String v ? v : "";
            String evidence = result.get("evidence") instanceof String v ? v : "";
            if (!List.of("APPROVE", "REJECT", "REVIEW").contains(decision) || reason.isBlank()
                    || ("APPROVE".equals(decision) && evidence.isBlank())) {
                return new ProofReviewService.Verdict("REVIEW", "The model could not establish completion. A reviewer must check it.", "");
            }
            return new ProofReviewService.Verdict(decision, reason, evidence);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Review interrupted", ex);
        } catch (IOException ex) {
            throw new IllegalStateException("Model unavailable", ex);
        }
    }

    private List<String> images(String type, byte[] content) throws IOException {
        List<String> result = new ArrayList<>();
        if ("application/pdf".equals(type)) {
            try (PDDocument document = Loader.loadPDF(content)) {
                int count = document.getNumberOfPages();
                if (count < 1 || count > 6) return List.of();
                PDFRenderer renderer = new PDFRenderer(document);
                renderer.setSubsamplingAllowed(true);
                for (int i = 0; i < count; i++) {
                    var box = document.getPage(i).getCropBox();
                    float width = box.getWidth(), height = box.getHeight();
                    if (width <= 0 || height <= 0) throw new IllegalArgumentException("Invalid page size");
                    float scale = Math.min(2f, Math.min(1600f / width, 1600f / height));
                    result.add(encode(renderer.renderImage(i, scale, ImageType.RGB)));
                }
            }
            return result;
        }
        try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(content))) {
            if (stream == null) throw new IllegalArgumentException("Unsupported image");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IllegalArgumentException("Unsupported image");
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream, true, true);
                int longest = Math.max(reader.getWidth(0), reader.getHeight(0));
                int sample = Math.max(1, (longest + 1599) / 1600);
                var params = reader.getDefaultReadParam();
                params.setSourceSubsampling(sample, sample, 0, 0);
                result.add(encode(reader.read(0, params)));
            } finally {
                reader.dispose();
            }
        }
        return result;
    }

    private String encode(BufferedImage image) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!ImageIO.write(image, "png", output)) throw new IOException("Could not encode image");
        return Base64.getEncoder().encodeToString(output.toByteArray());
    }
}
