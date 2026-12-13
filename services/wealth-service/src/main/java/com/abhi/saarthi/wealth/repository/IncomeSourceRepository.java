package com.abhi.saarthi.wealth.repository;

import com.abhi.saarthi.wealth.entities.IncomeSource;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IncomeSourceRepository extends JpaRepository<IncomeSource, Long>, JpaSpecificationExecutor<IncomeSource> {
    Optional<IncomeSource> findByRefId(long refId);

    List<IncomeSource> findByUsernameAndStatus(String username, int status);
}
