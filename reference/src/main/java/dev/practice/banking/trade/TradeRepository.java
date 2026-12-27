package dev.practice.banking.trade;

import org.springframework.data.jpa.repository.JpaRepository;

interface TradeRepository extends JpaRepository<Trade, Long> {}
