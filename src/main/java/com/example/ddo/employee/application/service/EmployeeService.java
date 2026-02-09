package com.example.ddo.employee.application.service;

import com.example.ddo.employee.domain.entity.Employee;
import com.example.ddo.employee.domain.repository.EmployeeRepository;
import com.example.ddo.employee.presentation.dto.EmployeeResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public List<EmployeeResponseDTO> getEmployees(Long id) {
        List<Employee> list = employeeRepository.findByFilters(id);
        return list.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    private EmployeeResponseDTO toResponseDTO(Employee e) {
        return EmployeeResponseDTO.builder()
                .id(e.getId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .employeeCode(e.getEmployeeCode())
                .isActive(e.getIsActive())
                .fkReportingmngrWttEmployeeId(e.getFkReportingmngrWttEmployeeId())
                .fkWttMasterEmpDesignationId(e.getFkWttMasterEmpDesignationId())
                .fkWttMasterEmpDepartmentId(e.getFkWttMasterEmpDepartmentId())
                .joiningDate(e.getJoiningDate())
                .confirmationDate(e.getConfirmationDate())
                .emergencyContactName(e.getEmergencyContactName())
                .dob(e.getDob())
                .gender(e.getGender())
                .bloodGroup(e.getBloodGroup())
                .maritalStatus(e.getMaritalStatus())
                .address1(e.getAddress1())
                .address2(e.getAddress2())
                .country(e.getCountry())
                .zip(e.getZip())
                .addressType(e.getAddressType())
                .employmentStatus(e.getEmploymentStatus())
                .employmentType(e.getEmploymentType())
                .aadhaarNo(e.getAadhaarNo())
                .pan(e.getPan())
                .currentLocation(e.getCurrentLocation())
                .operationMode(e.getOperationMode())
                .resignationDate(e.getResignationDate())
                .tempAddress1(e.getTempAddress1())
                .tempAddress2(e.getTempAddress2())
                .tempZip(e.getTempZip())
                .baseLocation(e.getBaseLocation())
                .fullName(e.getFullName())
                .fkUserId(e.getFkUserId())
                .fkWttEmployeeId(e.getFkWttEmployeeId())
                .isAddressSame(e.getIsAddressSame())
                .fatherMotherName(e.getFatherMotherName())
                .lastWorkingDay(e.getLastWorkingDay())
                .separationReason(e.getSeparationReason())
                .fnfDate(e.getFnfDate())
                .fnfRemarks(e.getFnfRemarks())
                .fkWttCitiesId(e.getFkWttCitiesId())
                .fkWttStatesId(e.getFkWttStatesId())
                .fkWttTempCitiesId(e.getFkWttTempCitiesId())
                .fkWttTempStateId(e.getFkWttTempStateId())
                .tempCountry(e.getTempCountry())
                .mobile(e.getMobile())
                .emailAddress(e.getEmailAddress())
                .emergencyContactNo(e.getEmergencyContactNo())
                .personalEmail(e.getPersonalEmail())
                .fkRolesId(e.getFkRolesId())
                .codePlusFullName(e.getCodePlusFullName())
                .rmChangeReason(e.getRmChangeReason())
                .fVr416nk8smf(e.getFVr416nk8smf())
                .isBu(e.getIsBu())
                .isHr(e.getIsHr())
                .fkWttGoalSheetId(e.getFkWttGoalSheetId())
                .itStatus(e.getItStatus())
                .hrStatus(e.getHrStatus())
                .wttFkRequestedBy(e.getWttFkRequestedBy())
                .fkWttBusinessUnit(e.getFkWttBusinessUnit())
                .fkWttBusinessUnitHead(e.getFkWttBusinessUnitHead())
                .fkWttBu(e.getFkWttBu())
                .fkWttBuHead(e.getFkWttBuHead())
                .fkWttBuSponsor(e.getFkWttBuSponsor())
                .skills(e.getSkills())
                .sort(e.getSort())
                .createdById(e.getCreatedById())
                .updatedById(e.getUpdatedById())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}
