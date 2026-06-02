import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public class LogReader {
    

    public static List<String> readLogFile(String filePath) throws IOException {
        System.out.println("Reading file: " + filePath); 
        
        List<String> lines = new ArrayList<>();
        

        if (!Files.exists(Paths.get(filePath))) {
            System.err.println("File not found: " + filePath);
            throw new FileNotFoundException("File not found: " + filePath);
        }
        
 
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath))) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
                count++;
            }
            System.out.println("Readed strings: " + count); 
        }
        return lines;
    }
    

    public static List<String> readZipFile(String zipPath) throws IOException {
        System.out.println("Unpacking archieve: " + zipPath); 
        
        List<String> lines = new ArrayList<>();
        
        try (FileInputStream fis = new FileInputStream(zipPath);
             ZipInputStream zis = new ZipInputStream(fis)) {
            
            ZipEntry entry;
            boolean found = false;
            
            while ((entry = zis.getNextEntry()) != null && !found) {
                String name = entry.getName();
                System.out.println("Founded in archieve: " + name); 
                
                if (name.endsWith(".log")) {
                    System.out.println(" Using this file: " + name); 
                    

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(zis));
                    String line;
                    int count = 0;
                    while ((line = reader.readLine()) != null) {
                        lines.add(line);
                        count++;
                    }
                    System.out.println(" Readed strings from " + name + ": " + count); 
                    found = true; 
                }
                zis.closeEntry();
            }
            
            if (!found) {
                System.err.println("Not found .log files");
            }
        }
        return lines;
    }
    

    public static List<LogEntry> read(String filePath) throws IOException {
        System.out.println("Start reading: " + filePath); 
        
        List<String> rawLines;
        
        if (filePath.endsWith(".zip")) {
            rawLines = readZipFile(filePath);
        } else if (filePath.endsWith(".log")) {
            rawLines = readLogFile(filePath);
        } else {
            System.err.println(" Unsupported file type: " + filePath);
            throw new IllegalArgumentException("Unsupported file type: " + filePath);
        }
        
        System.out.println("Raw strings: " + rawLines.size()); 
        
        List<LogEntry> entries = new ArrayList<>();
        int parsed = 0;
        int failed = 0;
        
        for (String line : rawLines) {
            LogEntry entry = LogParser.parse(line);
            if (entry != null) {
                entries.add(entry);
                parsed++;
            } else {
                failed++;
            }
        }
        
        System.out.println(" successfully parced : " + parsed); 
        System.out.println(" not parsed: " + failed); 
        
        return entries;
    }
}