package models;

public enum StaffRole {
    ADMIN("admin", "Administrator"),
    OFFICER("officer", "Processing Officer"),
    CLERK("clerk", "Records Clerk"),
    PENDING("pending", "Pending Approval");

    private final String code;
    private final String label;

    StaffRole(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}