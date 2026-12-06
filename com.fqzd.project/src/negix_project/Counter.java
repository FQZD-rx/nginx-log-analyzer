package negix_project;

import java.io.*;

public class Counter {
    public static CountResult count(String filePath){
        Statistics stats = new Statistics();
        long totalLines = 0;
        long badLines = 0;
        File f1 = new File(filePath);
        if(!f1.exists()){
            return null;
        }
        try(BufferedReader bf = new BufferedReader(new InputStreamReader(new FileInputStream(f1),"utf-8"))){
           String data;
           while ((data = bf.readLine())!= null){
               totalLines++;
               if(LogParser.parse(data)==null){
                   badLines++;
               }else {
                   stats.add(LogParser.parse(data));
               }
           }

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return new CountResult(stats,totalLines,badLines);
    }
}
