package negix_project;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ParallelCounter {
    //读取内容到内存
    public static CountResult count(String file,int threads) throws InterruptedException, ExecutionException {
        ArrayList<String> lines = new ArrayList<>();
        int totalLines = 0;
        File f1 = new File(file);
        try(BufferedReader b = new BufferedReader(new InputStreamReader(new FileInputStream(f1),"utf-8"))){
            String line;
            while ((line=b.readLine()) != null){
                lines.add(line);
                totalLines++;
            }

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        //将内容分为n份
        int  chunkSize = (lines.size() + threads - 1) / threads;
        ArrayList<List<String>> chunks = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            int from = i*chunkSize;
            int to = Math.min(from+chunkSize,lines.size());
            if(from >= to){
                break;
            }else {
                chunks.add(lines.subList(from,to));
            }

        }
        //提交任务
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        ArrayList<Future<Statistics>> futures = new ArrayList<>();
        for (List<String> chunk : chunks){
            Future<Statistics> f = pool.submit(()->processBatch(chunk));
            futures.add(f);
        }
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.MINUTES);
        //合并结果
        Statistics total = new Statistics();
        for (Future<Statistics> f2 : futures) {
            total.merge(f2.get());

        }
        long bedlines = totalLines - total.getPv();
        return new CountResult(total,totalLines,bedlines);




    }
    //任务
    public static Statistics processBatch(List<String> lines){
        Statistics stats = new Statistics();
        for (int i = 0; i < lines.size(); i++) {
            LogEntry entry = LogParser.parse(lines.get(i));
            if(entry!=null){
                stats.add(entry);
            }
        }
        return stats;
    }
    public static void main(String[] args) throws Exception {
        String file = args.length > 0 ? args[0] : "data/access.log";

        int threads;
        if (args.length > 1) {
            threads = Integer.parseInt(args[1]);
        } else {
            threads = Runtime.getRuntime().availableProcessors();
        }
        if (threads < 1) {
            threads = 1;
        }

        System.out.printf("文件: %s%n", file);
        System.out.printf("线程数: %d (可用核心: %d)%n%n",
                threads, Runtime.getRuntime().availableProcessors());

        long start = System.currentTimeMillis();
        CountResult result = count(file, threads);
        long cost = System.currentTimeMillis() - start;

        ReportWriter.print(result, cost);
        System.out.printf("吞吐: %,.0f 行/秒%n",
                result.getStats().getPv() * 1000.0 / cost);
    }

}
