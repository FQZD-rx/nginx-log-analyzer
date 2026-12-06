package negix_project;

import java.io.*;
import java.util.Map;

public class ReportWriter {
    public static void print(CountResult result,long costMs) {
        Statistics s = result.getStats();

        System.out.println("========== 日志分析报告 ==========");
        System.out.printf("总行数：%,d%n", result.getTotalLines());
        System.out.printf("有效行：%,d%n", s.getPv());
        System.out.printf("坏  行：%,d%n", result.getBadLines());
        System.out.printf("耗  时：%,d ms%n%n", costMs);

        System.out.println("【基础指标】");
        System.out.printf("PV（总访问量）  ：%,d%n", s.getPv());
        System.out.printf("UV（独立 IP）   ：%,d%n", s.getUv());
        System.out.printf("总流量          ：%.2f MB%n", s.getTotalBytes() / 1024.0 / 1024.0);
        System.out.printf("平均响应大小    ：%,d 字节%n%n",
                s.getPv() == 0 ? 0 : s.getTotalBytes() / s.getPv());

        System.out.println("【Top 10 IP】");
        int rank = 1;
        for (Map.Entry<String, Long> e : s.topN(s.getIpCount(),10)) {
            System.out.printf("%2d. %-20s %,d%n", rank++, e.getKey(), e.getValue());
        }

        System.out.println("\n【Top 10 URL】");
        rank = 1;
        for (Map.Entry<String, Long> e : s.topN(s.getUrlCount(),10)) {
            System.out.printf("%2d. %-30s %,d%n", rank++, e.getKey(), e.getValue());
        }

        System.out.println("\n【状态码分布】");
        // 注意：按固定顺序 200 → 404 → 500 输出，不依赖 HashMap 顺序
        long pv = s.getPv();
        for (int code : new int[]{200, 404, 500}) {
            Long cnt = s.getStatusCount().get(code);
            if (cnt != null) {
                System.out.printf("%-6d %,10d   %.1f%%%n",
                        code, cnt, cnt * 100.0 / pv);
            }
        }

        System.out.println("\n【小时级趋势】");
        long[] hours = s.getHourCount();
        for (int h = 0; h < 24; h++) {
            if (hours[h] > 0) {
                System.out.printf("%02d时  %,8d%n", h, hours[h]);
            }
        }
        System.out.println("==================================");
    }
    public static void writeCsv(CountResult result, String path){
        Statistics s = result.getStats();
        File  f1 = new File(path);
        try(BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f1),"utf-8"))){

            w.write("metric,value");
            w.newLine();

            w.write("total_lines," + result.getTotalLines());  w.newLine();
            w.write("valid_lines," + s.getPv());                w.newLine();
            w.write("bad_lines,"   + result.getBadLines());     w.newLine();
            w.write("pv,"          + s.getPv());                w.newLine();
            w.write("uv,"          + s.getUv());                w.newLine();
            w.write("total_bytes," + s.getTotalBytes());        w.newLine();
            w.write("avg_bytes,"   + (s.getPv() == 0 ? 0 : s.getTotalBytes() / s.getPv()));
            w.newLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
