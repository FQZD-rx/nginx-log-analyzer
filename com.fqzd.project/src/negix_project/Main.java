package negix_project;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        String file = args.length > 0 ? args[0] : "data/access.log";

        System.out.println("开始分析: " + file);
        long start = System.currentTimeMillis();
        CountResult result = Counter.count(file);
        long cost = System.currentTimeMillis() - start;

        ReportWriter.print(result, cost);

        ReportWriter.writeCsv(result, "output/report.csv");
        System.out.println("CSV 已导出: output/report.csv");
    }
}