package com.abhi.saarthi.wealth.scheduler;

import com.abhi.saarthi.wealth.repository.AssetRepository;
import com.abhi.saarthi.wealth.service.SnapshotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Records a net-worth snapshot for every user with assets, so the trend line fills in
 * even when nobody opens the dashboard.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "wealth.snapshot", name = "enabled", havingValue = "true", matchIfMissing = true)
public class SnapshotScheduler {

    private final AssetRepository assetRepository;
    private final SnapshotService snapshotService;

    @Scheduled(cron = "${wealth.snapshot.cron:0 0 6 1 * *}", zone = "Asia/Kolkata")
    public void captureAll() {
        var usernames = assetRepository.findActiveUsernames();
        log.info("Capturing net-worth snapshots for {} users", usernames.size());
        for (String username : usernames) {
            try {
                snapshotService.capture(username);
            } catch (RuntimeException ex) {
                log.error("Snapshot failed for {}", username, ex);
            }
        }
    }
}
