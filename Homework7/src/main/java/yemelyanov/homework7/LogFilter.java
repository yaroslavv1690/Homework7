import java.time.LocalDate;
import java.util.*;

public class LogFilter {
    
    public enum Order {
        ASC, 
        DESC  
    }
    
    LocalDate from;           
    LocalDate to;             
    Set<LogLevel> levels;    
    Order order;              
    
    public LogFilter() {
        levels = new HashSet<>();
        order = Order.ASC;
    }
    
    public List<LogEntry> apply(List<LogEntry> logs) {
        return logs.stream()
            .filter(log -> from == null || 
                   !log.getTimestamp().toLocalDate().isBefore(from))
            .filter(log -> to == null || 
                   !log.getTimestamp().toLocalDate().isAfter(to))
            .filter(log -> levels.isEmpty() || 
                   levels.contains(log.getLevel()))
            .sorted((a, b) -> {
                int cmp = a.getTimestamp().compareTo(b.getTimestamp());
                return (order == Order.DESC) ? -cmp : cmp;
            })
            .toList();
    }
}