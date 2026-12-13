package RateLimiter.models;

public class RateLimitResult {
    private boolean allowed=true;
    private long retryAfterSeconds;
    private String violatedRuleId;

    public RateLimitResult(boolean allowed, long retryAfterSeconds, String violatedRuleId){
        this.allowed = allowed;
        this.retryAfterSeconds = retryAfterSeconds;
        this.violatedRuleId = violatedRuleId;
    }

    public boolean isAllowed() {
        return allowed;
    }

    public void setAllowed(boolean allowed) {
        this.allowed = allowed;
    }

    public long getRetryAfterSeconds() {
        return retryAfterSeconds;
    }

    public void setRetryAfterSeconds(long retryAfterSeconds) {
        this.retryAfterSeconds = retryAfterSeconds;
    }

    public String getViolatedRuleId() {
        return violatedRuleId;
    }

    public void setViolatedRuleId(String violatedRuleId) {
        this.violatedRuleId = violatedRuleId;
    }
}
