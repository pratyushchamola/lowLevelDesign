package RateLimiter.models;

public class MatchedRule<T> {
    T limiter;
    RateLimitRule rule;

    public MatchedRule(T limiter, RateLimitRule rule){
        this.limiter = limiter;
        this.rule = rule;
    }

    public RateLimitRule getRule() {
        return rule;
    }

    public void setRule(RateLimitRule rule) {
        this.rule = rule;
    }

    public T getLimiter() {
        return limiter;
    }

    public void setLimiter(T limiter) {
        this.limiter = limiter;
    }
}
