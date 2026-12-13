package com.abhi.saarthi.wealth.repository;

import com.abhi.saarthi.wealth.entities.FinancialGoal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FinancialGoalRepository extends JpaRepository<FinancialGoal, Long>, JpaSpecificationExecutor<FinancialGoal> {
    Optional<FinancialGoal> findByRefId(long refId);

    List<FinancialGoal> findByUsernameAndStatus(String username, int status);
}
