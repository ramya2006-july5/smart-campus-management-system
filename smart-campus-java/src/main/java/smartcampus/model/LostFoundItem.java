package smartcampus.model;

import java.time.LocalDate;

/**
 * Lost & Found campus item report.
 */
public class LostFoundItem {
    public enum ReportType {
        LOST, FOUND
    }

    public enum Status {
        PENDING, CLAIMED
    }

    private int itemId;
    private ReportType reportType;
    private String itemName;
    private String description;
    private String location;
    private LocalDate reportedDate;
    private String contactInfo;
    private Status status;
    private Integer reportedByUserId;

    public LostFoundItem() {
        this.status = Status.PENDING;
        this.reportedDate = LocalDate.now();
    }

    public LostFoundItem(int itemId, ReportType reportType, String itemName, String description,
                         String location, LocalDate reportedDate, String contactInfo,
                         Status status, Integer reportedByUserId) {
        this.itemId = itemId;
        this.reportType = reportType;
        this.itemName = itemName;
        this.description = description;
        this.location = location;
        this.reportedDate = reportedDate;
        this.contactInfo = contactInfo;
        this.status = status;
        this.reportedByUserId = reportedByUserId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public ReportType getReportType() {
        return reportType;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public LocalDate getReportedDate() {
        return reportedDate;
    }

    public void setReportedDate(LocalDate reportedDate) {
        this.reportedDate = reportedDate;
    }

    public String getContactInfo() {
        return contactInfo;
    }

    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Integer getReportedByUserId() {
        return reportedByUserId;
    }

    public void setReportedByUserId(Integer reportedByUserId) {
        this.reportedByUserId = reportedByUserId;
    }
}
