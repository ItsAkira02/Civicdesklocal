package models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class ServiceCatalogItem {
    private final String code;
    private final String name;
    private final ServiceCategory category;
    private final double fee;
    private final int processingDays;
    private final List<String> requirements;

    public ServiceCatalogItem(
            String code,
            String name,
            ServiceCategory category,
            double fee,
            int processingDays,
            List<String> requirements) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Service code must not be null or blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Service name must not be null or blank.");
        }
        this.category = Objects.requireNonNull(category, "Service category must not be null.");
        if (Double.isNaN(fee) || Double.isInfinite(fee) || fee < 0.0) {
            throw new IllegalArgumentException("Service fee must be a valid non-negative amount.");
        }
        if (processingDays < 0) {
            throw new IllegalArgumentException("Processing days cannot be negative.");
        }

        this.code = code.trim();
        this.name = name.trim();
        this.fee = fee;
        this.processingDays = processingDays;

        if (requirements == null || requirements.isEmpty()) {
            this.requirements = Collections.emptyList();
        } else {
            List<String> copy = new ArrayList<>(requirements.size());
            for (String req : requirements) {
                if (req != null && !req.trim().isEmpty()) {
                    copy.add(req.trim());
                }
            }
            this.requirements = Collections.unmodifiableList(copy);
        }
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public ServiceCategory getCategory() {
        return category;
    }

    public double getFee() {
        return fee;
    }

    public int getProcessingDays() {
        return processingDays;
    }

    public List<String> getRequirements() {
        return requirements;
    }

    public static Optional<ServiceCatalogItem> findByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            return Optional.empty();
        }
        String normalized = code.trim();
        for (ServiceCatalogItem item : SERVICE_CATALOG) {
            if (item.getCode().equalsIgnoreCase(normalized)) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    public static final List<ServiceCatalogItem> SERVICE_CATALOG = Collections.unmodifiableList(Arrays.asList(
            new ServiceCatalogItem("SRV-CERT-RES", "Certificate of Residency", ServiceCategory.CERTIFICATION, 50.0, 1,
                    Arrays.asList("Valid Government ID", "Proof of Billing or Lease Contract")),
            new ServiceCatalogItem("SRV-CERT-IND", "Certificate of Indigency", ServiceCategory.CERTIFICATION, 0.0, 1,
                    Arrays.asList("Valid Government ID", "Endorsement Slip from District Office")),
            new ServiceCatalogItem("SRV-CLR-GEN", "Municipal Good Standing Clearance", ServiceCategory.CLEARANCE, 100.0, 2,
                    Arrays.asList("Valid Government ID", "Community Tax Certificate (Cedula)", "1x1 ID Photo")),
            new ServiceCatalogItem("SRV-CLR-TAX", "Real Property Tax Clearance", ServiceCategory.CLEARANCE, 150.0, 2,
                    Arrays.asList("Tax Declaration Copy", "Latest Official Tax Receipt", "Owner Valid ID")),
            new ServiceCatalogItem("SRV-PRM-BUS", "Business Permit Renewal", ServiceCategory.PERMIT, 850.0, 3,
                    Arrays.asList("Previous Business Permit", "Sanitary Clearance", "Fire Safety Certificate")),
            new ServiceCatalogItem("SRV-PRM-SAN", "Sanitary & Health Permit", ServiceCategory.PERMIT, 300.0, 2,
                    Arrays.asList("Health Card of Personnel", "Water Analysis Result", "Lease or Title Copy")),
            new ServiceCatalogItem("SRV-REC-BIR", "Certified True Copy of Birth Record", ServiceCategory.OFFICIAL_RECORD, 120.0, 2,
                    Arrays.asList("Requestor Valid ID", "Authorization Letter (if representative)")),
            new ServiceCatalogItem("SRV-REC-MAR", "Certified True Copy of Marriage Record", ServiceCategory.OFFICIAL_RECORD, 120.0, 2,
                    Arrays.asList("Spouse or Representative ID", "Registry Reference Details"))
    ));

    @Override
    public String toString() {
        return String.format("%s - %s (₱%.2f)", code, name, fee);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceCatalogItem)) return false;
        ServiceCatalogItem that = (ServiceCatalogItem) o;
        return Double.compare(that.fee, fee) == 0
                && processingDays == that.processingDays
                && Objects.equals(code, that.code)
                && Objects.equals(name, that.name)
                && category == that.category
                && Objects.equals(requirements, that.requirements);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code, name, category, fee, processingDays, requirements);
    }
}