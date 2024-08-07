package id.co.pandz.rest_jposs.constant;

public enum LogLevel {
    DEBUG(1),
    INFO(2),
    WARN(3),
    ERROR(4);

    public final Integer level;
    LogLevel(int level) {
        this.level = level;
    }
}
