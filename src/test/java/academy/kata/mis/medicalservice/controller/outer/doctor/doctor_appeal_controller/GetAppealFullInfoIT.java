package academy.kata.mis.medicalservice.controller.outer.doctor.doctor_appeal_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.controller.outer.doctor.DoctorAppealController;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.MedicalOrganization;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.service.AppealService;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.mockito.Mockito.*;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD, value = "/scripts/controller/outer/doctor/doctor_appeal_controller/GetAppealFullInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")
public class GetAppealFullInfoIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private StructureFeignClient structureFeignClient;
    @MockBean
    private PersonFeignClient personFeignClient;

    @Autowired
    private DoctorAppealController controller;
    @Autowired
    private AppealService appealService;
    @Autowired
    private DoctorService doctorService;

    private DoctorService originalDoctorServiceBackup;
    private AppealService originalAppealServiceBackup;

    private static final String ACCESS_TOKEN = "Bearer token";
    private static final Long TEST_DOCTOR_ID = 1002L;
    private static final Long TEST_APPEAL_ID = 1L;


    private void setupValidJwt() throws JsonProcessingException {
        Doctor doctor = doctorService.findDoctorById(TEST_DOCTOR_ID);

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(doctor.getUserId());
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);
    }

    @BeforeEach
    void backupOriginalServices() {
        originalDoctorServiceBackup = doctorService;
        originalAppealServiceBackup = appealService;
    }

    @AfterEach
    void restoreOriginalServices() {
        ReflectionTestUtils.setField(controller, "doctorService", originalDoctorServiceBackup);
        ReflectionTestUtils.setField(controller, "appealService", originalAppealServiceBackup);
    }

    @Test
    void getAppealFullInfo_success() throws Exception {
        setupValidJwt();

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", TEST_APPEAL_ID.toString())
                                .param("doctorId", TEST_DOCTOR_ID.toString())
                                .header("Authorization", ACCESS_TOKEN)
                                .contentType(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appealId", Is.is(TEST_APPEAL_ID.intValue())))
                .andExpect(jsonPath("$.appealStatus", Is.is("OPEN")))
                // Пациент
                .andExpect(jsonPath("$.patient.patientId", Is.is(2001)))
                .andExpect(jsonPath("$.patient.person").value(nullValue())) // ← внешние данные = null
                // Заболевание
                .andExpect(jsonPath("$.disease.diseaseDepId", Is.is(100)))
                .andExpect(jsonPath("$.disease.diseaseId", Is.is(1)))
                .andExpect(jsonPath("$.disease.name", Is.is("Грипп")))
                .andExpect(jsonPath("$.disease.identifier", Is.is("FLU-001")))
                // Посещения
                .andExpect(jsonPath("$.visits").isArray())
                .andExpect(jsonPath("$.visits.length()", Is.is(1)))
                .andExpect(jsonPath("$.visits[0].visitId", Is.is(300)))
                .andExpect(jsonPath("$.visits[0].visitTime", Is.is("2024-06-01T10:00:00")))
                // Доктор
                .andExpect(jsonPath("$.visits[0].doctor.doctorId", Is.is(TEST_DOCTOR_ID.intValue())))
                .andExpect(jsonPath("$.visits[0].doctor.person").value(nullValue()))
                .andExpect(jsonPath("$.visits[0].doctor.position").value(nullValue()))
                // Медицинские услуги
                .andExpect(jsonPath("$.visits[0].medicalServicesDep").isArray())
                .andExpect(jsonPath("$.visits[0].medicalServicesDep.length()", Is.is(1)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].serviceDepId", Is.is(200)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].serviceId", Is.is(500)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].name", Is.is("Приём")))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].identifier", Is.is("CONS-001")))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].money").value(nullValue())) // ← null
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].usableStatus", Is.is("ENABLE")));

        verify(jwtProvider, times(1)).getTokenFromRequest(ACCESS_TOKEN);
        verify(jwtProvider, times(1)).validateAccessToken("token");
        verify(jwtProvider, times(1)).getAuthentication("token");
        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }

    // обращение не существует
    @Test
    void getAppealFullInfo_appealNotFound() throws Exception {
        setupValidJwt();

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "999999") // несуществующий
                                .param("doctorId", TEST_DOCTOR_ID.toString())
                                .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isNotFound());
        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }

    @Test
    void getAppealFullInfo_unauthorized() throws Exception {
        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn("invalid_token");
        when(jwtProvider.validateAccessToken("invalid_token")).thenReturn(false);

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "1")
                                .param("doctorId", "1002")
                                .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isUnauthorized());

        verify(jwtProvider, times(1)).getTokenFromRequest(ACCESS_TOKEN);
        verify(jwtProvider, times(1)).validateAccessToken("invalid_token");

    }

    // доктор не существует
    @Test
    void getAppealFullInfo_doctorNotFound() throws Exception {
        setupValidJwt();

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "1")
                                .param("doctorId", "999999")
                                .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isNotFound());
        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);

    }

    // авторизованный пользователь не является переданным доктором
    @Test
    void getAppealFullInfo_doctorMismatch() throws Exception {

        Doctor realDoctor = doctorService.findDoctorById(TEST_DOCTOR_ID);

        Doctor fakeDoctor = Doctor.builder()
                .employeeId(realDoctor.getEmployeeId())
                .userId(UUID.randomUUID())
                .personId(realDoctor.getPersonId())
                .department(realDoctor.getDepartment())
                .build();

        DoctorService spyDoctorService = Mockito.spy(doctorService);

        Mockito.doReturn(fakeDoctor)
                .when(spyDoctorService)
                .findDoctorById(TEST_DOCTOR_ID);

        ReflectionTestUtils.setField(controller, "doctorService", spyDoctorService);

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UUID.randomUUID());
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(ACCESS_TOKEN)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "1")
                                .param("doctorId", TEST_DOCTOR_ID.toString())
                                .header("Authorization", ACCESS_TOKEN))
                .andExpect(status().isForbidden());

        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }

    // доктор и пациент из обращения не из одной организации
    @Test
    void getAppealFullInfo_differentMedicalOrganizations() throws Exception {
        setupValidJwt();

        Appeal realAppeal = appealService.getAppealById(1L);

        MedicalOrganization otherOrg = MedicalOrganization.builder()
                .medicalOrganizationId(999L)
                .build();
        Patient otherPatient = Patient.builder()
                .personId(9999L)
                .medicalOrganization(otherOrg)
                .build();

        Appeal appealFromOtherOrg = Appeal.builder()
                .id(1L)
                .patient(otherPatient)
                .diseaseDep(realAppeal.getDiseaseDep())
                .status(realAppeal.getStatus())
                .visits(realAppeal.getVisits())
                .build();

        AppealService spyAppealService = Mockito.spy(appealService);
        Mockito.doReturn(appealFromOtherOrg)
                .when(spyAppealService)
                .getAppealById(1L);

        ReflectionTestUtils.setField(controller, "appealService", spyAppealService);

        mockMvc.perform(
                        get("/api/medical/doctor/appeal/full-info")
                                .param("appealId", "1")
                                .param("doctorId", TEST_DOCTOR_ID.toString())
                                .header("Authorization", ACCESS_TOKEN)
                )
                .andExpect(status().isForbidden());
        verifyNoInteractions(structureFeignClient);
        verifyNoInteractions(personFeignClient);
    }
}
