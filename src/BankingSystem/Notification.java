package BankingSystem.core;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Notification implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final NotificationType type;
    private final String           message;
    private final LocalDateTime    timestamp;
    private       boolean          read = false;

    public Notification(NotificationType type, String message) {
        this.type      = type;
        this.message   = message;
        this.timestamp = LocalDateTime.now();
    }

    public void markRead()            { this.read = true; }
    public boolean isRead()           { return read; }
    public NotificationType getType() { return type; }
    public String getMessage()        { return message; }

    @Override
    public String toString() {
        return String.format("[%s][%-11s] %s", timestamp.format(FMT), type, message);
    }
}
