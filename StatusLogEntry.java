package models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class StatusLogEntry {
    private static final DateTimeFormatter DEFAULT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private RequestStatus status;
    private String timestamp;
    private String officerId;
    private String officerName;
    private String remarks;

    public StatusLogEntry() {
    }

    public StatusLogEntry(RequestStatus status, String timestamp, String officerId, String officerName, String remarks) {
        this.status = Objects.requireNonNull(status, "Status must not be null");
        this.timestamp = (timestamp != null && !timestamp.trim().isEmpty())
                ? timestamp
                : LocalDateTime.now().format(DEFAULT_FORMATTER);
        this.officerId = (officerId != null) ? officerId : "";
        this.officerName = (officerName != null && !officerName.trim().isEmpty()) ? officerName : "System";
        this.remarks = (remarks != null) ? remarks : "";
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = Objects.requireNonNull(status, "Status must not be null");
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = (timestamp != null) ? timestamp : "";
    }

    public String getOfficerId() {
        return officerId;
    }

    public void setOfficerId(String officerId) {
        this.officerId = (officerId != null) ? officerId : "";
    }

    public String getOfficerName() {
        return officerName;
    }

    public void setOfficerName(String officerName) {
        this.officerName = (officerName != null) ? officerName : "";
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = (remarks != null) ? remarks : "";
    }

    @Override
    public String toString() {
        String statusLabel = (status != null) ? status.getLabel() : "UNKNOWN";
        return "[" + statusLabel + "] " + officerName + " (" + timestamp + "): " + remarks;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StatusLogEntry)) return false;
        StatusLogEntry that = (StatusLogEntry) o;
        return status == that.status
                && Objects.equals(timestamp, that.timestamp)
                && Objects.equals(officerId, that.officerId)
                && Objects.equals(officerName, that.officerName)
                && Objects.equals(remarks, that.remarks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(status, timestamp, officerId, officerName, remarks);
    }
}