package com.abhi.saarthi.wealth.repository;

import com.abhi.saarthi.wealth.entities.NetWorthSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface NetWorthSnapshotRepository extends JpaRepository<NetWorthSnapshot, Long> {
    Optional<NetWorthSnapshot> findByUsernameAndSnapshotDate(String username, LocalDate snapshotDate);

    List<NetWorthSnapshot> findByUsernameAndSnapshotDateBetweenOrderBySnapshotDateAsc(String username, LocalDate from, LocalDate to);

    Optional<NetWorthSnapshot> findFirstByUsernameAndSnapshotDateBeforeOrderBySnapshotDateDesc(String username, LocalDate before);
}
