package RateLimiter.strategy;

import RateLimiter.models.MatchedRule;
import RateLimiter.models.RateLimitResult;
import RateLimiter.models.RateLimitRule;
import RateLimiter.models.RequestMetaData;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import static RateLimiter.models.RuleType.GLOBAL;
import static RateLimiter.models.RuleType.USER;
import static RateLimiter.models.RuleType.IP;


public class FixedWindowCounterStrategy implements RateLimitStrategy  {

    static class FixedWindow {
        private final String key;
        private long currentWindowId;
        private long currentCount;
        private final ReentrantLock lock = new ReentrantLock();

        public FixedWindow(String key){
            this.key = key;
        }

        public boolean tryConsume(long now, long windowMillis, long limit, int required){
            lock.lock();
            try {
                long windowId = now / windowMillis;

                if(windowId > currentWindowId){
                    currentWindowId = windowId;
                    currentCount = 0;
                }else if (windowId < currentWindowId){
                    currentWindowId = windowId;
                }

                if(currentCount + required <= limit){
                    currentCount += required;
                    return true;
                }
                return false;
            }finally {
                lock.unlock();
            }
        }

        public void rollback(int required){
            lock.lock();
            try{
                currentCount = Math.max(0, currentCount - required);
            }finally {
                lock.unlock();
            }
        }

        public long calculateRetryAfterSeconds(long now, long windowMillis){
            lock.lock();
            try {
                long nextWindowStartTime = (currentWindowId + 1) * windowMillis;
                long waitMillis = nextWindowStartTime - now;
                return Math.max(1, (long) Math.ceil(waitMillis / 1000.0));
            }finally {
                lock.unlock();
            }
        }

        public String getKey(){
            return key;
        }
    }

    private final long windowMillis;
    private final ConcurrentHashMap<String, FixedWindow> map = new ConcurrentHashMap<>();

    public FixedWindowCounterStrategy(long windowMillis) {
        this.windowMillis = windowMillis;
    }

    @Override
    public RateLimitResult isValid(RequestMetaData requestMetaData, List<RateLimitRule> rules){
        long now = System.currentTimeMillis();
        int required = requestMetaData.getTokenRequested();

        List<MatchedRule<FixedWindow>> matchedRules = getMatchedRules(requestMetaData, rules);
        List<MatchedRule<FixedWindow>> consumedRules = new ArrayList<>();

        for(MatchedRule<FixedWindow> matched : matchedRules){
            FixedWindow window = matched.getLimiter();
            RateLimitRule rule = matched.getRule();

            if(window.tryConsume(now, windowMillis, rule.getCapacity(), required)){
                consumedRules.add(matched);
            }else{
                // rollback
                for(MatchedRule<FixedWindow> consumed : consumedRules){
                    consumed.getLimiter().rollback(required);
                }

                long retryAfter = window.calculateRetryAfterSeconds(now, windowMillis);
                return new RateLimitResult(false, retryAfter, window.getKey());
            }
        }

        return new RateLimitResult(true, 0, null);
    }

    private List<MatchedRule<FixedWindow>> getMatchedRules(RequestMetaData requestMetaData, List<RateLimitRule> rules){
        List<MatchedRule<FixedWindow>> matched = new ArrayList<>();
        for(RateLimitRule rule : rules){
            String key = getnerateKey(requestMetaData, rule);
            if(key != null){
                FixedWindow window = map.computeIfAbsent(key, FixedWindow::new);
                matched.add(new MatchedRule<>(window, rule));
            }
        }
        return matched;
    }

    private String getnerateKey(RequestMetaData requestMetaData, RateLimitRule rateLimitRule){
        switch (rateLimitRule.getRuleType()){
            case GLOBAL : return "global";
            case USER : return requestMetaData.getUserId() != null ? "user#" + requestMetaData.getUserId() : null;
            case IP : return requestMetaData.getUserIp() != null ? "ip#" + requestMetaData.getUserIp() : null;
            case RESOURCE: return requestMetaData.getResourcePath() != null && requestMetaData.getResourcePath().equals(rateLimitRule.getTargetPattern()) ? "resource#" + requestMetaData.getResourcePath() : null;
            default: return null;
        }
    }
}
