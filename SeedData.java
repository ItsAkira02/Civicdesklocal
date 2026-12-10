package models;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class SeedData {
    private static final String DEFAULT_ADMIN_UID = "staff-admin-01";

    private SeedData() {
    }

    private static String resolveAdminUid(String adminUid) {
        return (adminUid != null && !adminUid.trim().isEmpty())
                ? adminUid.trim()
                : DEFAULT_ADMIN_UID;
    }

    public static List<Citizen> buildSeedCitizens(String adminUid) {
        String creatorUid = resolveAdminUid(adminUid);
        List<Citizen> list = new ArrayList<>();

        list.add(new Citizen(
                "cit-1", "CIT-2026-0041",
                "Lourdes", "Bautista", "Reyes",
                "1986-04-18", "0917-542-8190", "lourdes.reyes@example.ph",
                "42 Mabini St.", "District 1 - Poblacion",
                "National ID", "PSN-4821-9034-1120",
                "2026-11-12T08:30:00.000Z", creatorUid
        ));

        list.add(new Citizen(
                "cit-2", "CIT-2026-0042",
                "Daniel", "Soriano", "Navarro",
                "1991-09-07", "0928-314-7721", "daniel.navarro@example.ph",
                "118 Rizal Ave., Unit 3B", "District 2 - San Roque",
                "Driver's License", "N02-14-098412",
                "2026-11-18T10:15:00.000Z", creatorUid
        ));

        list.add(new Citizen(
                "cit-3", "CIT-2026-0043",
                "Teresita", "Ocampo", "De Leon",
                "1974-01-25", "0919-880-4312", "teresita.deleon@example.ph",
                "7 Burgos Ext.", "District 3 - Santa Cruz",
                "Passport", "P7428190A",
                "2026-11-22T13:45:00.000Z", creatorUid
        ));

        list.add(new Citizen(
                "cit-4", "CIT-2026-0044",
                "Jericho", "Pineda", "Alvarez",
                "1998-07-12", "0915-209-6645", "jericho.alvarez@example.ph",
                "29 Katipunan St.", "District 1 - Poblacion",
                "Postal ID", "PRN-88201934",
                "2026-11-26T09:10:00.000Z", creatorUid
        ));

        list.add(new Citizen(
                "cit-5", "CIT-2026-0045",
                "Marisol", "Fernandez", "Castillo",
                "1983-11-03", "0927-612-9048", "marisol.castillo@example.ph",
                "84 Del Pilar St.", "District 4 - Maligaya",
                "UMID", "CRN-0112-4982103-4",
                "2026-11-29T14:20:00.000Z", creatorUid
        ));

        list.add(new Citizen(
                "cit-6", "CIT-2026-0046",
                "Rafael", "Tolentino", "Gomez",
                "1969-05-30", "0918-455-1209", "rafael.gomez@example.ph",
                "15 Bonifacio Blvd.", "District 2 - San Roque",
                "Senior Citizen ID", "SC-2024-09182",
                "2026-12-01T11:00:00.000Z", creatorUid
        ));

        return list;
    }

    public static List<ServiceRequest> buildSeedRequests(String adminUid) {
        String creatorUid = resolveAdminUid(adminUid);
        List<ServiceRequest> list = new ArrayList<>();

        // 1. REQ-2026-0101 (Released)
        list.add(new ServiceRequest(
                "req-1", "REQ-2026-0101", "cit-1",
                "SRV-PRM-BUS", "Business Permit Renewal", ServiceCategory.PERMIT,
                "Annual 2027 renewal for Reyes General Merchandise",
                RequestStatus.RELEASED, 850.0,
                "2026-11-25T09:05:00.000Z", "2026-11-28T15:30:00.000Z",
                creatorUid,
                "All zoning and sanitary clearances verified against 2026 records.",
                Arrays.asList("Previous Business Permit", "Sanitary Clearance", "Fire Safety Certificate"),
                Arrays.asList(
                        new StatusLogEntry(RequestStatus.PENDING, "2026-11-25T09:05:00.000Z", "stf-clerk", "Roberto Villanueva", "Application received at Frontline Window 2 with complete attachments."),
                        new StatusLogEntry(RequestStatus.UNDER_REVIEW, "2026-11-26T10:15:00.000Z", "stf-officer", "Maria Elena Santos", "Forwarded to Business Licensing evaluation desk for tax assessment."),
                        new StatusLogEntry(RequestStatus.APPROVED, "2026-11-27T14:00:00.000Z", creatorUid, "Agency Administrator", "Approved for release upon settlement of renewal fee."),
                        new StatusLogEntry(RequestStatus.RELEASED, "2026-11-28T15:30:00.000Z", "stf-officer", "Maria Elena Santos", "Permit certificate printed, sealed, and claimed by applicant.")
                ),
                new ReleaseRecord("REL-2026-0084", "2026-11-28T15:30:00.000Z", "stf-officer", "Maria Elena Santos", "Lourdes B. Reyes", "OR-991420"),
                creatorUid
        ));

        // 2. REQ-2026-0102 (Released)
        list.add(new ServiceRequest(
                "req-2", "REQ-2026-0102", "cit-2",
                "SRV-REC-BIR", "Certified True Copy of Birth Record", ServiceCategory.OFFICIAL_RECORD,
                "Passport application and employment verification",
                RequestStatus.RELEASED, 120.0,
                "2026-11-29T08:45:00.000Z", "2026-12-01T11:20:00.000Z",
                creatorUid,
                "Registry Book Vol. 18, Page 44 verified.",
                Collections.singletonList("Requestor Valid ID"),
                Arrays.asList(
                        new StatusLogEntry(RequestStatus.PENDING, "2026-11-29T08:45:00.000Z", "stf-clerk", "Roberto Villanueva", "Request logged for Civil Registry archive retrieval."),
                        new StatusLogEntry(RequestStatus.UNDER_REVIEW, "2026-11-30T09:10:00.000Z", "stf-officer", "Maria Elena Santos", "Archive ledger retrieved and matched against digital index."),
                        new StatusLogEntry(RequestStatus.APPROVED, "2026-11-30T16:00:00.000Z", creatorUid, "Agency Administrator", "Certified true copy signed and dry-sealed."),
                        new StatusLogEntry(RequestStatus.RELEASED, "2026-12-01T11:20:00.000Z", "stf-clerk", "Roberto Villanueva", "Released directly to applicant after ID verification.")
                ),
                new ReleaseRecord("REL-2026-0085", "2026-12-01T11:20:00.000Z", "stf-clerk", "Roberto Villanueva", "Daniel S. Navarro", "OR-991508"),
                creatorUid
        ));

        // 3. REQ-2026-0103 (Approved)
        list.add(new ServiceRequest(
                "req-3", "REQ-2026-0103", "cit-3",
                "SRV-CLR-TAX", "Real Property Tax Clearance", ServiceCategory.CLEARANCE,
                "Bank loan collateral requirement (Lot 14, Block 6)",
                RequestStatus.APPROVED, 150.0,
                "2026-12-01T13:15:00.000Z", "2026-12-03T16:10:00.000Z",
                creatorUid,
                "Ready for pickup at Window 1; applicant notified via SMS.",
                Arrays.asList("Tax Declaration Copy", "Latest Official Tax Receipt", "Owner Valid ID"),
                Arrays.asList(
                        new StatusLogEntry(RequestStatus.PENDING, "2026-12-01T13:15:00.000Z", "stf-clerk", "Roberto Villanueva", "Logged with attached 2026 real property tax receipt."),
                        new StatusLogEntry(RequestStatus.UNDER_REVIEW, "2026-12-02T10:00:00.000Z", "stf-officer", "Maria Elena Santos", "Confirmed zero arrears in Municipal Treasury ledger."),
                        new StatusLogEntry(RequestStatus.APPROVED, "2026-12-03T16:10:00.000Z", "stf-officer", "Maria Elena Santos", "Clearance certificate signed and queued for citizen release.")
                ),
                null,
                creatorUid
        ));

        // 4. REQ-2026-0104 (Under Review)
        list.add(new ServiceRequest(
                "req-4", "REQ-2026-0104", "cit-4",
                "SRV-CLR-GEN", "Municipal Good Standing Clearance", ServiceCategory.CLEARANCE,
                "Pre-employment requirement for Provincial Engineering Office",
                RequestStatus.UNDER_REVIEW, 100.0,
                "2026-12-02T10:30:00.000Z", "2026-12-03T11:45:00.000Z",
                creatorUid,
                "Awaiting final verification from District 1 records.",
                Arrays.asList("Valid Government ID", "Community Tax Certificate (Cedula)", "1x1 ID Photo"),
                Arrays.asList(
                        new StatusLogEntry(RequestStatus.PENDING, "2026-12-02T10:30:00.000Z", "stf-clerk", "Roberto Villanueva", "Application encoded at Window 2."),
                        new StatusLogEntry(RequestStatus.UNDER_REVIEW, "2026-12-03T11:45:00.000Z", "stf-officer", "Maria Elena Santos", "Checking local ordinance and district blotter index.")
                ),
                null,
                creatorUid
        ));

        // 5. REQ-2026-0105 (Under Review)
        list.add(new ServiceRequest(
                "req-5", "REQ-2026-0105", "cit-5",
                "SRV-PRM-SAN", "Sanitary & Health Permit", ServiceCategory.PERMIT,
                "Permit for Castillo Bakery & Cafe branch opening",
                RequestStatus.UNDER_REVIEW, 300.0,
                "2026-12-03T08:50:00.000Z", "2026-12-03T14:20:00.000Z",
                creatorUid,
                "Inspection checklist submitted by Sanitary Inspector.",
                Arrays.asList("Health Card of Personnel", "Water Analysis Result", "Lease or Title Copy"),
                Arrays.asList(
                        new StatusLogEntry(RequestStatus.PENDING, "2026-12-03T08:50:00.000Z", "stf-clerk", "Roberto Villanueva", "Complete sanitation lab documents received."),
                        new StatusLogEntry(RequestStatus.UNDER_REVIEW, "2026-12-03T14:20:00.000Z", creatorUid, "Agency Administrator", "Under final review for permit issuance.")
                ),
                null,
                creatorUid
        ));

        // 6. REQ-2026-0106 (Pending)
        list.add(new ServiceRequest(
                "req-6", "REQ-2026-0106", "cit-6",
                "SRV-CERT-RES", "Certificate of Residency", ServiceCategory.CERTIFICATION,
                "Senior citizen medical assistance enrollment",
                RequestStatus.PENDING, 50.0,
                "2026-12-04T08:15:00.000Z", "2026-12-04T08:15:00.000Z",
                creatorUid,
                "Walk-in filing; queued for residency confirmation.",
                Arrays.asList("Valid Government ID", "Proof of Billing or Lease Contract"),
                Collections.singletonList(
                        new StatusLogEntry(RequestStatus.PENDING, "2026-12-04T08:15:00.000Z", "stf-clerk", "Roberto Villanueva", "Filed at Frontline Receiving Window 2.")
                ),
                null,
                creatorUid
        ));

        // 7. REQ-2026-0107 (Pending)
        list.add(new ServiceRequest(
                "req-7", "REQ-2026-0107", "cit-1",
                "SRV-CERT-IND", "Certificate of Indigency", ServiceCategory.CERTIFICATION,
                "Dependent scholarship grant application",
                RequestStatus.PENDING, 0.0,
                "2026-12-04T09:10:00.000Z", "2026-12-04T09:10:00.000Z",
                creatorUid,
                "Fee exempt per municipal social welfare ordinance.",
                Arrays.asList("Valid Government ID", "Endorsement Slip from District Office"),
                Collections.singletonList(
                        new StatusLogEntry(RequestStatus.PENDING, "2026-12-04T09:10:00.000Z", "stf-clerk", "Roberto Villanueva", "New request queued for review.")
                ),
                null,
                creatorUid
        ));

        return list;
    }
}