package negix_project;

public class Benchmark {
    public static void main(String[] args) throws Exception {
        String file = args.length > 0 ? args[0] : "data/access2.log";
        int[] threadCounts = {1, 2, 4, 6, 8, 12};
        System.out.println("=========================================");
        System.out.println(" 性能压测");
        System.out.printf(" 文件      : %s%n", file);
        System.out.printf(" 可用核心  : %d%n", Runtime.getRuntime().availableProcessors());
        System.out.println("=========================================\n");
        // ── 预热：让 JIT 先把热点代码编译好 ──
        System.out.print("预热中");
        Counter.count(file);
        ParallelCounter.count(file, 4);
        System.out.println(" ... 完成\n");
        // ── v1：流式单线程（基准） ──
        long t0 = System.currentTimeMillis();
        CountResult r1 = Counter.count(file);
        long v1 = System.currentTimeMillis() - t0;
        System.out.printf("【v1】流式单线程：%,d ms  (PV=%,d)%n%n",
                v1, r1.getStats().getPv());
        // ── v2 / v3：读算分离 + N 线程 ──
        long[] costs = new long[threadCounts.length];
        for (int i = 0; i < threadCounts.length; i++) {
            long start = System.currentTimeMillis();
            CountResult r = ParallelCounter.count(file, threadCounts[i]);
            costs[i] = System.currentTimeMillis() - start;
            // 每一档都校验 PV，确保结果一致
            if (r.getStats().getPv() != r1.getStats().getPv()) {
                System.err.printf("警告：线程 %d 的 PV 与单线程不一致！%n", threadCounts[i]);
            }
        }
        long v2 = costs[0];                    // 1 线程
        long v3 = costs[costs.length - 1];     // 12 线程
        // ── 输出表格 ──
        System.out.println("【v2/v3】读算分离 + 并行");
        System.out.println("线程 |    耗时(ms) | vs 1线程 | vs v1");
        System.out.println("-----|-------------|----------|-------");
        for (int i = 0; i < threadCounts.length; i++) {
            System.out.printf("%4d | %11d | %7.2fx | %5.2fx%n",
                    threadCounts[i], costs[i],
                    (double) v2 / costs[i],
                    (double) v1 / costs[i]);
        }
        // ── 汇总 ──
        System.out.println("\n【汇总】");
        System.out.printf("v1 流式单线程       : %,d ms%n", v1);
        System.out.printf("v2 读算分离单线程   : %,d ms   结构优化 %.2fx%n",
                v2, (double) v1 / v2);
        System.out.printf("v3 读算分离 12 线程 : %,d ms   并行 %.2fx%n",
                v3, (double) v2 / v3);
        System.out.printf("整体提升            : %.2fx%n", (double) v1 / v3);
        System.out.printf("12 线程吞吐         : %,.0f 行/秒%n",
                r1.getStats().getPv() * 1000.0 / v3);
        // ── Amdahl 反推串行/并行占比 ──
        //   S + P      = v2
        //   S + P / 12 = v3
        double parallel = (v2 - v3) * 12.0 / 11.0;
        double serial = v2 - parallel;
        System.out.println("\n【Amdahl 分析】");
        System.out.printf("串行部分 S ≈ %,.0f ms（读文件 + 构造对象）%n", serial);
        System.out.printf("并行部分 P ≈ %,.0f ms（解析 + 统计）%n", parallel);
        System.out.printf("理论上限   ≈ %.2fx，12 线程达到上限的 %.0f%%%n",
                v2 / serial, (double) v2 / v3 / (v2 / serial) * 100);
    }
}
