
package com.lifequest.progress;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProgressService {

    private final UserProgressRepository progressRepository;
    private final XpTransactionRepository transactionRepository;

    public ProgressService(
            UserProgressRepository progressRepository,
            XpTransactionRepository transactionRepository
    ) {
        this.progressRepository = progressRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void awardXp(
            String email,
            Long submissionId,
            int xp
    ) {
        // Prevent duplicate XP.
        if (transactionRepository.existsBySubmissionId(submissionId)) {
            return;
        }

        UserProgress progress = progressRepository
                .findByOwnerEmail(email)
                .orElseGet(() -> new UserProgress(email));

        progress.addXp(xp);
        progressRepository.save(progress);

        transactionRepository.save(
                new XpTransaction(email, submissionId, xp)
        );
    }

    public int getTotalXp(String email) {
        return progressRepository.findByOwnerEmail(email)
                .map(UserProgress::getTotalXp)
                .orElse(0);
    }
}
