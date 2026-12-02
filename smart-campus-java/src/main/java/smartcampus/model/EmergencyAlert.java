package smartcampus.model;

import java.time.LocalDate;

/**
 * Campus Emergency Alert announcement.
 */
public class EmergencyAlert {
    public enum Priority {
        HIGH, MEDIUM, LOW
    }

    private int alertId;
    private String title;
    private String description;
    private LocalDate alertDate;
    private Priority priority;
    private Integer createdByUserId;

    public EmergencyAlert() {
        this.alertDate = LocalDate.now();
        this.priority = Priority.MEDIUM;
    }

    public EmergencyAlert(int alertId, String title, String description, LocalDate alertDate,
                          Priority priority, Integer createdByUserId) {
        this.alertId = alertId;
        this.title = title;
        this.description = description;
        this.alertDate = alertDate;
        this.priority = priority;
        this.createdByUserId = createdByUserId;
    }

    public int getAlertId() {
        return alertId;
    }

    public void setAlertId(int alertId) {
        this.alertId = alertId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getAlertDate() {
        return alertDate;
    }

    public void setAlertDate(LocalDate alertDate) {
        this.alertDate = alertDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public Integer getCreatedByUserId() {
        return createdByUserId;
    }

    public void setCreatedByUserId(Integer createdByUserId) {
        this.createdByUserId = createdByUserId;
    }
}
