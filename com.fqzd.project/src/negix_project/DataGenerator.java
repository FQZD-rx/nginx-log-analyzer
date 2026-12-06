package negix_project;

import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.util.HashSet;
import java.util.Random;

public class DataGenerator {
    private static final Random RANDOM = new Random(20261129L);
    private static final String[] IP_POOL = getIpPool(10000);
    static String DATE_PART = "29/Nov/2026";
    /**
     * URL 池：模拟一个电商站点
     * 分五组：页面 / 分类 / 商品 / API / 静态资源
     */
    public static final String[] URL_POOL = {
            // ===== 页面类（20 个）=====
            "/index.html",              // 首页（最热）
            "/about",
            "/contact",
            "/login",
            "/register",
            "/cart",
            "/order/list",
            "/order/detail",
            "/user/profile",
            "/user/address",
            "/coupon",
            "/help",
            "/faq",
            "/terms",
            "/privacy",
            "/search",
            "/search?q=phone",
            "/search?q=laptop",
            "/search?q=book",
            "/search?q=clothes",

            // ===== 分类页（10 个）=====
            "/category/1",              // 数码
            "/category/2",              // 家电
            "/category/3",              // 服饰
            "/category/4",              // 食品
            "/category/5",              // 图书
            "/category/6",              // 美妆
            "/category/7",              // 运动
            "/category/8",              // 母婴
            "/category/9",              // 汽车
            "/category/10",             // 家居

            // ===== 商品详情页（10 个）=====
            "/product/1001",
            "/product/1002",
            "/product/1003",
            "/product/1004",
            "/product/1005",
            "/product/2001",
            "/product/2002",
            "/product/3001",
            "/product/3002",
            "/product/4001",

            // ===== API 接口（8 个）=====
            "/api/user/login",
            "/api/user/info",
            "/api/order/create",
            "/api/order/list",
            "/api/cart/add",
            "/api/cart/remove",
            "/api/pay/callback",
            "/api/coupon/query",

            // ===== 静态资源（5 个）=====
            "/static/css/main.css",
            "/static/js/app.js",
            "/static/img/logo.png",
            "/favicon.ico",
            "/static/img/banner.jpg"
    };
    static String[] UA_POOL = {
            // Chrome / Windows
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",

            // Chrome / macOS
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",

            // Safari / iPhone
            "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.0 Mobile/15E148 Safari/604.1",

            // Chrome / Android
            "Mozilla/5.0 (Linux; Android 13; SM-G991B) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36",

            // Firefox / Linux
            "Mozilla/5.0 (X11; Linux x86_64; rv:121.0) Gecko/20100101 Firefox/121.0",

            // 命令行工具（真实日志里很常见）
            "curl/7.68.0",
            "python-requests/2.31.0",

            // 爬虫（真实日志里一定会有）
            "Mozilla/5.0 (compatible; Googlebot/2.1; +http://www.google.com/bot.html)"
    };
    public static void main(String[] args) throws IOException {

        String path = args.length>1?args[1]:"data/access3.log";
        int count = args.length>0?Integer.parseInt(args[0]):1000000;
        long start = System.currentTimeMillis();
        writeToFile(path,count);
        long end = System.currentTimeMillis();
        System.out.println(end-start);

    }
    public static String buildLine(){
            //随机ip
        String ip = randomIP();
            //时间
        String time = formatTime();
            //请求行
        String requestLine = getRequestLine();
            //状态码
        int status = randomStatus();
        //referer
        String referer = randomReferer();
        //字节数
        int bytes = randomByte(status);
        //user-agent
        String ua = randomUserAgent();
        String dataGenerator =String.format("%s - - [%s] \"%s\" %d %d \"%s\" \"%s\"",
                ip, time, requestLine, status, bytes, referer, ua);
        return dataGenerator;
    }

    private static String randomUserAgent() {
        String ua = UA_POOL[RANDOM.nextInt(UA_POOL.length)];
        return ua;
    }

    private static int randomByte(int status) {
        if(status == 200){
            return 1000+RANDOM.nextInt(49000);
        }else {
            return RANDOM.nextInt(200);
        }
    }

    private static int randomStatus() {
        double rd = RANDOM.nextDouble();
        if(rd<0.90){
            return 200;
        }
        if(rd <0.97){
            return 404;
        }
        return 500;

    }

    private static String getRequestLine() {
        String[] requestway = {"GET","POST"};
        String way = RANDOM.nextInt(10)>8?requestway[1]:requestway[0];
        String line = way+" "+URL_POOL[RANDOM.nextInt(URL_POOL.length)]+" "+"HTTP/1.1";
        return line;
    }

    private static String formatTime() {
        int randtime = RANDOM.nextInt(86400);
        int hh = randtime/3600;
        int mm = randtime%3600/60;
        int ss = randtime%3600%60;
        String time = String.format("%s:%02d:%02d:%02d +0800",DATE_PART,hh,mm,ss);
        return time;

    }

    private static String randomIP() {
        String ip = IP_POOL[RANDOM.nextInt(IP_POOL.length)];
        return ip;
    }
    private  static String[] getIpPool(int size){
        HashSet<String> set = new HashSet<>();
        while (set.size()<size){
            String ip = (RANDOM.nextInt(254) + 1) + "." + RANDOM.nextInt(256)
                    + "." + RANDOM.nextInt(256) + "." + (RANDOM.nextInt(254) + 1);
            set.add(ip);
        }
        return set.toArray(new String[0]);
    }
    private static String randomReferer() {
        if (RANDOM.nextDouble() < 0.7) {
            return "-";
        }
        String[] referers = {
                "https://www.baidu.com/",
                "https://www.google.com/",
                "https://www.zhihu.com/",
                "https://weibo.com/"
        };
        return referers[RANDOM.nextInt(referers.length)];
    }
    //写入文件
    public static void writeToFile(String path,int count) throws IOException {
        Path pa = Paths.get(path);
        Path perpa = pa.getParent();
        if (perpa != null){
            Files.createDirectories(perpa);
        }
        File f1 = new File(path);
        try(BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f1),"utf-8"))){
            for (int i = 0; i < count; i++) {
                bw.write(buildLine());
                bw.newLine();
            }


            } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}


