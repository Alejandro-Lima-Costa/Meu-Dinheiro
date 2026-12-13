package com.meudinheiro.repository;

import com.meudinheiro.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {
    List<Transaction> findAllByOrderByDateDesc();
    List<Transaction> findByDateBetweenOrderByDateDesc(LocalDate start, LocalDate end);
}
