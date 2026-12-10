package models;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class AgencySummary {
    private int totalRequests;
    private int activeRequests;
    private int pendingCount;
    private int underReviewCount;
    private int approvedCount;
    private int releasedCount;
    private int registeredCitizens;
    private double totalCollectedFees;
    private Map<ServiceCategory, Integer> byCategory = new EnumMap<>(ServiceCategory.class);

    public AgencySummary() {
    }

    public AgencySummary(
            int totalRequests,
            int activeRequests,
            int pendingCount,
            int underReviewCount,
            int approvedCount,
            int releasedCount,
            int registeredCitizens,
            double totalCollectedFees,
            Map<ServiceCategory, Integer> byCategory) {
        setTotalRequests(totalRequests);
        setActiveRequests(activeRequests);
        setPendingCount(pendingCount);
        setUnderReviewCount(underReviewCount);
        setApprovedCount(approvedCount);
        setReleasedCount(releasedCount);
        setRegisteredCitizens(registeredCitizens);
        setTotalCollectedFees(totalCollectedFees);
        setByCategory(byCategory);
    }

    public int getTotalRequests() {
        return totalRequests;
    }

    public void setTotalRequests(int totalRequests) {
        this.totalRequests = requireNonNegative(totalRequests, "Total requests");
    }

    public int getActiveRequests() {
        return activeRequests;
    }

    public void setActiveRequests(int activeRequests) {
        this.activeRequests = requireNonNegative(activeRequests, "Active requests");
    }

    public int getPendingCount() {
        return pendingCount;
    }

    public void setPendingCount(int pendingCount) {
        this.pendingCount = requireNonNegative(pendingCount, "Pending count");
    }

    public int getUnderReviewCount() {
        return underReviewCount;
    }

    public void setUnderReviewCount(int underReviewCount) {
        this.underReviewCount = requireNonNegative(underReviewCount, "Under review count");
    }

    public int getApprovedCount() {
        return approvedCount;
    }

    public void setApprovedCount(int approvedCount) {
        this.approvedCount = requireNonNegative(approvedCount, "Approved count");
    }

    public int getReleasedCount() {
        return releasedCount;
    }

    public void setReleasedCount(int releasedCount) {
        this.releasedCount = requireNonNegative(releasedCount, "Released count");
    }

    public int getRegisteredCitizens() {
        return registeredCitizens;
    }

    public void setRegisteredCitizens(int registeredCitizens) {
        this.registeredCitizens = requireNonNegative(registeredCitizens, "Registered citizens");
    }

    public double getTotalCollectedFees() {
        return totalCollectedFees;
    }

    public void setTotalCollectedFees(double totalCollectedFees) {
        if (Double.isNaN(totalCollectedFees) || Double.isInfinite(totalCollectedFees) || totalCollectedFees < 0.0) {
            throw new IllegalArgumentException("Total collected fees must be a valid non-negative amount.");
        }
        this.totalCollectedFees = totalCollectedFees;
    }

    public Map<ServiceCategory, Integer> getByCategory() {
        if (byCategory == null) {
            byCategory = new EnumMap<>(ServiceCategory.class);
        }
        return byCategory;
    }

    public void setByCategory(Map<ServiceCategory, Integer> byCategory) {
        EnumMap<ServiceCategory, Integer> copy = new EnumMap<>(ServiceCategory.class);
        if (byCategory != null) {
            for (Map.Entry<ServiceCategory, Integer> entry : byCategory.entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    copy.put(entry.getKey(), requireNonNegative(entry.getValue(), "Category count"));
                }
            }
        }
        this.byCategory = copy;
    }

    public int getCountForCategory(ServiceCategory category) {
        if (category == null || byCategory == null) {
            return 0;
        }
        return byCategory.getOrDefault(category, 0);
    }

    private static int requireNonNegative(int value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }
        return value;
    }

    @Override
    public String toString() {
        return String.format(
                "AgencySummary{totalRequests=%d, activeRequests=%d, pending=%d, underReview=%d, approved=%d, released=%d, citizens=%d, collectedFees=₱%.2f, byCategory=%s}",
                totalRequests,
                activeRequests,
                pendingCount,
                underReviewCount,
                approvedCount,
                releasedCount,
                registeredCitizens,
                totalCollectedFees,
                byCategory
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AgencySummary)) return false;
        AgencySummary that = (AgencySummary) o;
        return totalRequests == that.totalRequests
                && activeRequests == that.activeRequests
                && pendingCount == that.pendingCount
                && underReviewCount == that.underReviewCount
                && approvedCount == that.approvedCount
                && releasedCount == that.releasedCount
                && registeredCitizens == that.registeredCitizens
                && Double.compare(that.totalCollectedFees, totalCollectedFees) == 0
                && Objects.equals(byCategory, that.byCategory);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                totalRequests,
                activeRequests,
                pendingCount,
                underReviewCount,
                approvedCount,
                releasedCount,
                registeredCitizens,
                totalCollectedFees,
                byCategory
        );
    }
}