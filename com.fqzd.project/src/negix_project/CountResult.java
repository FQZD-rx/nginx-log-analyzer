package negix_project;

public class CountResult {
    private final Statistics stats;
    private final long totalLines;
    private final long badLines;

    public CountResult(Statistics stats,long totalLines,long badLines){
        this.stats = stats;
        this.totalLines = totalLines;
        this.badLines = badLines;
    }
    public Statistics getStats(){ return stats; }
    public long getTotalLines() { return totalLines; }
    public long getBadLines(){ return badLines; }

}
