package com.example.ddo.employee.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "\"WTT_Employee\"")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "firstName", length = 255)
    private String firstName;

    @Column(name = "lastName", length = 255)
    private String lastName;

    @Column(name = "EmployeeCode", length = 255)
    private String employeeCode;

    @Column(name = "IsActive", length = 255)
    private String isActive;

    @Column(name = "FK_reportingmngr_WTT_Employee_ID")
    private Long fkReportingmngrWttEmployeeId;

    @Column(name = "FK_WTT_Master_Emp_Designation_ID")
    private Long fkWttMasterEmpDesignationId;

    @Column(name = "FK_WTT_Master_Emp_Department_ID")
    private Long fkWttMasterEmpDepartmentId;

    @Column(name = "JoiningDate")
    private OffsetDateTime joiningDate;

    @Column(name = "ConfirmationDate")
    private LocalDate confirmationDate;

    @Column(name = "EmergencyContactName", length = 255)
    private String emergencyContactName;

    @Column(name = "dob")
    private OffsetDateTime dob;

    @Column(name = "gender", length = 255)
    private String gender;

    @Column(name = "BloodGroup", length = 255)
    private String bloodGroup;

    @Column(name = "MaritalStatus", length = 255)
    private String maritalStatus;

    @Column(name = "Address1", length = 255)
    private String address1;

    @Column(name = "Address2", length = 255)
    private String address2;

    @Column(name = "country", length = 255)
    private String country;

    @Column(name = "zip", length = 255)
    private String zip;

    @Column(name = "AddressType", length = 255)
    private String addressType;

    @Column(name = "EmploymentStatus", length = 255)
    private String employmentStatus;

    @Column(name = "EmploymentType", length = 255)
    private String employmentType;

    @Column(name = "AadhaarNo", length = 255)
    private String aadhaarNo;

    @Column(name = "pan", length = 255)
    private String pan;

    @Column(name = "CurrentLocation", length = 255)
    private String currentLocation;

    @Column(name = "operationMode", length = 255)
    private String operationMode;

    @Column(name = "ResignationDate")
    private OffsetDateTime resignationDate;

    @Column(name = "tempAddress1", length = 255)
    private String tempAddress1;

    @Column(name = "tempAddress2", length = 255)
    private String tempAddress2;

    @Column(name = "tempZIP", length = 255)
    private String tempZip;

    @Column(name = "BaseLocation", length = 255)
    private String baseLocation;

    @Column(name = "FullName", length = 255)
    private String fullName;

    @Column(name = "FK_User_ID")
    private Long fkUserId;

    @Column(name = "FK_WTT_Employee_ID")
    private Long fkWttEmployeeId;

    @Column(name = "isAddressSame")
    private Boolean isAddressSame;

    @Column(name = "fatherMotherName", length = 255)
    private String fatherMotherName;

    @Column(name = "lastWorkingDay")
    private OffsetDateTime lastWorkingDay;

    @Column(name = "separationReason", length = 255)
    private String separationReason;

    @Column(name = "fnfDate")
    private OffsetDateTime fnfDate;

    @Column(name = "fnfRemarks", length = 255)
    private String fnfRemarks;

    @Column(name = "FK_WTT_Cities_ID")
    private Long fkWttCitiesId;

    @Column(name = "FK_WTT_States_ID")
    private Long fkWttStatesId;

    @Column(name = "FK_WTT_Temp_Cities_ID")
    private Long fkWttTempCitiesId;

    @Column(name = "FK_WTT_Temp_State_ID")
    private Long fkWttTempStateId;

    @Column(name = "tempCountry", length = 255)
    private String tempCountry;

    @Column(name = "mobile", length = 255)
    private String mobile;

    @Column(name = "EmailAddress", length = 255)
    private String emailAddress;

    @Column(name = "EmergencyContactNo", length = 255)
    private String emergencyContactNo;

    @Column(name = "PersonalEmail", length = 255)
    private String personalEmail;

    @Column(name = "fk_roles_id", length = 255)
    private String fkRolesId;

    @Column(name = "codePlusFullName", length = 255)
    private String codePlusFullName;

    @Column(name = "RMChangeReason", columnDefinition = "text")
    private String rmChangeReason;

    @Column(name = "f_vr416nk8smf", length = 255)
    private String fVr416nk8smf;

    @Column(name = "is_BU")
    private Boolean isBu;

    @Column(name = "is_HR")
    private Boolean isHr;

    @Column(name = "FK_WTT_GoalSheet_ID")
    private Long fkWttGoalSheetId;

    @Column(name = "itStatus", length = 255)
    private String itStatus;

    @Column(name = "Password", length = 255)
    private String password;

    @Column(name = "hrStatus", length = 255)
    private String hrStatus;

    @Column(name = "WTT_FK_RequestedBy")
    private Long wttFkRequestedBy;

    @Column(name = "FK_WTT_Business_Unit")
    private Long fkWttBusinessUnit;

    @Column(name = "FK_WTT_Business_Unit_Head")
    private Long fkWttBusinessUnitHead;

    @Column(name = "FK_WTT_BU")
    private Long fkWttBu;

    @Column(name = "FK_WTT_BU_Head")
    private Long fkWttBuHead;

    @Column(name = "FK_WTT_BU_Sponsor")
    private Long fkWttBuSponsor;

    @Column(name = "skills", columnDefinition = "text")
    private String skills;

    @Column(name = "sort")
    private Long sort;

    @Column(name = "createdById")
    private Long createdById;

    @Column(name = "updatedById")
    private Long updatedById;

    @CreationTimestamp
    @Column(name = "createdAt", updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updatedAt")
    private OffsetDateTime updatedAt;
}
