package RateLimiter.models;

public class RequestMetaData {
    private String userId;
    private String userIp;
    private String resourcePath;
    private int tokenRequested;

    public RequestMetaData(String userId, String userIp, String resourcePath, int tokenRequested){
        this.userId = userId;
        this.userIp = userIp;
        this.resourcePath = resourcePath;
        this.tokenRequested = tokenRequested;
    }

    public String getUserId(){
        return userId;
    }

    public void setUserId(String userId){
        this.userId = userId;
    }

    public String getUserIp() {
        return userIp;
    }

    public void setUserIp(String userIp) {
        this.userIp = userIp;
    }

    public String getResourcePath() {
        return resourcePath;
    }

    public void setResourcePath(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    public int getTokenRequested(){
        return tokenRequested;
    }

    public void setTokenRequested(int tokenRequested){
        this.tokenRequested = tokenRequested;
    }
}
