
package com.queuesathi.queuesathi;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface QueueTokenRepository
        extends JpaRepository<QueueToken, Long> {

    long countByServiceAndTokenNumberLessThanAndStatusIn(
        String service,
        int tokenNumber,
        List<String> statuses
    );

    Optional<QueueToken>
    findFirstByServiceAndStatusOrderByTokenNumberAsc(
        String service,
        String status
    );

    Optional<QueueToken> findByTokenNumber(int tokenNumber);

    Optional<QueueToken> findTopByOrderByTokenNumberDesc();

    List<QueueToken> findAllByServiceOrderByTokenNumberAsc(
        String service
    );

    long countByServiceAndStatus(
        String service,
        String status
    );
}
