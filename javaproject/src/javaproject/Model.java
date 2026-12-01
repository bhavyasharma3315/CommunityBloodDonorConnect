
package javaproject;

import java.time.LocalDate;

// DONOR CLASS
class Donor {

    private int donorId;
    private String name;
    private String bloodGroup;
    private int age;
    private String contact;
    private LocalDate lastDonationDate;

    public Donor(int donorId, String name, String bloodGroup,
                 int age, String contact, LocalDate lastDonationDate) {

        this.donorId = donorId;
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.age = age;
        this.contact = contact;
        this.lastDonationDate = lastDonationDate;
    }

    public int getDonorId() {
        return donorId;
    }

    public String getName() {
        return name;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getAge() {
        return age;
    }

    public String getContact() {
        return contact;
    }

    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(LocalDate date) {
        this.lastDonationDate = date;
    }
}


// BLOOD REQUEST CLASS
class BloodRequest {

    private int requestId;
    private String patientName;
    private String bloodGroup;
    private int units;
    private String urgency;
    private int fulfilledUnits;
    private String status;

    public BloodRequest(int requestId, String patientName,
                        String bloodGroup, int units, String urgency) {

        this.requestId = requestId;
        this.patientName = patientName;
        this.bloodGroup = bloodGroup;
        this.units = units;
        this.urgency = urgency;
        this.fulfilledUnits = 0;
        this.status = "PENDING";
    }

    public int getRequestId() {
        return requestId;
    }

    public String getPatientName() {
        return patientName;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public int getUnits() {
        return units;
    }

    public String getUrgency() {
        return urgency;
    }

    public int getFulfilledUnits() {
        return fulfilledUnits;
    }

    public String getStatus() {
        return status;
    }

    public void setFulfilledUnits(int units) {
        this.fulfilledUnits = units;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}


// ALLOCATION CLASS
class Allocation {

    private int allocationId;
    private int donorId;
    private int requestId;
    private String response;
    private boolean completed;

    public Allocation(int allocationId, int donorId, int requestId) {

        this.allocationId = allocationId;
        this.donorId = donorId;
        this.requestId = requestId;
        this.response = "PENDING";
        this.completed = false;
    }

    public int getAllocationId() {
        return allocationId;
    }

    public int getDonorId() {
        return donorId;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getResponse() {
        return response;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
