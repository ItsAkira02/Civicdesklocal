package models;

import java.util.Locale;
import java.util.Objects;

public class Citizen {
    private final String id;
    private final String citizenCode;
    private String firstName;
    private String middleName;
    private String lastName;
    private String birthDate;
    private String contactNumber;
    private String email;
    private String address;
    private String district;
    private String idType;
    private String idNumber;
    private final String registeredAt;
    private final String createdBy;

    public Citizen(
            String id,
            String citizenCode,
            String firstName,
            String middleName,
            String lastName,
            String birthDate,
            String contactNumber,
            String email,
            String address,
            String district,
            String idType,
            String idNumber,
            String registeredAt,
            String createdBy) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Citizen ID is required.");
        }
        if (citizenCode == null || citizenCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Citizen code is required.");
        }
        if (firstName == null || firstName.trim().isEmpty() || lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Citizen first name and last name are required.");
        }
        if (idNumber == null || idNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Valid ID number is required.");
        }

        this.id = id.trim();
        this.citizenCode = citizenCode.trim();
        this.firstName = truncate(firstName.trim(), 80);
        this.middleName = truncate(middleName != null ? middleName.trim() : "", 80);
        this.lastName = truncate(lastName.trim(), 80);
        this.birthDate = truncate(birthDate != null ? birthDate.trim() : "", 32);
        this.contactNumber = truncate(contactNumber != null ? contactNumber.trim() : "", 40);
        this.email = truncate(email != null ? email.trim() : "", 200);
        this.address = truncate(address != null ? address.trim() : "", 240);
        this.district = truncate(district != null ? district.trim() : "", 120);
        this.idType = truncate(idType != null ? idType.trim() : "", 80);
        this.idNumber = truncate(idNumber.trim(), 80);
        this.registeredAt = (registeredAt != null) ? registeredAt.trim() : "";
        this.createdBy = (createdBy != null) ? createdBy.trim() : "";
    }

    private static String truncate(String value, int maxLength) {
        if (value == null) return "";
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    public String getId() { return id; }
    public String getCitizenCode() { return citizenCode; }
    public String getFirstName() { return firstName; }
    public String getMiddleName() { return middleName; }
    public String getLastName() { return lastName; }
    public String getBirthDate() { return birthDate; }
    public String getContactNumber() { return contactNumber; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getDistrict() { return district; }
    public String getIdType() { return idType; }
    public String getIdNumber() { return idNumber; }
    public String getRegisteredAt() { return registeredAt; }
    public String getCreatedBy() { return createdBy; }

    public String getFullName() {
        String middleInitial = (middleName != null && !middleName.isEmpty())
                ? " " + Character.toUpperCase(middleName.charAt(0)) + "."
                : "";
        return lastName + ", " + firstName + middleInitial;
    }

    public String getNaturalName() {
        String middle = (middleName != null && !middleName.isEmpty()) ? " " + middleName : "";
        return firstName + middle + " " + lastName;
    }

    public String getFormattedAddress() {
        return address + ", " + district;
    }

    public boolean matchesQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return true;
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        return (citizenCode != null && citizenCode.toLowerCase(Locale.ROOT).contains(q))
                || getFullName().toLowerCase(Locale.ROOT).contains(q)
                || getNaturalName().toLowerCase(Locale.ROOT).contains(q)
                || (contactNumber != null && contactNumber.toLowerCase(Locale.ROOT).contains(q))
                || (district != null && district.toLowerCase(Locale.ROOT).contains(q))
                || (idNumber != null && idNumber.toLowerCase(Locale.ROOT).contains(q));
    }

    public void updateContactDetails(String contactNumber, String email, String address, String district) {
        String contact = truncate(contactNumber != null ? contactNumber.trim() : "", 40);
        String addr = truncate(address != null ? address.trim() : "", 240);
        String dist = truncate(district != null ? district.trim() : "", 120);
        String mail = truncate(email != null ? email.trim() : "", 200);

        if (contact.length() < 3) {
            throw new IllegalArgumentException("Contact number must be at least 3 characters.");
        }
        if (addr.length() < 2) {
            throw new IllegalArgumentException("Street / house address must be at least 2 characters.");
        }
        if (dist.length() < 2) {
            throw new IllegalArgumentException("District / Barangay is required.");
        }

        this.contactNumber = contact;
        this.email = mail;
        this.address = addr;
        this.district = dist;
    }

    @Override
    public String toString() {
        return citizenCode + " - " + getFullName();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Citizen)) return false;
        Citizen citizen = (Citizen) o;
        return Objects.equals(id, citizen.id)
                && Objects.equals(citizenCode, citizen.citizenCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, citizenCode);
    }
}