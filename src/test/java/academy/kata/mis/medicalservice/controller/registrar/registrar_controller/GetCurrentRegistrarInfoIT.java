package academy.kata.mis.medicalservice.controller.registrar.registrar_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentShortDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.GetPositionOrganizationDepartmentShortsDtos;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.dto.feign.GetEmployeeStatusDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.entity.Registrar;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.service.RegistrarBusinessService;
import academy.kata.mis.medicalservice.service.RegistrarService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import jakarta.transaction.Transactional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static academy.kata.mis.medicalservice.model.enums.Gender.MALE;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value =
        "/scripts/controller/outer/registrar/registrar_controller/GetCurrentRegistrarInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
@Transactional
class GetCurrentRegistrarInfoIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;
    @MockBean
    private StructureFeignClient structureFeignClient;

    @MockBean
    private PersonFeignClient personFeignClient;

    @Autowired
    private RegistrarService registrarService;

    @Autowired
    RegistrarBusinessService registrarBusinessService;


    private final String accessToken = "Bearer token";

    @ParameterizedTest
    @ValueSource(longs = {1001L, 1002L, 1003L, 1004L})
    void getCurrentRegistrarInfo_success(Long registrarId) throws Exception {
        Registrar registrar = registrarService.findByEmployeeId(registrarId);
        UUID userId = registrar.getUserId();
        Principal principal = () -> userId.toString();

        // Настройка аутентификации
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("REGISTRAR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        // Мок для personFeignClient
        PersonShortDto mockPerson = PersonShortDto.builder()
                .personId(registrar.getPersonId())
                .firstName("Keith")
                .lastName("Flint")
                .patronymic(null)
                .gender(MALE)
                .birthday(LocalDate.parse("1969-09-17"))
                .build();
        when(personFeignClient.getPersonShortDto(registrar.getPersonId())).thenReturn(mockPerson);

        // Мок для структуры
        PositionShortDto mockPosition = PositionShortDto.builder()
                .id(11L)
                .name("position 1")
                .build();

        OrganizationDto mockOrganization = OrganizationDto.builder()
                .id(1L)
                .name("The Prodigy")
                .address("Great Britain")
                .build();

        DepartmentShortDto mockDepartment = DepartmentShortDto.builder()
                .id(111L)
                .name("FireStarter")
                .build();

        GetPositionOrganizationDepartmentShortsDtos mockStructureDto =
                GetPositionOrganizationDepartmentShortsDtos.builder()
                        .employeeId(registrarId)
                        .position(mockPosition)
                        .medicalOrganization(mockOrganization)
                        .department(mockDepartment)
                        .build();

        // Получаем реальный medicalOrganizationId из БД
        long organizationId = registrarService.getMedicalOrganizationId(registrarId);

        // Мок для structureFeignClient
        when(structureFeignClient.getPositionOrganizationDepartmentByEmployeeId(
                eq(registrarId))).thenReturn(mockStructureDto);

        // Мок для статуса сотрудника
        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(registrarId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(registrarId, EmployeeStatus.WORK.name())));

        // Выполнение запроса и проверки
        mockMvc.perform(get("/api/medical/registrar/info/{registrarId}", registrarId, principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrarId").value(registrarId))
                .andExpect(jsonPath("$.person.firstName").value("Keith"))
                .andExpect(jsonPath("$.person.lastName").value("Flint"))
                .andExpect(jsonPath("$.person.gender").value("MALE"))
                .andExpect(jsonPath("$.person.birthday").value("1969-09-17"))
                .andExpect(jsonPath("$.position.id").value(11))
                .andExpect(jsonPath("$.position.name").value("position 1"))
                .andExpect(jsonPath("$.medicalOrganization.id").value(1))
                .andExpect(jsonPath("$.medicalOrganization.name").value("The Prodigy"))
                .andExpect(jsonPath("$.medicalOrganization.address").value("Great Britain"))
                .andExpect(jsonPath("$.department.id").value(111))
                .andExpect(jsonPath("$.department.name").value("FireStarter"));

        // Проверка вызовов
        verify(jwtProvider).getAuthentication("token");
        verify(structureFeignClient).getEmployeeStatusByEmployeeIds(Set.of(registrarId));
        verify(personFeignClient).getPersonShortDto(registrar.getPersonId());
        verify(structureFeignClient).getPositionOrganizationDepartmentByEmployeeId(
                registrarId);
        assertNotNull(registrarService.findByEmployeeId(registrarId));
        assertNotNull(registrarService.getEmployeeStatusByEmployeeIds(registrarId));
        assertNotNull(registrarService.getPositionOrganizationDepartmentByEmployeeId(registrarId));
        assertTrue(registrarService.existsByEmployeeId(registrarId));
        assertNotNull(registrarService.getPersonShortDto(registrarId));
        assertNotNull(registrarBusinessService.getCurrentRegistrarInfoResp(registrarId, principal));
    }

    // Выполнение запроса и проверки на то что пользователь отсутствует в базе данных
    @ParameterizedTest
    @ValueSource(longs = {1007L, 1008L})
    void registrarIsPresentInDatabase_false(Long registrarId) throws Exception {
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        Principal principal = () -> userId.toString();
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("REGISTRAR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(get("/api/medical/registrar/info/{registrarId}", registrarId, principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isNotFound());
        // Проверка вызова

        assertFalse(registrarService.existsByEmployeeId(registrarId));
        verifyNoInteractions(personFeignClient, structureFeignClient);
    }

    // Выполнение запроса и проверки на то что пользователь не Регистратор
    @ParameterizedTest
    @ValueSource(longs = {1005L, 1006L})
    void currentUserIsRegistrar_false(Long registrarId) throws Exception {
        UUID userId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");
        Principal principal = () -> userId.toString();
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        mockMvc.perform(get("/api/medical/registrar/info/{registrarId}", registrarId, principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isUnauthorized());
        assertTrue(registrarService.existsByEmployeeId(registrarId));
        assertNotNull(registrarService.findByEmployeeId(registrarId));
        verifyNoInteractions(personFeignClient, structureFeignClient);
    }

    // Выполнение запроса и проверки на то что авторизованный Регистратор имеет статус Work
    @ParameterizedTest
    @ValueSource(longs = {1005L, 1006L})
    void currentRegistrarHaveStatusWork_false(Long registrarId) throws Exception {

        Registrar registrar = registrarService.findByEmployeeId(registrarId);
        UUID userId = registrar.getUserId(); // Используем реальный ID из БД
        Principal principal = () -> userId.toString();


        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("REGISTRAR")));
        jwtInfoToken.setAuthenticated(true);


        when(structureFeignClient.getEmployeeStatusByEmployeeIds(Set.of(registrarId)))
                .thenReturn(List.of(new GetEmployeeStatusDto(registrarId, EmployeeStatus.FIRED.name())));

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        // 4. Выполняем запрос и проверяем
        mockMvc.perform(get("/api/medical/registrar/info/{registrarId}", registrarId, principal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", accessToken))
                .andExpect(status().isBadRequest());


        verify(structureFeignClient).getEmployeeStatusByEmployeeIds(Set.of(registrarId));
        verifyNoInteractions(personFeignClient);
        assertNotNull(registrarService.findByEmployeeId(registrarId));
        assertNotNull(registrarService.getEmployeeStatusByEmployeeIds(registrarId));
        assertTrue(registrarService.existsByEmployeeId(registrarId));

    }
}