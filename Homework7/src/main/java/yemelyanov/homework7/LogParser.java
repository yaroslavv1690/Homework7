import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class LogParser {

    private static final DateTimeFormatter FORMATTER_MS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final DateTimeFormatter FORMATTER_NO_MS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static LogEntry parse(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }

        try {
            String[] parts = line.trim().split("\\s+", 4);
            
            if (parts.length < 3) {
                return null; 
            }

            String dateTimeStr = parts[0] + " " + parts[1];
            LocalDateTime timestamp = null;

            try {
                timestamp = LocalDateTime.parse(dateTimeStr, FORMATTER_MS);
            } catch (DateTimeParseException e) {
                try {
                    timestamp = LocalDateTime.parse(dateTimeStr, FORMATTER_NO_MS);
                } catch (DateTimeParseException e2) {
                    System.err.println("Uncorrect date: " + dateTimeStr);
                    return null;
                }
            }


            LogLevel level = LogLevel.fromString(parts[2]);
            if (level == null) {
                System.err.println("Unknown level: " + parts[2] + " | string: " + line);
                return null;
            }


            String message = (parts.length > 3) ? parts[3] : "";

            return new LogEntry(timestamp, level, message);

        } catch (Exception e) {
            System.err.println("Parsin error: " + e.getMessage());
            return null;
        }
    }
}