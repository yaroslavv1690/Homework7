public enum LogLevel {
    TRACE,
    DEBUG,
    INFO,
    WARN,
    ERROR;
    
    
    public static LogLevel fromString(String s) {
        if (s == null) return null;
        for (LogLevel level : values()) {
            if (level.name().equalsIgnoreCase(s)) {
                return level;
            }
        }
        return null;
    }
}