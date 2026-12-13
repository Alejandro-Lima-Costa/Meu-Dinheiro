package com.meudinheiro.repository;

import com.meudinheiro.model.BudgetGoal;
import com.meudinheiro.model.TransactionCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BudgetGoalRepository extends JpaRepository<BudgetGoal, String> {
    Optional<BudgetGoal> findByCategory(TransactionCategory category);
}
