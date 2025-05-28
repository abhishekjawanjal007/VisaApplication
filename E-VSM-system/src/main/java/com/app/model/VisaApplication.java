package com.app.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "visa_applications")
public class VisaApplication {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Personal Information
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;
//    
    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false)
    private Gender gender;
    
    @Column(name = "nationality", nullable = false, length = 50)
    private String nationality;
    
    // Passport Information
    @Column(name = "passport_number", nullable = false, unique = true, length = 20)
    private String passportNumber;
    
    @Column(name = "passport_issue_date", nullable = false)
    private LocalDate passportIssueDate;
    
    @Column(name = "passport_expiry_date", nullable = false)
    private LocalDate passportExpiryDate;
    
    // Visa Information
    @Enumerated(EnumType.STRING)
    @Column(name = "visa_type", nullable = false)
    private VisaType visaType;
    
    @Column(name = "planned_arrival", nullable = false)
    private LocalDate plannedArrival;
    
    @Column(name = "planned_departure")
    private LocalDate plannedDeparture;
    
    // Contact Information
    @Column(name = "email", nullable = false, length = 100)
    private String email;
    
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;
    
    @Column(name = "purpose", length = 500)
    private String purpose;
    
    // Application Status and Metadata
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApplicationStatus status = ApplicationStatus.PENDING;
    
    @Column(name = "application_date", nullable = false)
    private LocalDateTime applicationDate;
    
    @Column(name = "processing_date")
    private LocalDateTime processingDate;
    
    @Column(name = "decision_date")
    private LocalDateTime decisionDate;
    
    @Column(name = "admin_remarks", length = 1000)
    private String adminRemarks;
    
    // User Relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // Constructors
    public VisaApplication() {
        this.applicationDate = LocalDateTime.now();
    }
    
    public VisaApplication(String fullName, String nationality, String passportNumber, User user) {
        this();
        this.fullName = fullName;
        this.nationality = nationality;
        this.passportNumber = passportNumber;
        this.user = user;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    public Gender getGender() {
        return gender;
    }
    
    public void setGender(Gender gender) {
        this.gender = gender;
    }
    
    public String getNationality() {
        return nationality;
    }
    
    public void setNationality(String nationality) {
        this.nationality = nationality;
    }
    
    public String getPassportNumber() {
        return passportNumber;
    }
    
    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }
    
    public LocalDate getPassportIssueDate() {
        return passportIssueDate;
    }
    
    public void setPassportIssueDate(LocalDate passportIssueDate) {
        this.passportIssueDate = passportIssueDate;
    }
    
    public LocalDate getPassportExpiryDate() {
        return passportExpiryDate;
    }
    
    public void setPassportExpiryDate(LocalDate passportExpiryDate) {
        this.passportExpiryDate = passportExpiryDate;
    }
    
    public VisaType getVisaType() {
        return visaType;
    }
    
    public void setVisaType(VisaType visaType) {
        this.visaType = visaType;
    }
    
    public LocalDate getPlannedArrival() {
        return plannedArrival;
    }
    
    public void setPlannedArrival(LocalDate plannedArrival) {
        this.plannedArrival = plannedArrival;
    }
    
    public LocalDate getPlannedDeparture() {
        return plannedDeparture;
    }
    
    public void setPlannedDeparture(LocalDate plannedDeparture) {
        this.plannedDeparture = plannedDeparture;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhone() {
        return phone;
    }
    
    public void setPhone(String phone) {
        this.phone = phone;
    }
    
    public String getPurpose() {
        return purpose;
    }
    
    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }
    
    public ApplicationStatus getStatus() {
        return status;
    }
    
    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
    
    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }
    
    public void setApplicationDate(LocalDateTime applicationDate) {
        this.applicationDate = applicationDate;
    }
    
    public LocalDateTime getProcessingDate() {
        return processingDate;
    }
    
    public void setProcessingDate(LocalDateTime processingDate) {
        this.processingDate = processingDate;
    }
    
    public LocalDateTime getDecisionDate() {
        return decisionDate;
    }
    
    public void setDecisionDate(LocalDateTime decisionDate) {
        this.decisionDate = decisionDate;
    }
    
    public String getAdminRemarks() {
        return adminRemarks;
    }
    
    public void setAdminRemarks(String adminRemarks) {
        this.adminRemarks = adminRemarks;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    // Utility methods
    public boolean isExpired() {
        return passportExpiryDate != null && passportExpiryDate.isBefore(LocalDate.now());
    }
    
    public boolean isProcessed() {
        return status == ApplicationStatus.APPROVED || status == ApplicationStatus.REJECTED;
    }

    public long getDaysUntilArrival() {
        if (plannedArrival == null) return -1;
        return LocalDate.now().until(plannedArrival).getDays();
    }
    
    // Enums
    public enum Gender {
        MALE("Male"),
        FEMALE("Female"),
        OTHER("Other");
        
        private final String displayName;
        
        Gender(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum VisaType {
        TOURIST("Tourist Visa"),
        BUSINESS("Business Visa"),
        STUDENT("Student Visa"),
        WORK("Work Visa"),
        TRANSIT("Transit Visa"),
        MEDICAL("Medical Visa");
        
        private final String displayName;
        
        VisaType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum ApplicationStatus {
        PENDING("Pending Review"),
        UNDER_REVIEW("Under Review"),
        ADDITIONAL_INFO_REQUIRED("Additional Information Required"),
        APPROVED("Approved"),
        REJECTED("Rejected"),
        CANCELLED("Cancelled");
        
        private final String displayName;
        
        ApplicationStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    @Override
    public String toString() {
        return "VisaApplication{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", nationality='" + nationality + '\'' +
                ", passportNumber='" + passportNumber + '\'' +
                ", visaType=" + visaType +
                ", status=" + status +
                ", applicationDate=" + applicationDate +
                '}';
    }

	public void setApplicationStatus(String string) {
		// TODO Auto-generated method stub
		
	}
    
}