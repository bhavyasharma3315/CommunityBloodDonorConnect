
package javaproject;

import java.util.Scanner;
import java.util.ArrayList;
import java.time.LocalDate;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Service service = new Service();

        // Initialize database
        DBConnection.initializeDatabase();

        int choice;

        do {

            System.out.println("\n======================================");
            System.out.println("       COMMUNITY BLOOD DONOR CONNECT");
            System.out.println("======================================");

            System.out.println("1. Register Donor");
            System.out.println("2. View All Donors");
            System.out.println("3. Create Blood Request");
            System.out.println("4. View All Blood Requests");
            System.out.println("5. Search Eligible Donors");
            System.out.println("6. Allocate Donor to Request");
            System.out.println("7. Update Donor Response");
            System.out.println("8. Complete Donation");
            System.out.println("9. View Allocations");
            System.out.println("10. Generate Availability Report");
            System.out.println("11. Generate Fulfilled Request Report");
            System.out.println("12. Exit");

            System.out.print("\nEnter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            try {

                switch (choice) {

                    case 1:

                        System.out.println("\n--- REGISTER DONOR ---");

                        ArrayList<Donor> donors =
                                service.dao.getAllDonors();

                        int donorId = 1;

                        for (Donor d : donors) {
                            if (d.getDonorId() >= donorId) {
                                donorId = d.getDonorId() + 1;
                            }
                        }

                        System.out.print("Enter Name: ");
                        String name = sc.nextLine();

                        System.out.print("Enter Age: ");
                        int age = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Blood Group: ");
                        String bloodGroup = sc.nextLine();

                        System.out.print("Enter Contact Number: ");
                        String contact = sc.nextLine();

                        System.out.print("Enter Last Donation Date (YYYY-MM-DD), or leave blank: ");
                        String dateInput = sc.nextLine();

                        LocalDate lastDonationDate = null;

                        if (!dateInput.trim().isEmpty()) {
                            lastDonationDate = LocalDate.parse(dateInput);
                        }

                        Donor donor = new Donor(
                                donorId,
                                name,
                                bloodGroup,
                                age,
                                contact,
                                lastDonationDate
                        );

                        service.registerDonor(donor);

                        System.out.println("Donor registered successfully!");
                        System.out.println("Donor ID: " + donorId);

                        break;


                    case 2:

                        System.out.println("\n--- ALL REGISTERED DONORS ---");

                        service.displayDonors();

                        break;


                    case 3:

                        System.out.println("\n--- CREATE BLOOD REQUEST ---");

                        System.out.print("Enter Request ID: ");
                        int requestId = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Patient Name: ");
                        String patientName = sc.nextLine();

                        System.out.print("Enter Required Blood Group: ");
                        String requiredGroup = sc.nextLine();

                        System.out.print("Enter Required Units: ");
                        int units = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Urgency (HIGH/MEDIUM/LOW): ");
                        String urgency = sc.nextLine();

                        BloodRequest request = new BloodRequest(
                                requestId,
                                patientName,
                                requiredGroup,
                                units,
                                urgency
                        );

                        service.createRequest(request);

                        System.out.println("Blood request created successfully!");

                        break;


                    case 4:

                        System.out.println("\n--- ALL BLOOD REQUESTS ---");

                        ArrayList<BloodRequest> requests =
                                service.dao.getAllRequests();

                        for (BloodRequest r : requests) {

                            System.out.println("\nRequest ID: " + r.getRequestId());
                            System.out.println("Patient Name: " + r.getPatientName());
                            System.out.println("Blood Group: " + r.getBloodGroup());
                            System.out.println("Required Units: " + r.getUnits());
                            System.out.println("Urgency: " + r.getUrgency());
                            System.out.println("Fulfilled Units: " + r.getFulfilledUnits());
                            System.out.println("Status: " + r.getStatus());
                        }

                        break;


                    case 5:

                        System.out.println("\n--- SEARCH ELIGIBLE DONORS ---");

                        System.out.print("Enter Required Blood Group: ");
                        String searchGroup = sc.nextLine();

                        service.searchMatchingDonors(searchGroup);

                        break;


                    case 6:

                        System.out.println("\n--- ALLOCATE DONOR ---");

                        System.out.print("Enter Donor ID: ");
                        int allocateDonorId = sc.nextInt();

                        System.out.print("Enter Request ID: ");
                        int allocateRequestId = sc.nextInt();
                        sc.nextLine();

                        service.allocateDonor(
                                allocateDonorId,
                                allocateRequestId
                        );

                        System.out.println("Allocation created successfully!");

                        break;


                    case 7:

                        System.out.println("\n--- UPDATE DONOR RESPONSE ---");

                        System.out.print("Enter Allocation ID: ");
                        int responseId = sc.nextInt();
                        sc.nextLine();

                        System.out.print("Enter Response (ACCEPTED/REJECTED): ");
                        String response = sc.nextLine();

                        service.updateResponse(responseId, response);

                        System.out.println("Donor response updated!");

                        break;


                    case 8:

                        System.out.println("\n--- COMPLETE DONATION ---");

                        System.out.print("Enter Allocation ID: ");
                        int completeId = sc.nextInt();
                        sc.nextLine();

                        service.completeDonation(completeId);

                        System.out.println("Donation completed successfully!");

                        break;


                    case 9:

                        System.out.println("\n--- ALL ALLOCATIONS ---");

                        service.displayAllocations();

                        break;


                    case 10:

                        System.out.println("\n--- DONOR AVAILABILITY REPORT ---");

                        service.availabilityReport();

                        break;


                    case 11:

                        System.out.println("\n--- FULFILLED REQUEST REPORT ---");

                        service.fulfilledRequestReport();

                        break;


                    case 12:

                        System.out.println("\nThank you for using Community Blood Donor Connect!");

                        break;


                    default:

                        System.out.println("Invalid choice! Please try again.");

                }

            } catch (ExceptionHandler e) {

                System.out.println("Error: " + e.getMessage());

            } catch (SQLException e) {

                System.out.println("Database Error: " + e.getMessage());

            } catch (Exception e) {

                System.out.println("Something went wrong: " + e.getMessage());

            }

        } while (choice != 12);

        sc.close();

    }
}
