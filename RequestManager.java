package models;

import java.time.Instant;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class RequestManager {
    private static final Pattern TRAILING_DIGITS = Pattern.compile("(\\d+)$");

    private final List<Citizen> citizens = new ArrayList<>();
    private final List<AgencyStaff> staffList = new ArrayList<>();
    private final List<ServiceRequest> requests = new ArrayList<>();
    private AgencyStaff activeStaff = null;

    public RequestManager() {
        initializeDefaultStaff();
    }

    private void initializeDefaultStaff() {
        String now = Instant.now().toString();
        staffList.add(new AgencyStaff(
                "staff-admin-01",
                "admin@civicdesk.gov.ph",
                "Maria Clara Santos",
                "",
                "EMP-0001",
                StaffRole.ADMIN,
                "Office of the City Registrar",
                true,
                now,
                now
        ));
        staffList.add(new AgencyStaff(
                "staff-officer-01",
                "officer@civicdesk.gov.ph",
                "Juan Dela Cruz",
                "",
                "EMP-0002",
                StaffRole.OFFICER,
                "Permits & Licensing Division",
                true,
                now,
                now
        ));
        staffList.add(new AgencyStaff(
                "staff-clerk-01",
                "clerk@civicdesk.gov.ph",
                "Ana Reyes",
                "",
                "EMP-0003",
                StaffRole.CLERK,
                "Frontline Receiving Desk",
                true,
                now,
                now
        ));
    }

    // Authentication & Session Methods
    public AgencyStaff signInByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required.");
        }
        String target = email.trim().toLowerCase(Locale.ROOT);
        for (AgencyStaff staff : staffList) {
            if (staff.getEmail() != null && staff.getEmail().trim().toLowerCase(Locale.ROOT).equals(target)) {
                if (!staff.isActive()) {
                    throw new SecurityException("This staff account is inactive or pending approval.");
                }
                this.activeStaff = staff;
                return staff;
            }
        }
        throw new IllegalArgumentException("No staff account found for email: " + email);
    }

    public void signInAsDefaultAdmin() {
        if (staffList.isEmpty()) {
            throw new IllegalStateException("No default staff accounts are initialized.");
        }
        this.activeStaff = staffList.get(0);
    }

    public void signOut() {
        this.activeStaff = null;
    }

    public boolean isSignedIn() {
        return activeStaff != null;
    }

    public boolean isActiveStaff() {
        return activeStaff != null && activeStaff.isActiveStaff();
    }

    public AgencyStaff getActiveStaff() {
        return activeStaff;
    }

    // Staff & Citizen Queries
    public List<AgencyStaff> getStaffList() {
        List<AgencyStaff> copy = new ArrayList<>(staffList);
        copy.sort(Comparator.comparing(AgencyStaff::getDisplayName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return copy;
    }

    public List<Citizen> getCitizens() {
        List<Citizen> copy = new ArrayList<>(citizens);
        copy.sort(Comparator.comparing(Citizen::getLastName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)));
        return copy;
    }

    public Citizen getCitizenById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        for (Citizen c : citizens) {
            if (Objects.equals(c.getId(), id)) {
                return c;
            }
        }
        return null;
    }

    public List<ServiceRequest> getAllRequests() {
        List<ServiceRequest> copy = new ArrayList<>(requests);
        copy.sort(Comparator.comparing(ServiceRequest::getUpdatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        return copy;
    }

    public ServiceRequest getRequestById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        for (ServiceRequest r : requests) {
            if (Objects.equals(r.getId(), id)) {
                return r;
            }
        }
        return null;
    }

    public List<ServiceRequest> getRequestsByCitizen(String citizenId) {
        List<ServiceRequest> result = new ArrayList<>();
        if (citizenId == null || citizenId.trim().isEmpty()) {
            return result;
        }
        for (ServiceRequest r : getAllRequests()) {
            if (Objects.equals(r.getCitizenId(), citizenId)) {
                result.add(r);
            }
        }
        return result;
    }

    public List<ServiceRequest> filterRequests(RequestFilterCriteria criteria) {
        List<ServiceRequest> result = new ArrayList<>();
        String q = (criteria != null && criteria.getQuery() != null)
                ? criteria.getQuery().trim().toLowerCase(Locale.ROOT)
                : "";

        for (ServiceRequest r : getAllRequests()) {
            if (criteria != null && criteria.getStatus() != null && r.getStatus() != criteria.getStatus()) {
                continue;
            }
            if (criteria != null && criteria.getCategory() != null && r.getCategory() != criteria.getCategory()) {
                continue;
            }
            if (!q.isEmpty()) {
                Citizen citizen = getCitizenById(r.getCitizenId());
                boolean matches = containsIgnoreCase(r.getReferenceNumber(), q)
                        || containsIgnoreCase(r.getServiceName(), q)
                        || containsIgnoreCase(r.getPurpose(), q)
                        || (citizen != null && citizen.matchesQuery(q));
                if (!matches) {
                    continue;
                }
            }
            result.add(r);
        }
        return result;
    }

    private int extractTrailingSeq(String code, int fallback) {
        if (code == null) {
            return fallback;
        }
        Matcher matcher = TRAILING_DIGITS.matcher(code.trim());
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    public String getSuggestedNextOrNumber() {
        int maxOr = 991508;
        for (ServiceRequest req : requests) {
            ReleaseRecord rel = req.getReleaseRecord();
            if (rel != null && rel.getOrNumber() != null && !"EXEMPT".equalsIgnoreCase(rel.getOrNumber().trim())) {
                maxOr = Math.max(maxOr, extractTrailingSeq(rel.getOrNumber(), maxOr));
            }
        }
        return "OR-" + (maxOr + 1);
    }

    public List<ServiceRequest> getReleaseLogs(String query) {
        String q = (query != null) ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<ServiceRequest> logs = new ArrayList<>();

        for (ServiceRequest r : getAllRequests()) {
            ReleaseRecord rel = r.getReleaseRecord();
            if (!r.isCompleted() || rel == null) {
                continue;
            }
            if (!q.isEmpty()) {
                Citizen citizen = getCitizenById(r.getCitizenId());
                boolean matches = containsIgnoreCase(r.getReferenceNumber(), q)
                        || containsIgnoreCase(r.getServiceName(), q)
                        || containsIgnoreCase(rel.getReleaseNumber(), q)
                        || containsIgnoreCase(rel.getClaimedBy(), q)
                        || containsIgnoreCase(rel.getOrNumber(), q)
                        || (citizen != null && containsIgnoreCase(citizen.getFullName(), q));
                if (!matches) {
                    continue;
                }
            }
            logs.add(r);
        }

        logs.sort(Comparator.comparing(
                (ServiceRequest r) -> r.getReleaseRecord().getReleasedAt(),
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return logs;
    }

    public AgencySummary getAgencySummary() {
        AgencySummary summary = new AgencySummary();
        Map<ServiceCategory, Integer> byCategory = new EnumMap<>(ServiceCategory.class);
        for (ServiceCategory cat : ServiceCategory.values()) {
            byCategory.put(cat, 0);
        }

        int pendingCount = 0;
        int underReviewCount = 0;
        int approvedCount = 0;
        int releasedCount = 0;
        double totalCollectedFees = 0.0;

        for (ServiceRequest req : requests) {
            if (req.getCategory() != null) {
                byCategory.put(req.getCategory(), byCategory.getOrDefault(req.getCategory(), 0) + 1);
            }
            if (req.getStatus() == null) {
                continue;
            }
            switch (req.getStatus()) {
                case PENDING:
                    pendingCount++;
                    break;
                case UNDER_REVIEW:
                    underReviewCount++;
                    break;
                case APPROVED:
                    approvedCount++;
                    break;
                case RELEASED:
                    releasedCount++;
                    totalCollectedFees += req.getFeeAmount();
                    break;
                default:
                    break;
            }
        }

        summary.setTotalRequests(requests.size());
        summary.setActiveRequests(pendingCount + underReviewCount + approvedCount);
        summary.setPendingCount(pendingCount);
        summary.setUnderReviewCount(underReviewCount);
        summary.setApprovedCount(approvedCount);
        summary.setReleasedCount(releasedCount);
        summary.setRegisteredCitizens(citizens.size());
        summary.setTotalCollectedFees(totalCollectedFees);
        summary.setByCategory(byCategory);
        return summary;
    }

    // Seed Data Loader
    public void loadSeedData(List<Citizen> seedCitizens, List<ServiceRequest> seedRequests) {
        this.citizens.clear();
        this.requests.clear();
        if (seedCitizens != null) {
            for (Citizen c : seedCitizens) {
                if (c != null) {
                    this.citizens.add(c);
                }
            }
        }
        if (seedRequests != null) {
            for (ServiceRequest r : seedRequests) {
                if (r != null) {
                    this.requests.add(r);
                }
            }
        }
    }

    // Citizen Operations
    public Citizen registerCitizen(
            String firstName,
            String middleName,
            String lastName,
            String birthDate,
            String contactNumber,
            String email,
            String address,
            String district,
            String idType,
            String idNumber) {

        if (activeStaff == null || !activeStaff.isActiveStaff()) {
            throw new SecurityException("Active staff permissions required to register citizens.");
        }

        String id = "cit-" + UUID.randomUUID();
        int maxSeq = 46;
        for (Citizen c : citizens) {
            maxSeq = Math.max(maxSeq, extractTrailingSeq(c.getCitizenCode(), maxSeq));
        }
        String citizenCode = String.format("CIT-%d-%04d", Year.now().getValue(), maxSeq + 1);

        Citizen citizen = new Citizen(
                id,
                citizenCode,
                firstName,
                middleName,
                lastName,
                birthDate,
                contactNumber,
                email,
                address,
                district,
                idType,
                idNumber,
                Instant.now().toString(),
                activeStaff.getUid()
        );
        citizens.add(citizen);
        return citizen;
    }

    public Citizen updateCitizenContact(
            String citizenId,
            String contactNumber,
            String email,
            String address,
            String district) {
        if (activeStaff == null || !activeStaff.isActiveStaff()) {
            throw new SecurityException("Active staff permissions required to update citizen records.");
        }
        Citizen existing = getCitizenById(citizenId);
        if (existing == null) {
            throw new IllegalArgumentException("Citizen record not found.");
        }
        existing.updateContactDetails(contactNumber, email, address, district);
        return existing;
    }

    public void deleteCitizen(String citizenId) {
        if (activeStaff == null || !activeStaff.isAdmin()) {
            throw new SecurityException("Only an Administrator can delete citizen records.");
        }
        if (getCitizenById(citizenId) == null) {
            throw new IllegalArgumentException("Citizen record not found.");
        }
        if (!getRequestsByCitizen(citizenId).isEmpty()) {
            throw new IllegalStateException("Cannot delete citizen profile while service requests are linked to this record.");
        }
        citizens.removeIf(c -> Objects.equals(c.getId(), citizenId));
    }

    // Service Request Operations
    public ServiceRequest createServiceRequest(
            String citizenId,
            String serviceCode,
            String purpose,
            String notes,
            List<String> submittedRequirements) {
        if (activeStaff == null || !activeStaff.isActiveStaff()) {
            throw new SecurityException("Active staff permissions required to submit requests.");
        }
        Citizen citizen = getCitizenById(citizenId);
        if (citizen == null) {
            throw new IllegalArgumentException("Please select a valid registered citizen.");
        }

        ServiceCatalogItem catalogItem = null;
        if (serviceCode != null) {
            for (ServiceCatalogItem item : ServiceCatalogItem.SERVICE_CATALOG) {
                if (item.getCode().equalsIgnoreCase(serviceCode.trim())) {
                    catalogItem = item;
                    break;
                }
            }
        }
        if (catalogItem == null) {
            throw new IllegalArgumentException("Please select a valid service type.");
        }
        if (purpose == null || purpose.trim().isEmpty()) {
            throw new IllegalArgumentException("Purpose of request is required.");
        }

        String id = "req-" + UUID.randomUUID();
        String now = Instant.now().toString();
        int maxReqSeq = 107;
        for (ServiceRequest r : requests) {
            maxReqSeq = Math.max(maxReqSeq, extractTrailingSeq(r.getReferenceNumber(), maxReqSeq));
        }
        String referenceNumber = String.format("REQ-%d-%04d", Year.now().getValue(), maxReqSeq + 1);

        List<StatusLogEntry> initialHistory = Collections.singletonList(
                new StatusLogEntry(
                        RequestStatus.PENDING,
                        now,
                        activeStaff.getUid(),
                        activeStaff.getFullName(),
                        "Service request submitted and queued for review."
                )
        );

        List<String> safeRequirements = (submittedRequirements != null)
                ? Collections.unmodifiableList(new ArrayList<>(submittedRequirements))
                : Collections.emptyList();

        ServiceRequest request = new ServiceRequest(
                id,
                referenceNumber,
                citizen.getId(),
                catalogItem.getCode(),
                catalogItem.getName(),
                catalogItem.getCategory(),
                purpose.trim(),
                RequestStatus.PENDING,
                catalogItem.getFee(),
                now,
                now,
                activeStaff.getUid(),
                notes != null ? notes.trim() : "",
                safeRequirements,
                initialHistory,
                null,
                activeStaff.getUid()
        );
        requests.add(request);
        return request;
    }

    public ServiceRequest transitionRequestStatus(
            String requestId,
            RequestStatus nextStatus,
            String remarks,
            String claimedByInput,
            String orNumberInput) {
        if (activeStaff == null || !activeStaff.isActiveStaff()) {
            throw new SecurityException("Active staff permissions required.");
        }
        if (nextStatus == null) {
            throw new IllegalArgumentException("Next status is required.");
        }
        ServiceRequest existingReq = getRequestById(requestId);
        if (existingReq == null) {
            throw new IllegalArgumentException("Service request record not found.");
        }

        String releaseNumber = null;
        String claimedBy = null;
        String orNumber = null;

        if (nextStatus == RequestStatus.RELEASED) {
            int maxRelSeq = 85;
            for (ServiceRequest r : requests) {
                if (r.getReleaseRecord() != null && r.getReleaseRecord().getReleaseNumber() != null) {
                    maxRelSeq = Math.max(maxRelSeq, extractTrailingSeq(r.getReleaseRecord().getReleaseNumber(), maxRelSeq));
                }
            }
            Citizen citizen = getCitizenById(existingReq.getCitizenId());
            releaseNumber = String.format("REL-%d-%04d", Year.now().getValue(), maxRelSeq + 1);
            claimedBy = (claimedByInput != null && !claimedByInput.trim().isEmpty())
                    ? claimedByInput.trim()
                    : (citizen != null ? citizen.getFullName() : "Applicant");
            orNumber = (existingReq.getFeeAmount() == 0)
                    ? "EXEMPT"
                    : ((orNumberInput != null && !orNumberInput.trim().isEmpty())
                    ? orNumberInput.trim()
                    : getSuggestedNextOrNumber());
        }

        existingReq.updateStatus(nextStatus, activeStaff, remarks, releaseNumber, claimedBy, orNumber);
        return existingReq;
    }

    public void updateRequestNotes(String requestId, String notes) {
        if (activeStaff == null || !activeStaff.isActiveStaff()) {
            throw new SecurityException("Active staff permissions required.");
        }
        ServiceRequest req = getRequestById(requestId);
        if (req == null) {
            throw new IllegalArgumentException("Service request record not found.");
        }
        req.updateNotes(notes);
    }

    public void deleteRequest(String requestId) {
        if (activeStaff == null || !activeStaff.isAdmin()) {
            throw new SecurityException("Only an Administrator can delete service request records.");
        }
        if (getRequestById(requestId) == null) {
            throw new IllegalArgumentException("Service request record not found.");
        }
        requests.removeIf(r -> Objects.equals(r.getId(), requestId));
    }

    public void updateUserAccessByAdmin(
            String targetUid,
            StaffRole role,
            boolean active,
            String employeeCode,
            String officeUnit) {
        if (activeStaff == null || !activeStaff.isAdmin()) {
            throw new SecurityException("Only an Administrator can manage user roles and access.");
        }
        if (targetUid == null || targetUid.trim().isEmpty()) {
            throw new IllegalArgumentException("Target staff UID is required.");
        }
        if (role == null) {
            throw new IllegalArgumentException("Staff role is required.");
        }
        String normalizedUid = targetUid.trim();
        if (normalizedUid.equals(activeStaff.getUid()) && (role != StaffRole.ADMIN || !active)) {
            throw new IllegalStateException("You cannot demote or deactivate your own Administrator account while signed in.");
        }
        for (AgencyStaff staff : staffList) {
            if (Objects.equals(staff.getUid(), normalizedUid)) {
                staff.setRole(role);
                staff.setActive(active);
                staff.setEmployeeCode(employeeCode != null ? employeeCode.trim() : "");
                String unit = (officeUnit != null && !officeUnit.trim().isEmpty())
                        ? officeUnit.trim()
                        : "Public Services Desk";
                staff.setOfficeUnit(unit);
                staff.setUpdatedAt(Instant.now().toString());
                return;
            }
        }
        throw new IllegalArgumentException("Staff member not found.");
    }

    private static boolean containsIgnoreCase(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }
}