package com.abhi.saarthi.wealth.service.engine.rules;

import com.abhi.saarthi.wealth.dto.dashboard.Recommendation;
import com.abhi.saarthi.wealth.service.engine.WealthContext;

import java.util.List;

/**
 * One piece of planning logic. Add a new @Component implementing this and it is picked up automatically.
 */
public interface RecommendationRule {
    List<Recommendation> evaluate(WealthContext ctx);
}
