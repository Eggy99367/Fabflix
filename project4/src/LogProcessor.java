import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

public class LogProcessor {
    public static void main(String[] args) {
        String path = "/var/lib/tomcat10/webapps/fabflix/performance_log.txt";
        try {
            List<String> lines = Files.readAllLines(Paths.get(path));
            long sumTS = 0, sumTJ = 0;
            int count = 0;

            for (String line : lines) {
                String[] parts = line.trim().split("\\s+");
                if (parts.length == 2) {
                    sumTS += Long.parseLong(parts[0]);
                    sumTJ += Long.parseLong(parts[1]);
                    count++;
                }
            }

            if (count > 0) {
                System.out.println("Average TS: " + (double)sumTS/count/1000000 + " ms");
                System.out.println("Average TJ: " + (double)sumTJ/count/1000000 + " ms");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}