package dev.practice.banking.limit;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

interface LimitRepository extends JpaRepository<LimitRequest, Long> {
    List<LimitRequest> findByStatusOrderByIdAsc(LimitRequest.Status status);
}
