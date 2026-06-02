import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.*;

public class LogAnalyzer {
    
    public static long totalCount(List<LogEntry> logs) {
        return logs.size();
    }
    
    public static Map<LogLevel, Long> countByLevel(List<LogEntry> logs) {
        return logs.stream()
                .collect(Collectors.groupingBy(
                        LogEntry::getLevel, 
                        Collectors.counting()));
    }
    

    public static class TimeRange {
        public LocalDateTime start;
        public LocalDateTime end;
        public TimeRange(LocalDateTime s, LocalDateTime e) {
            start = s; end = e;
        }
    }
    
    public static TimeRange getTimeRange(List<LogEntry> logs) {
        if (logs.isEmpty()) return null;
        
        LocalDateTime min = logs.get(0).getTimestamp();
        LocalDateTime max = logs.get(0).getTimestamp();
        
        for (LogEntry log : logs) {
            if (log.getTimestamp().isBefore(min)) min = log.getTimestamp();
            if (log.getTimestamp().isAfter(max)) max = log.getTimestamp();
        }
        return new TimeRange(min, max);
    }
    
    public static Map<LocalDate, Long> groupByDay(List<LogEntry> logs) {
        return logs.stream()
                .collect(Collectors.groupingBy(
                        log -> log.getTimestamp().toLocalDate(),
                        Collectors.counting()));
    }
    

    public static LocalDate getMostErrorDay(List<LogEntry> logs) {
        return logs.stream()
                .filter(log -> log.getLevel() == LogLevel.ERROR)
                .collect(Collectors.groupingBy(
                        log -> log.getTimestamp().toLocalDate(),
                        Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }
    

    public static List<Map.Entry<String, Long>> getTopMessages(List<LogEntry> logs, int limit) {
        return logs.stream()
                .collect(Collectors.groupingBy(
                        LogEntry::getMessage,
                        Collectors.counting()))
                .entrySet().stream()
                .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .toList();
    }
    

    public static void writeReport(List<LogEntry> logs, String outputPath) throws IOException {
        try (PrintWriter writer = new PrintWriter(
                new FileWriter(outputPath))) {
            
            writer.println("Отчет \n");
            
            writer.println("1. Общее количество логов: " + totalCount(logs));
            

            writer.println("\n2. Количество по уровням:");
            Map<LogLevel, Long> byLevel = countByLevel(logs);
            for (LogLevel level : LogLevel.values()) {
                if (byLevel.containsKey(level)) {
                    writer.println("   " + level + ": " + byLevel.get(level));
                }
            }
            

            TimeRange range = getTimeRange(logs);
            if (range != null) {
                writer.println("\n3. Промежуток логов:");
                writer.println("   Старт: " + range.start);
                writer.println("   Конец: " + range.end);
            }
            
            // 4. По дням
            writer.println("\n4. Группировка по дням:");
            Map<LocalDate, Long> byDay = groupByDay(logs);
            byDay.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .forEach(e -> 
                        writer.println("   " + e.getKey() + ": " + e.getValue()));
            
            // 5. Самый ошибочный день
            LocalDate errorDay = getMostErrorDay(logs);
            writer.println("\n5. Самый 'ошибочный' день: " + 
                    (errorDay != null ? errorDay : "нет данных"));
            
            // 6. Топ сообщений
            writer.println("\n6. Топ сообщений:");
            getTopMessages(logs, 5).forEach(e -> 
                    writer.println("   " + e.getKey() + " — " + e.getValue()));
            
            writer.println("\n конец");
        }
    }
}
