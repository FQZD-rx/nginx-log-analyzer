package negix_project;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Statistics {
    // ===== 计数器 =====
    private long pv = 0;              // 总访问量（有效行数）
    private long totalBytes = 0;      // 总流量

    // ===== 分组容器 =====
    private final Map<String, Long> ipCount     = new HashMap<>();  // IP → 次数
    private final Map<String, Long> urlCount    = new HashMap<>();  // URL → 次数
    private final Map<Integer, Long> statusCount = new HashMap<>(); // 状态码 → 次数
    private final long[] hourCount = new long[24];                  // 24 小时桶

    // ===== 方法 =====
    public void add(LogEntry e) {
        if(e == null){
            return;
        }
        pv++;
        totalBytes += e.getBytes();
        ipCount.merge(e.getIp(),1L,Long::sum);
        urlCount.merge(e.getUrl(),1L,Long::sum);
        statusCount.merge(e.getStatus(),1L,Long::sum);
        hourCount[e.getHour()]++;
    }// 累加一条
    //get方法
    public long getPv(){return pv;}
    public long getUv(){return ipCount.size();}
    public long getTotalBytes(){return totalBytes;}
    public Map<String, Long> getIpCount(){return ipCount;}
    public Map<String, Long> getUrlCount(){return urlCount;}
    public Map<Integer, Long> getStatusCount(){return statusCount;}
    public long[] getHourCount(){return hourCount;}
    public void merge(Statistics other) {
        this.pv += other.getPv();
        this.totalBytes += other.getTotalBytes();
        other.ipCount.forEach((s, aLong)->{this.ipCount.merge(s,aLong,Long::sum);});
        other.urlCount.forEach((s, aLong)->{this.urlCount.merge(s,aLong,Long::sum);});
        other.statusCount.forEach((s, aLong)->{this.statusCount.merge(s,aLong,Long::sum);});
        for (int i = 0; i < this.hourCount.length; i++) {
            this.hourCount[i] += other.hourCount[i];
        }
    } // 合并（多线程用）
    //topN
    public static List<Map.Entry<String,Long>> topN( Map<String,Long> map,int n){
        return map.entrySet().stream().sorted(( o1, o2)-> {int result =  Long.compare(o2.getValue(), o1.getValue());
        result = result==0?o2.getKey().compareTo(o1.getKey()):result;
        return result;}
        ).limit(n).collect(Collectors.toList());

    }
}
