package dev.practice.banking.orders;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface FillRepository extends JpaRepository<Fill, Long> {
    Optional<Fill> findByOrderIdAndExecutionRef(long orderId, String executionRef);
    List<Fill> findByOrderIdOrderByIdAsc(long orderId);
}
