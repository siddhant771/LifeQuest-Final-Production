# Local proof verification

The backend queues uploaded proof for a local Ollama vision model. The worker
checks visible evidence against the mission and goal. Clear approvals award XP
once. Rejections include feedback. Unclear evidence stays pending for a human
reviewer. A model cannot establish authorship or prove that code actually runs.

## Setup

1. Install Ollama on the backend host and start it.
2. Download the vision model with `ollama pull gemma3:4b`.
3. Start the backend with `./mvnw spring-boot:run` or
   `.\mvnw.cmd spring-boot:run` on Windows.

The default endpoint is `http://localhost:11434/api/generate`. Override
`app.proof.verification.url` and `app.proof.verification.model` if your
deployment uses a different local Ollama address or vision model. A container
must use an address reachable from inside the container.

The worker retries after a temporary model outage. Files that cannot be
fully inspected, including PDFs over six pages, remain pending for review.
PNG and JPEG are supported by the standard image reader. WebP may require
human review when no compatible image reader is installed.

The Android mission screen refreshes pending results while open. Approval
and XP are stored in the database. Existing submissions with attachments are
queued by the migration. Test with representative real evidence before
using automatic approval in production.
