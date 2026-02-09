package com.example.ddo.employee.presentation.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponseDTO {

    private Long id;
    private String firstName;
    private String lastName;
    private String employeeCode;
    private String isActive;
    private Long fkReportingmngrWttEmployeeId;
    private Long fkWttMasterEmpDesignationId;
    private Long fkWttMasterEmpDepartmentId;
    private OffsetDateTime joiningDate;
    private LocalDate confirmationDate;
    private String emergencyContactName;
    private OffsetDateTime dob;
    private String gender;
    private String bloodGroup;
    private String maritalStatus;
    private String address1;
    private String address2;
    private String country;
    private String zip;
    private String addressType;
    private String employmentStatus;
    private String employmentType;
    private String aadhaarNo;
    private String pan;
    private String currentLocation;
    private String operationMode;
    private OffsetDateTime resignationDate;
    private String tempAddress1;
    private String tempAddress2;
    private String tempZip;
    private String baseLocation;
    private String fullName;
    private Long fkUserId;
    private Long fkWttEmployeeId;
    private Boolean isAddressSame;
    private String fatherMotherName;
    private OffsetDateTime lastWorkingDay;
    private String separationReason;
    private OffsetDateTime fnfDate;
    private String fnfRemarks;
    private Long fkWttCitiesId;
    private Long fkWttStatesId;
    private Long fkWttTempCitiesId;
    private Long fkWttTempStateId;
    private String tempCountry;
    private String mobile;
    private String emailAddress;
    private String emergencyContactNo;
    private String personalEmail;
    private String fkRolesId;
    private String codePlusFullName;
    private String rmChangeReason;
    private String fVr416nk8smf;
    private Boolean isBu;
    private Boolean isHr;
    private Long fkWttGoalSheetId;
    private String itStatus;
    private String hrStatus;
    private Long wttFkRequestedBy;
    private Long fkWttBusinessUnit;
    private Long fkWttBusinessUnitHead;
    private Long fkWttBu;
    private Long fkWttBuHead;
    private Long fkWttBuSponsor;
    private String skills;
    private Long sort;
    private Long createdById;
    private Long updatedById;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}
