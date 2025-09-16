package academy.kata.mis.medicalservice.controller.outer.doctor.doctorTalon_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.contract.doctor.GetEmployeeStatusAndPositionShortDtoResp;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.Gender;
import academy.kata.mis.medicalservice.util.JwtProvider;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static academy.kata.mis.medicalservice.model.enums.EmployeeStatus.WORK;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Slf4j
@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctorTalon_controller/GetDoctorTalonsByParam.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class GetDoctorTalonsByParamIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private PersonFeignClient personFeignClient;

    @MockBean
    private StructureFeignClient structureFeignClient;

    private final String accessToken = "Bearer token";

    private JwtAuthentication setupJwtAuthentication(UUID userId, Set<Role> roles) {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(roles);
        jwtInfoToken.setAuthenticated(true);
        return jwtInfoToken;
    }

    private void setupJwtMocks(JwtAuthentication jwtInfoToken) throws Exception {
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
    }

    @Test
    void getDoctorTalonsByParam_DefaultParams() throws Exception {

        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(EmployeeStatus.WORK)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "101")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5))
                .andExpect(jsonPath("$.days.length()").value(5))
                .andExpect(jsonPath("$.days[0].doctors.length()").value(1))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[0].doctors[0].talons.length()").value(3))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[0].id").value(51))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[1].id").value(52))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[1].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[2].id").value(53))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[2].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[1].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[1].doctors[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[0].id").value(55))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[1].id").value(56))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[1].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[2].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[2].doctors[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[0].id").value(57))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[1].id").value(58))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[1].isAssigned").value("true"));

    }

    @Test
    void getDoctorTalonsByParam_ParamWithTalonsOrderAndDaysOrderDESC() throws Exception {
        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(WORK)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "101")
                                .param("talonsOrder", "DATETIME_DESC")
                                .param("daysOrder", "DATETIME_DESC")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5))
                .andExpect(jsonPath("$.days.length()").value(5))
                .andExpect(jsonPath("$.days[0].doctors.length()").value(1))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[0].doctors[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[0].id").value(61))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[1].id").value(60))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[1].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[1].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[1].doctors[0].talons.length()").value(1))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[0].id").value(59))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[0].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[2].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[2].doctors[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[0].id").value(58))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[1].id").value(57))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[1].isAssigned").value("true"));

    }

    @Test
    void getDoctorTalonsByParam_ParamWithSizeAndTalonsOrderAndDaysOrderDESC() throws Exception {
        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(WORK)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "101")
                                .param("talonsOrder", "DATETIME_DESC")
                                .param("daysOrder", "DATETIME_DESC")
                                .param("size", "5")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5))
                .andExpect(jsonPath("$.days.length()").value(5))
                .andExpect(jsonPath("$.days[0].doctors.length()").value(1))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[0].doctors[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[0].id").value(61))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[1].id").value(60))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[1].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[1].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[1].doctors[0].talons.length()").value(1))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[0].id").value(59))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[0].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[2].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[2].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[2].doctors[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[0].id").value(58))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[1].id").value(57))
                .andExpect(jsonPath("$.days[2].doctors[0].talons[1].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[3].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[3].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[3].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[3].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[3].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[3].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[3].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[3].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[3].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[3].doctors[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[3].doctors[0].talons[0].id").value(56))
                .andExpect(jsonPath("$.days[3].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[3].doctors[0].talons[1].id").value(55))
                .andExpect(jsonPath("$.days[3].doctors[0].talons[1].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[4].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[4].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[4].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[4].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[4].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[4].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[4].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[4].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[4].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[4].doctors[0].talons.length()").value(3))
                .andExpect(jsonPath("$.days[4].doctors[0].talons[0].id").value(53))
                .andExpect(jsonPath("$.days[4].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[4].doctors[0].talons[1].id").value(52))
                .andExpect(jsonPath("$.days[4].doctors[0].talons[1].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[4].doctors[0].talons[2].id").value(51))
                .andExpect(jsonPath("$.days[4].doctors[0].talons[2].isAssigned").value("true"));
    }

    @Test
    void getDoctorTalonsByParam_ParamWithSizeAndPage() throws Exception {

        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(WORK)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "101")
                                .param("page", "2")
                                .param("size", "4")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.days.length()").value(2))
                .andExpect(jsonPath("$.days[0].doctors.length()").value(1))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[0].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[0].doctors[0].talons.length()").value(1))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[0].id").value(59))
                .andExpect(jsonPath("$.days[0].doctors[0].talons[0].isAssigned").value("true"))

                .andExpect(jsonPath("$.days[1].doctors[0].doctor.doctorId").value(101))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.personId").value(2001))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.firstName").value("Семен"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.lastName").value("Соколов"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.patronymic").value("Петрович"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.gender").value("MALE"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.person.birthday").value("1995-02-26"))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.position.id").value(101))
                .andExpect(jsonPath("$.days[1].doctors[0].doctor.position.name").value("position junior_medical_staff name1"))
                .andExpect(jsonPath("$.days[1].doctors[0].talons.length()").value(2))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[0].id").value(60))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[0].isAssigned").value("true"))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[1].id").value(61))
                .andExpect(jsonPath("$.days[1].doctors[0].talons[1].isAssigned").value("true"));
    }

    @Test
    void getDoctorTalonsByParam_validateDoctor() throws Exception {

        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(WORK)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "105")
                                .param("page", "2")
                                .param("size", "4")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isNotFound());
    }
    @Test
    void getDoctorTalonsByParam_AuthExceptionDoctor() throws Exception {

        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa569");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(WORK)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "101")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is(401));
    }
    @Test
    void getDoctorTalonsByParam_EmployeeStatusExceptionDoctor() throws Exception {

        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(EmployeeStatus.FIRED)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "101")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().is(400));
    }
    @Test
    void getDoctorTalonsByParam_MinSizeExceptionDoctor() throws Exception {

        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(EmployeeStatus.FIRED)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "101")
                                .param("size", "2")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().is(400));
    }
    @Test
    void getDoctorTalonsByParam_MinPagExceptionDoctor() throws Exception {

        UUID doctorUuid = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(doctorUuid, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);

        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(2001)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(1995, 2, 26))
                .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(101)
                .name("position junior_medical_staff name1")
                .build();
        GetEmployeeStatusAndPositionShortDtoResp statusAndPosition = GetEmployeeStatusAndPositionShortDtoResp.builder()
                .status(EmployeeStatus.FIRED)
                .positionShortDto(positionShortDto).build();

        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(statusAndPosition);
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(2001L)).thenReturn(personShortDto);

        mockMvc.perform(
                        get("http://localhost:8766/api/medical/doctor/talon/getDoctorTalonsByParam")
                                .param("doctorId", "101")
                                .param("page", "0")
                                .header("Authorization", accessToken)
                                .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().is(400));
    }

}

