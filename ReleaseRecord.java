package models;

import java.util.Objects;

public class ReleaseRecord {
    private String releaseNumber;
    private String releasedAt;
    private String releasedById;
    private String releasedByName;
    private String claimedBy;
    private String orNumber;

    public ReleaseRecord() {
    }

    public ReleaseRecord(
            String releaseNumber,
            String releasedAt,
            String releasedById,
            String releasedByName,
            String claimedBy,
            String orNumber) {
        if (releaseNumber == null || releaseNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Release number must not be null or blank.");
        }
        if (claimedBy == null || claimedBy.trim().isEmpty()) {
            throw new IllegalArgumentException("Claimed by must not be null or blank.");
        }
        this.releaseNumber = releaseNumber.trim();
        this.releasedAt = (releasedAt != null) ? releasedAt.trim() : "";
        this.releasedById = (releasedById != null) ? releasedById.trim() : "";
        this.releasedByName = (releasedByName != null) ? releasedByName.trim() : "";
        this.claimedBy = claimedBy.trim();
        this.orNumber = (orNumber != null && !orNumber.trim().isEmpty()) ? orNumber.trim() : "EXEMPT";
    }

    public String getReleaseNumber() {
        return releaseNumber;
    }

    public void setReleaseNumber(String releaseNumber) {
        this.releaseNumber = (releaseNumber != null) ? releaseNumber.trim() : "";
    }

    public String getReleasedAt() {
        return releasedAt;
    }

    public void setReleasedAt(String releasedAt) {
        this.releasedAt = (releasedAt != null) ? releasedAt.trim() : "";
    }

    public String getReleasedById() {
        return releasedById;
    }

    public void setReleasedById(String releasedById) {
        this.releasedById = (releasedById != null) ? releasedById.trim() : "";
    }

    public String getReleasedByName() {
        return releasedByName;
    }

    public void setReleasedByName(String releasedByName) {
        this.releasedByName = (releasedByName != null) ? releasedByName.trim() : "";
    }

    public String getClaimedBy() {
        return claimedBy;
    }

    public void setClaimedBy(String claimedBy) {
        this.claimedBy = (claimedBy != null) ? claimedBy.trim() : "";
    }

    public String getOrNumber() {
        return orNumber;
    }

    public void setOrNumber(String orNumber) {
        this.orNumber = (orNumber != null) ? orNumber.trim() : "";
    }

    @Override
    public String toString() {
        return releaseNumber + " (Claimed by: " + claimedBy + ", OR: " + orNumber + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ReleaseRecord)) return false;
        ReleaseRecord that = (ReleaseRecord) o;
        return Objects.equals(releaseNumber, that.releaseNumber)
                && Objects.equals(releasedAt, that.releasedAt)
                && Objects.equals(releasedById, that.releasedById)
                && Objects.equals(releasedByName, that.releasedByName)
                && Objects.equals(claimedBy, that.claimedBy)
                && Objects.equals(orNumber, that.orNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(releaseNumber, releasedAt, releasedById, releasedByName, claimedBy, orNumber);
    }
}