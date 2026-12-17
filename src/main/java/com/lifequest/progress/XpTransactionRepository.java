
package com.lifequest.progress;

import org.springframework.data.jpa.repository.JpaRepository;

public interface XpTransactionRepository
        extends JpaRepository<XpTransaction, Long> {

    boolean existsBySubmissionId(Long submissionId);
}
