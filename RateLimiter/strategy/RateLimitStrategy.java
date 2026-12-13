package RateLimiter.strategy;

import RateLimiter.models.RateLimitResult;
import RateLimiter.models.RateLimitRule;
import RateLimiter.models.RequestMetaData;

import java.util.List;

public interface RateLimitStrategy {
    RateLimitResult isValid(RequestMetaData requestMetaData, List<RateLimitRule> rateLimitRules);
}
