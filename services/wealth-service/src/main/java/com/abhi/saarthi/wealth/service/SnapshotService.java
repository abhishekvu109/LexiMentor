package com.abhi.saarthi.wealth.service;

import com.abhi.saarthi.wealth.dto.NetWorthSnapshotDTO;

import java.time.LocalDate;
import java.util.List;

public interface SnapshotService {
    /** Records (or refreshes) today's net-worth snapshot. */
    NetWorthSnapshotDTO capture(String username);

    List<NetWorthSnapshotDTO> history(String username, LocalDate from, LocalDate to);
}
