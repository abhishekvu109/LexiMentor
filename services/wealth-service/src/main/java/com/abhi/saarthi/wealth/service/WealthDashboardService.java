package com.abhi.saarthi.wealth.service;

import com.abhi.saarthi.wealth.dto.dashboard.ProjectionPoint;
import com.abhi.saarthi.wealth.dto.dashboard.Recommendation;
import com.abhi.saarthi.wealth.dto.dashboard.SurplusPlan;
import com.abhi.saarthi.wealth.dto.dashboard.WealthDashboardDTO;

import java.util.List;

public interface WealthDashboardService {
    WealthDashboardDTO dashboard(String username, int projectionYears);

    List<Recommendation> recommendations(String username);

    SurplusPlan surplusPlan(String username);

    List<ProjectionPoint> projection(String username, int years);
}
