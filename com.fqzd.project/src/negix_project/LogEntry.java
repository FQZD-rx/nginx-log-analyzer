package negix_project;

public class LogEntry {
    private String ip;           // 客户端 IP
    private String time;         // 原始时间字符串
    private int hour;            // 解析出的小时（0-23）← 小时趋势要用
    private String method;       // GET / POST
    private String url;          // 请求路径
    private int status;          // 状态码
    private long bytes;          // 响应字节
    private String ua;// user-agent
    public LogEntry(){}
    public LogEntry(String ip,String time,int hour,String method,String url,int status,long bytes,String ua){
        this.ip = ip;
        this.time = time;
        this.hour = hour;
        this.method = method;
        this.url = url;
        this.status = status;
        this.bytes = bytes;
        this.ua = ua;
    }
    public void setIp(String ip) {
        this.ip = ip;
    }
    public String getIp() {
        return ip;
    }
    public void setTime(String time) {
        this.time = time;
    }
    public String getTime() {
        return time;
    }
    public void setHour(int hour) {
        this.hour = hour;
    }
    public int getHour() {
        return hour;
    }
    public void setMethod(String method) {
        this.method = method;
    }
    public String getMethod() {
        return method;
    }
    public void setUrl(String url) {
        this.url = url;
    }
    public String getUrl() {
        return url;
    }
    public void setStatus(int status) {
        this.status = status;
    }
    public int getStatus() {
        return status;
    }
    public void setBytes(long bytes) {
        this.bytes = bytes;
    }
    public long getBytes() {
        return bytes;
    }
    public void setUa(String ua) {
        this.ua = ua;
    }
    public String getUa() {
        return ua;
    }
    @Override
    public String toString() {
        return String.format("LogEntry{ip=%s, hour=%d, method=%s, url=%s, status=%d, bytes=%d}",
                ip, hour, method, url, status, bytes);
    }
}