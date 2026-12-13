package com.abhi.saarthi.wealth.repository;

import com.abhi.saarthi.wealth.entities.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Long>, JpaSpecificationExecutor<Asset> {
    Optional<Asset> findByRefId(long refId);

    List<Asset> findByUsernameAndStatus(String username, int status);

    List<Asset> findByGoalRefId(Long goalRefId);

    @Query("select distinct a.username from Asset a where a.status = 1")
    List<String> findActiveUsernames();
}
