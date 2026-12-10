package models;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ServiceRequest {
    private final String id;
    private final String referenceNumber;
    private final String citizenId;
    private final String serviceCode;
    private final String serviceName;
    private final ServiceCategory category;
    private final String purpose;
    private RequestStatus status;
    private final double feeAmount;
    private final String createdAt;
    private String updatedAt;
    private final String createdBy;
    private String notes;
    private final List<String> submittedRequirements;
    private final List<StatusLogEntry> statusHistory;
    private ReleaseRecord releaseRecord;
    private String updatedBy;

    public ServiceRequest(
            String id,
            String referenceNumber,
            String citizenId,
            String serviceCode,
            String serviceName,
            ServiceCategory category,
            String purpose,
            RequestStatus status,
            double feeAmount,
            String createdAt,
            String updatedAt,
            String createdBy,
            String notes,
            List<String> submittedRequirements,
            List<StatusLogEntry> statusHistory,
            ReleaseRecord releaseRecord,
            String updatedBy) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Service request ID is required.");
        }
        if (referenceNumber == null || referenceNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Reference number is required.");
        }
        if (citizenId == null || citizenId.trim().isEmpty()) {
            throw new IllegalArgumentException("Citizen ID is required.");
        }
        if (serviceCode == null || serviceCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Service code is required.");
        }
        if (serviceName == null || serviceName.trim().isEmpty()) {
            throw new IllegalArgumentException("Service name is required.");
        }
        this.category = Objects.requireNonNull(category, "Service category is required.");
        if (purpose == null || purpose.trim().isEmpty()) {
            throw new IllegalArgumentException("Purpose of request is required.");
        }
        this.status = Objects.requireNonNull(status, "Request status is required.");
        if (Double.isNaN(feeAmount) || Double.isInfinite(feeAmount) || feeAmount < 0.0) {
            throw new IllegalArgumentException("Fee amount must be a valid non-negative value.");
        }

        this.id = id.trim();
        this.referenceNumber = referenceNumber.trim();
        this.citizenId = citizenId.trim();
        this.serviceCode = serviceCode.trim();
        this.serviceName = serviceName.trim();
        this.purpose = purpose.trim();
        this.feeAmount = feeAmount;
        this.createdAt = (createdAt != null && !createdAt.trim().isEmpty())
                ? createdAt.trim()
                : Instant.now().toString();
        this.updatedAt = (updatedAt != null && !updatedAt.trim().isEmpty())
                ? updatedAt.trim()
                : this.createdAt;
        this.createdBy = (createdBy != null) ? createdBy.trim() : "";
        this.notes = (notes != null) ? notes.trim() : "";
        this.submittedRequirements = (submittedRequirements != null)
                ? Collections.unmodifiableList(new ArrayList<>(submittedRequirements))
                : Collections.emptyList();
        this.statusHistory = (statusHistory != null)
                ? new ArrayList<>(statusHistory)
                : new ArrayList<>();
        this.releaseRecord = releaseRecord;
        this.updatedBy = (updatedBy != null) ? updatedBy.trim() : this.createdBy;
    }

    // Getters
    public String getId() { return id; }
    public String getReferenceNumber() { return referenceNumber; }
    public String getCitizenId() { return citizenId; }
    public String getServiceCode() { return serviceCode; }
    public String getServiceName() { return serviceName; }
    public ServiceCategory getCategory() { return category; }
    public String getPurpose() { return purpose; }
    public RequestStatus getStatus() { return status; }
    public double getFeeAmount() { return feeAmount; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
    public String getCreatedBy() { return createdBy; }
    public String getNotes() { return notes; }
    public List<String> getSubmittedRequirements() { return submittedRequirements; }
    public List<StatusLogEntry> getStatusHistory() { return Collections.unmodifiableList(statusHistory); }
    public ReleaseRecord getReleaseRecord() { return releaseRecord; }
    public String getUpdatedBy() { return updatedBy; }

    public boolean isCompleted() {
        return status == RequestStatus.RELEASED;
    }

    public List<RequestStatus> getNextAllowedStatuses() {
        switch (status) {
            case PENDING:
                return Collections.singletonList(RequestStatus.UNDER_REVIEW);
            case UNDER_REVIEW:
                return Collections.singletonList(RequestStatus.APPROVED);
            case APPROVED:
                return Collections.singletonList(RequestStatus.RELEASED);
            case RELEASED:
            default:
                return Collections.emptyList();
        }
    }

    public void updateStatus(
            RequestStatus nextStatus,
            AgencyStaff staff,
            String remarks,
            String releaseNumber,
            String claimedBy,
            String orNumber) {
        Objects.requireNonNull(nextStatus, "Next status is required.");
        if (staff == null || !staff.isActiveStaff()) {
            throw new SecurityException("Active staff permissions are required to update request status.");
        }
        if (!getNextAllowedStatuses().contains(nextStatus)) {
            throw new IllegalStateException(
                    "Invalid status transition from " + status.getLabel() + " to " + nextStatus.getLabel() + "."
            );
        }
        if (nextStatus == RequestStatus.UNDER_REVIEW && !staff.canReview()) {
            throw new SecurityException("You do not have permission to review requests.");
        }
        if (nextStatus == RequestStatus.APPROVED && !staff.canApprove()) {
            throw new SecurityException("Only an Administrator or Processing Officer can approve requests.");
        }
        if (nextStatus == RequestStatus.RELEASED && !staff.canRelease()) {
            throw new SecurityException("You do not have permission to release documents.");
        }

        String now = Instant.now().toString();
        if (nextStatus == RequestStatus.RELEASED) {
            if (releaseNumber == null || releaseNumber.trim().isEmpty()) {
                throw new IllegalArgumentException("Release number is required when releasing a document.");
            }
            if (claimedBy == null || claimedBy.trim().isEmpty()) {
                throw new IllegalArgumentException("Claimed By name is required when releasing a document.");
            }
            String effectiveOr = (feeAmount == 0.0)
                    ? "EXEMPT"
                    : ((orNumber != null && !orNumber.trim().isEmpty()) ? orNumber.trim() : "");
            if (effectiveOr.isEmpty()) {
                throw new IllegalArgumentException("Official Receipt number is required for paid services.");
            }
            this.releaseRecord = new ReleaseRecord(
                    releaseNumber.trim(),
                    now,
                    staff.getUid(),
                    staff.getFullName(),
                    claimedBy.trim(),
                    effectiveOr
            );
        }

        String effectiveRemarks = (remarks != null && !remarks.trim().isEmpty())
                ? remarks.trim()
                : "Status updated to " + nextStatus.getLabel() + ".";

        this.status = nextStatus;
        this.updatedAt = now;
        this.updatedBy = staff.getUid();
        this.statusHistory.add(new StatusLogEntry(
                nextStatus,
                now,
                staff.getUid(),
                staff.getFullName(),
                effectiveRemarks
        ));
    }

    public void updateNotes(String notes) {
        this.notes = (notes != null) ? notes.trim() : "";
        this.updatedAt = Instant.now().toString();
    }

    @Override
    public String toString() {
        return referenceNumber + " - " + serviceName + " [" + status.getLabel() + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceRequest)) return false;
        ServiceRequest that = (ServiceRequest) o;
        return Objects.equals(id, that.id)
                && Objects.equals(referenceNumber, that.referenceNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, referenceNumber);
    }
}