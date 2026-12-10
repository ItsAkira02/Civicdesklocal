package models;

public enum ServiceCategory {
    CERTIFICATION("Certification"),
    CLEARANCE("Clearance"),
    PERMIT("Permit"),
    OFFICIAL_RECORD("Official Record");

    private final String label;

    ServiceCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}