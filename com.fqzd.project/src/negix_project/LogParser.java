package negix_project;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogParser {
    private static final Pattern PATTERN = Pattern.compile(
            "^(\\S+) - - \\[([^\\]]+)\\] \"([^\"]+)\" (\\d{3}) (\\d+) \"([^\"]*)\" \"([^\"]*)\"$"
    );
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    public static void main(String[] args) {
        String[] cases = {
                // 1. 正常行
                "239.16.59.129 - - [29/Nov/2026:14:21:27 +0800] \"POST /order/detail HTTP/1.1\" 200 30394 \"-\" \"python-requests/2.31.0\"",

                // 2. referer 为空字符串
                "1.2.3.4 - - [29/Nov/2026:00:00:00 +0800] \"GET /index.html HTTP/1.1\" 200 100 \"\" \"curl/7.68.0\"",

                // 3. 缺少字节数（坏行）
                "1.2.3.4 - - [29/Nov/2026:00:00:00 +0800] \"GET /index.html HTTP/1.1\" 200 \"-\" \"curl/7.68.0\"",

                // 4. 时间格式错（坏行）
                "1.2.3.4 - - [2026-11-29 00:00:00] \"GET /index.html HTTP/1.1\" 200 100 \"-\" \"curl/7.68.0\"",

                // 5. 空行
                "",

                // 6. null
                null
        };
         //Statistics st = new Statistics();

        /*for (int i = 0; i < cases.length; i++) {
            LogEntry le = parse(cases[i]);
            st.add(le);
            System.out.println(le);
            System.out.println("PV = " + st.getPv());           // 期望 3
            System.out.println("UV = " + st.getUv());           // 期望 2
            System.out.println("总流量 = " + st.getTotalBytes()); // 期望 350
            System.out.println("IP 次数 = " + st.getIpCount());  // {1.1.1.1=2, 2.2.2.2=1}
            System.out.println("状态码 = " + st.getStatusCount());// {200=2, 404=1}
            System.out.println("小时 = " + Arrays.toString(st.getHourCount())); // 索引14=2, 15=1
            System.out.println("Top1 IP = " + st.topN(st.getIpCount(),1));      //

        /}*/
    }
    //解释器
    public static LogEntry parse(String line) {
        if(line==null || line.isBlank() ){
            return null;
        }
        Matcher m = PATTERN.matcher(line);
        if(!m.matches()){
            return null;
        }
        //获取各组数据
        String ip = m.group(1);
        String time = m.group(2);
        String requestLine = m.group(3);
        int status = Integer.parseInt(m.group(4));
        long bytes = Long.parseLong(m.group(5));
        String ua = m.group(7);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);
        Date date = null;
        try {
            date = sdf.parse(time);
        } catch (ParseException e) {
            return null;
        }
        //Calendar cal = Calendar.getInstance();
        //cal.setTime(date);
        //int hour = cal.get(Calendar.HOUR_OF_DAY);

// 解析
        OffsetDateTime odt = OffsetDateTime.parse(time, FMT);
        int hour = odt.getHour();
        //int hour  = 0;
        //解析请求路径
        if(requestLine.length()<2){
            return null;
        }
        String[] requestStr = requestLine.split(" ");
        String method = requestStr[0];
        String url = requestStr[1];

        LogEntry le = new LogEntry(ip,time,hour,method,url,status,bytes,ua);
        return le;
    }

}
