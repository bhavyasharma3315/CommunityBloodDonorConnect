
package javaproject;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class Service {

    Dao dao = new Dao();

    // 1. Validate contact number
    private boolean isValidContact(String contact) {
        return contact != null && contact.matches("[0-9]{10}");
    }

    // 2. Validate blood group
    private boolean isValidBloodGroup(String bloodGroup) {

        if (bloodGroup == null) {
            return false;
        }

        String[] validGroups = {
            "A+", "A-", "B+", "B-",
            "AB+", "AB-", "O+", "O-"
        };

        for (String group : validGroups) {
            if (group.equalsIgnoreCase(bloodGroup.trim())) {
                return true;
            }
        }

        return false;
    }

    // 3. Register donor
    public void registerDonor(Donor donor)
            throws ExceptionHandler, SQLException {

        if (donor.getName() == null ||
                donor.getName().trim().isEmpty()) {
            throw new ExceptionHandler("Name cannot be empty!");
        }

        if (donor.getAge() < 18 || donor.getAge() > 65) {
            throw new ExceptionHandler("Enter a valid age!");
        }

        if (!isValidBloodGroup(donor.getBloodGroup())) {
            throw new ExceptionHandler(
                "Invalid blood group! Enter A+, A-, B+, B-, AB+, AB-, O+ or O-."
            );
        }

        if (!isValidContact(donor.getContact())) {
            throw new ExceptionHandler(
                "Invalid contact number! Enter exactly 10 digits."
            );
        }

        if (donor.getLastDonationDate() != null &&
                donor.getLastDonationDate().isAfter(LocalDate.now())) {
            throw new ExceptionHandler(
                "Last donation date cannot be in the future!"
            );
        }

        if (dao.findDonorById(donor.getDonorId()) != null) {
            throw new ExceptionHandler("Donor ID already exists!");
        }

        dao.addDonor(donor);

        System.out.println("Donor registered successfully!");
    }

    // 4. Display all donors
    public void displayDonors() throws SQLException {

        ArrayList<Donor> donors = dao.getAllDonors();

        if (donors.isEmpty()) {
            System.out.println("No donors registered yet.");
            return;
        }

        for (Donor donor : donors) {
            System.out.println(
                "ID: " + donor.getDonorId() +
                " | Name: " + donor.getName() +
                " | Age: " + donor.getAge() +
                " | Blood Group: " + donor.getBloodGroup() +
                " | Contact: " + donor.getContact() +
                " | Last Donation: " + donor.getLastDonationDate()
            );
        }
    }

    // 5. Create blood request
    public void createRequest(BloodRequest request)
            throws ExceptionHandler, SQLException {

        if (request.getPatientName() == null ||
                request.getPatientName().trim().isEmpty()) {
            throw new ExceptionHandler("Patient name cannot be empty!");
        }

        if (!isValidBloodGroup(request.getBloodGroup())) {
            throw new ExceptionHandler("Invalid blood group!");
        }

        if (request.getUnits() <= 0) {
            throw new ExceptionHandler("Units must be greater than zero!");
        }

        if (dao.findRequestById(request.getRequestId()) != null) {
            throw new ExceptionHandler("Request ID already exists!");
        }

        request.setFulfilledUnits(0);
        request.setStatus("PENDING");

        dao.addRequest(request);

        System.out.println("Blood request created successfully!");
    }

    // 6. Blood group compatibility
    private boolean isCompatible(String donorGroup, String requiredGroup) {

        HashMap<String, ArrayList<String>> compatibility = new HashMap<>();

        compatibility.put("O-", new ArrayList<>(java.util.Arrays.asList(
            "O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"
        )));

        compatibility.put("O+", new ArrayList<>(java.util.Arrays.asList(
            "O+", "A+", "B+", "AB+"
        )));

        compatibility.put("A-", new ArrayList<>(java.util.Arrays.asList(
            "A-", "A+", "AB-", "AB+"
        )));

        compatibility.put("A+", new ArrayList<>(java.util.Arrays.asList(
            "A+", "AB+"
        )));

        compatibility.put("B-", new ArrayList<>(java.util.Arrays.asList(
            "B-", "B+", "AB-", "AB+"
        )));

        compatibility.put("B+", new ArrayList<>(java.util.Arrays.asList(
            "B+", "AB+"
        )));

        compatibility.put("AB-", new ArrayList<>(java.util.Arrays.asList(
            "AB-", "AB+"
        )));

        compatibility.put("AB+", new ArrayList<>(java.util.Arrays.asList(
            "AB+"
        )));

        if (donorGroup == null || requiredGroup == null) {
            return false;
        }

        ArrayList<String> groups =
            compatibility.get(donorGroup.toUpperCase().trim());

        return groups != null &&
            groups.contains(requiredGroup.toUpperCase().trim());
    }

    // 7. Check donation interval
    private boolean isDonationIntervalValid(Donor donor) {

        LocalDate lastDate = donor.getLastDonationDate();

        if (lastDate == null) {
            return true;
        }

        long days = ChronoUnit.DAYS.between(
            lastDate, LocalDate.now()
        );

        return days >= 90;
    }

    // 8. Search matching donors
    public ArrayList<Donor> searchMatchingDonors(String requiredGroup)
            throws SQLException, ExceptionHandler {

        if (!isValidBloodGroup(requiredGroup)) {
            throw new ExceptionHandler("Invalid blood group!");
        }

        ArrayList<Donor> donors = dao.getAllDonors();

        ArrayList<Donor> matching = donors.stream()
            .filter(d -> d.getAge() >= 18 && d.getAge() <= 65)
            .filter(d -> isCompatible(
                d.getBloodGroup(), requiredGroup
            ))
            .filter(d -> isDonationIntervalValid(d))
            .collect(Collectors.toCollection(ArrayList::new));

        if (matching.isEmpty()) {
            System.out.println("No matching donors found.");
        } else {
            System.out.println("Matching donors:");

            for (Donor donor : matching) {
                System.out.println(
                    "ID: " + donor.getDonorId() +
                    " | Name: " + donor.getName() +
                    " | Blood Group: " + donor.getBloodGroup() +
                    " | Contact: " + donor.getContact()
                );
            }
        }

        return matching;
    }

    // 9. Allocate donor to request
    public void allocateDonor(int donorId, int requestId)
            throws ExceptionHandler, SQLException {

        Donor donor = dao.findDonorById(donorId);
        BloodRequest request = dao.findRequestById(requestId);

        if (donor == null) {
            throw new ExceptionHandler("Donor not found!");
        }

        if (request == null) {
            throw new ExceptionHandler("Blood request not found!");
        }

        if ("FULFILLED".equalsIgnoreCase(request.getStatus())) {
            throw new ExceptionHandler("Request is already fulfilled!");
        }

        ArrayList<Donor> matching =
            searchMatchingDonors(request.getBloodGroup());

        boolean eligible = matching.stream()
            .anyMatch(d -> d.getDonorId() == donorId);

        if (!eligible) {
            throw new ExceptionHandler(
                "This donor is not eligible for this request!"
            );
        }

        ArrayList<Allocation> allocations = dao.getAllAllocations();

        for (Allocation allocation : allocations) {

            if (allocation.getDonorId() == donorId &&
                    allocation.getRequestId() == requestId) {
                throw new ExceptionHandler(
                    "This donor is already allocated to this request!"
                );
            }

            if (allocation.getDonorId() == donorId &&
                    "ACCEPTED".equalsIgnoreCase(allocation.getResponse()) &&
                    !allocation.isCompleted()) {
                throw new ExceptionHandler(
                    "This donor already has an active accepted allocation!"
                );
            }
        }

        Allocation allocation = new Allocation(0, donorId, requestId);

        dao.addAllocation(allocation);

        System.out.println("Donor allocated successfully!");
    }

    // 10. Update donor response
    public void updateResponse(int allocationId, String response)
            throws ExceptionHandler, SQLException {

        if (response == null ||
                (!response.equalsIgnoreCase("ACCEPTED") &&
                 !response.equalsIgnoreCase("REJECTED"))) {
            throw new ExceptionHandler(
                "Response must be ACCEPTED or REJECTED!"
            );
        }

        ArrayList<Allocation> allocations = dao.getAllAllocations();

        Allocation found = null;

        for (Allocation allocation : allocations) {
            if (allocation.getAllocationId() == allocationId) {
                found = allocation;
                break;
            }
        }

        if (found == null) {
            throw new ExceptionHandler("Allocation not found!");
        }

        if (found.isCompleted()) {
            throw new ExceptionHandler(
                "Completed allocation cannot be changed!"
            );
        }

        dao.updateResponse(allocationId, response.toUpperCase());

        System.out.println("Response updated successfully!");
    }

    // 11. Complete donation
    public void completeDonation(int allocationId)
            throws ExceptionHandler, SQLException {

        ArrayList<Allocation> allocations = dao.getAllAllocations();

        Allocation allocationFound = null;

        for (Allocation allocation : allocations) {
            if (allocation.getAllocationId() == allocationId) {
                allocationFound = allocation;
                break;
            }
        }

        if (allocationFound == null) {
            throw new ExceptionHandler("Allocation not found!");
        }

        if (!"ACCEPTED".equalsIgnoreCase(
                allocationFound.getResponse())) {
            throw new ExceptionHandler(
                "Donation can only be completed after acceptance!"
            );
        }

        if (allocationFound.isCompleted()) {
            throw new ExceptionHandler(
                "This donation is already completed!"
            );
        }

        BloodRequest request =
            dao.findRequestById(allocationFound.getRequestId());

        if (request == null) {
            throw new ExceptionHandler("Blood request not found!");
        }

        if (request.getFulfilledUnits() >= request.getUnits()) {
            throw new ExceptionHandler(
                "Required units have already been fulfilled!"
            );
        }

        Donor donor = dao.findDonorById(
            allocationFound.getDonorId()
        );

        if (donor == null) {
            throw new ExceptionHandler("Donor not found!");
        }

        dao.completeAllocation(allocationId);

        dao.updateDonorDate(
            donor.getDonorId(), LocalDate.now()
        );

        request.setFulfilledUnits(
            request.getFulfilledUnits() + 1
        );

        if (request.getFulfilledUnits() >= request.getUnits()) {
            request.setStatus("FULFILLED");
        } else {
            request.setStatus("PARTIALLY_FULFILLED");
        }

        dao.updateRequest(request);

        System.out.println("Donation completed successfully!");
    }

    // 12. Display allocations
    public void displayAllocations() throws SQLException {

        ArrayList<Allocation> allocations = dao.getAllAllocations();

        if (allocations.isEmpty()) {
            System.out.println("No allocations available.");
            return;
        }

        for (Allocation allocation : allocations) {
            System.out.println(
                "Allocation ID: " + allocation.getAllocationId() +
                " | Donor ID: " + allocation.getDonorId() +
                " | Request ID: " + allocation.getRequestId() +
                " | Response: " + allocation.getResponse() +
                " | Completed: " + allocation.isCompleted()
            );
        }
    }

    // 13. Blood group-wise availability report
    public void availabilityReport() throws SQLException {

        ArrayList<Donor> donors = dao.getAllDonors();

        Map<String, Long> report = donors.stream()
            .filter(d -> isDonationIntervalValid(d))
            .collect(Collectors.groupingBy(
                d -> d.getBloodGroup().toUpperCase(),
                HashMap::new,
                Collectors.counting()
            ));

        System.out.println("\nBlood Group-wise Donor Availability:");

        for (String group : new String[]{
                "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"}) {

            System.out.println(
                group + " : " + report.getOrDefault(group, 0L)
            );
        }
    }

    // 14. Fulfilled request report
    public void fulfilledRequestReport() throws SQLException {

        ArrayList<BloodRequest> requests = dao.getAllRequests();

        ArrayList<BloodRequest> fulfilled = requests.stream()
            .filter(r -> "FULFILLED".equalsIgnoreCase(r.getStatus()))
            .collect(Collectors.toCollection(ArrayList::new));

        if (fulfilled.isEmpty()) {
            System.out.println("No fully fulfilled requests yet.");
            return;
        }

        System.out.println("\nFulfilled Blood Requests:");

        for (BloodRequest request : fulfilled) {
            System.out.println(
                "Request ID: " + request.getRequestId() +
                " | Patient: " + request.getPatientName() +
                " | Blood Group: " + request.getBloodGroup() +
                " | Units: " + request.getUnits()
            );
        }
    }
}
 