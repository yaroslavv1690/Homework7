import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Main {
    
    private static final DateTimeFormatter DATE_FORMAT = 
            DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<LogEntry> allLogs = new ArrayList<>();
        LogFilter filter = new LogFilter();
        
        
        System.out.print("\n Enter path (.log или .zip): ");
        String filePath = scanner.nextLine().trim();
        
        try {
            allLogs = LogReader.read(filePath);
            System.out.println("Downloaded log: " + allLogs.size());
            
            LogAnalyzer.writeReport(allLogs, "report.txt");
            System.out.println("Saved in report.txt");
            
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return;
        }
        
        boolean running = true;
        while (running) {
            System.out.println("\n  Menu   ");
            System.out.println("1. Data filter");
            System.out.println("2. Log level filter");
            System.out.println("3. Sorting");
            System.out.println("4. Show results");
            System.out.println("5. Exit");
            System.out.print("Choose number: ");
            
            String choice = scanner.nextLine().trim();
            
            switch (choice) {
                case "1":
                    filterByDate(scanner, filter);
                    break;
                case "2":
                    filterByLevel(scanner, filter);
                    break;
                case "3":
                    setSortOrder(scanner, filter);
                    break;
                case "4":
                    showResults(allLogs, filter);
                    break;
                case "5":
                    running = false;
                    System.out.println("Bye!");
                    break;
                default:
                    System.out.println("Uncorrect, try again");
            }
        }
    }
    

    private static void filterByDate(Scanner scanner, LogFilter filter) {
        System.out.print("Date from (ГГГГ-ММ-ДД) or empty: ");
        String fromStr = scanner.nextLine().trim();
        if (!fromStr.isEmpty()) {
            try {
                filter.from = LocalDate.parse(fromStr, DATE_FORMAT);
            } catch (Exception e) {
                System.out.println("Неверный формат даты!");
                return;
            }
        } else {
            filter.from = null;
        }
        
        System.out.print("Date from (ГГГГ-ММ-ДД) or empty: ");
        String toStr = scanner.nextLine().trim();
        if (!toStr.isEmpty()) {
            try {
                filter.to = LocalDate.parse(toStr, DATE_FORMAT);
            } catch (Exception e) {
                System.out.println("Uncorrect data format!");
                return;
            }
        } else {
            filter.to = null;
        }
        System.out.println("Data filter is applyed");
    }
    
    private static void filterByLevel(Scanner scanner, LogFilter filter) {
        System.out.println("Levels: INFO, WARN, ERROR, DEBUG, TRACE");
        System.out.print("Choose leve or leave empty for all levels: ");
        String input = scanner.nextLine().trim();
        
        filter.levels.clear();
        if (!input.isEmpty()) {
            String[] parts = input.split(",");
            for (String part : parts) {
                LogLevel level = LogLevel.fromString(part.trim());
                if (level != null) {
                    filter.levels.add(level);
                }
            }
        }
        System.out.println("Log level filter is applyed");
    }
    
    private static void setSortOrder(Scanner scanner, LogFilter filter) {
        System.out.println("1. ASC");
        System.out.println("2. DESC");
        System.out.print("Choosе: ");
        
        String choice = scanner.nextLine().trim();
        if ("2".equals(choice)) {
            filter.order = LogFilter.Order.DESC;
        } else {
            filter.order = LogFilter.Order.ASC;
        }
        System.out.println("Order of sorting is applayed");
    }
    
    private static void showResults(List<LogEntry> allLogs, LogFilter filter) {
        List<LogEntry> result = filter.apply(allLogs);
        
        if (result.isEmpty()) {
            System.out.println("Nothing");
            return;
        }
        
        System.out.println("\n Results (" + result.size() + " strings) ");
        for (LogEntry log : result) {
            System.out.println(log);
        }
        System.out.println("End");
    }
    
    
}