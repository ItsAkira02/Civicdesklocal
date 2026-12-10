package models;

import java.util.Objects;

public class AgencyStaff {
    private final String uid;
    private final String email;
    private String displayName;
    private String photoURL;
    private String employeeCode;
    private StaffRole role;
    private String officeUnit;
    private boolean active;
    private final String createdAt;
    private String updatedAt;

    public AgencyStaff(
            String uid,
            String email,
            String displayName,
            String photoURL,
            String employeeCode,
            StaffRole role,
            String officeUnit,
            boolean active,
            String createdAt,
            String updatedAt) {
        if (uid == null || uid.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff UID must not be null or blank.");
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff display name must not be null or blank.");
        }
        this.role = Objects.requireNonNull(role, "Staff role must not be null.");

        this.uid = uid.trim();
        this.email = (email != null) ? email.trim() : "";
        this.displayName = displayName.trim();
        this.photoURL = (photoURL != null) ? photoURL.trim() : "";
        this.employeeCode = (employeeCode != null) ? employeeCode.trim() : "";
        this.officeUnit = (officeUnit != null) ? officeUnit.trim() : "";
        this.active = active;
        this.createdAt = (createdAt != null) ? createdAt.trim() : "";
        this.updatedAt = (updatedAt != null) ? updatedAt.trim() : "";
    }

    public String getId() {
        return uid;
    }

    public String getUid() {
        return uid;
    }

    public String getEmail() {
        return email;
    }

    public String getFullName() {
        return displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPhotoURL() {
        return photoURL;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public StaffRole getRole() {
        return role;
    }

    public String getOfficeUnit() {
        return officeUnit;
    }

    public boolean isActive() {
        return active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setDisplayName(String displayName) {
        if (displayName == null || displayName.trim().isEmpty()) {
            throw new IllegalArgumentException("Staff display name must not be null or blank.");
        }
        this.displayName = displayName.trim();
    }

    public void setPhotoURL(String photoURL) {
        this.photoURL = (photoURL != null) ? photoURL.trim() : "";
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = (employeeCode != null) ? employeeCode.trim() : "";
    }

    public void setRole(StaffRole role) {
        this.role = Objects.requireNonNull(role, "Staff role must not be null.");
    }

    public void setOfficeUnit(String officeUnit) {
        this.officeUnit = (officeUnit != null) ? officeUnit.trim() : "";
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = (updatedAt != null) ? updatedAt.trim() : "";
    }

    public String getRoleLabel() {
        return (role != null) ? role.getLabel() : "";
    }

    public boolean isAdmin() {
        return active && role == StaffRole.ADMIN;
    }

    public boolean isActiveStaff() {
        return active && (role == StaffRole.ADMIN || role == StaffRole.OFFICER || role == StaffRole.CLERK);
    }

    public boolean canReview() {
        return isActiveStaff();
    }

    public boolean canApprove() {
        return active && (role == StaffRole.ADMIN || role == StaffRole.OFFICER);
    }

    public boolean canRelease() {
        return isActiveStaff();
    }

    public String getDisplayLabel() {
        String name = (displayName != null && !displayName.isEmpty()) ? displayName : "Unknown Staff";
        String roleLabel = getRoleLabel();
        return roleLabel.isEmpty() ? name : name + " · " + roleLabel;
    }

    @Override
    public String toString() {
        return getDisplayLabel();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AgencyStaff)) return false;
        AgencyStaff that = (AgencyStaff) o;
        return active == that.active
                && Objects.equals(uid, that.uid)
                && Objects.equals(email, that.email)
                && Objects.equals(displayName, that.displayName)
                && Objects.equals(photoURL, that.photoURL)
                && Objects.equals(employeeCode, that.employeeCode)
                && role == that.role
                && Objects.equals(officeUnit, that.officeUnit)
                && Objects.equals(createdAt, that.createdAt)
                && Objects.equals(updatedAt, that.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                uid,
                email,
                displayName,
                photoURL,
                employeeCode,
                role,
                officeUnit,
                active,
                createdAt,
                updatedAt
        );
    }
}