package com.abhi.saarthi.wealth.repository;

import com.abhi.saarthi.wealth.entities.Liability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LiabilityRepository extends JpaRepository<Liability, Long>, JpaSpecificationExecutor<Liability> {
    Optional<Liability> findByRefId(long refId);

    List<Liability> findByUsernameAndStatus(String username, int status);
}
