package academy.kata.mis.medicalservice.controller.outer.doctor.doctorTalon_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.position.PositionShortDto;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.model.enums.EmployeeStatus;
import academy.kata.mis.medicalservice.model.enums.Gender;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.jdbc.Sql;

import javax.swing.text.Position;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static academy.kata.mis.medicalservice.model.enums.EmployeeStatus.WORK;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctorTalon_controller/GetDoctorTalonsByParam.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")
public class GetDoctorTalonsByParam extends ContextIT {

    @MockBean
    private JwtProvider provider;

    @MockBean
    private PersonFeignClient personFeignClient;

    @MockBean
    private StructureFeignClient structureFeignClient;

    private final String accessToken = "Bearer token";
    @Autowired
    private JwtProvider jwtProvider;


    private final JwtAuthentication setupJwtAuthentication(UUID userId, Set<Role> roles) {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UUID.fromString(userId.toString()));
        jwtInfoToken.setRoles(roles);
        jwtInfoToken.setAuthenticated(true);
        return jwtInfoToken;
    }
    private void setupJwtMocks(JwtAuthentication jwtInfoToken) throws Exception {
        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken(accessToken)).thenReturn(true);
        when(jwtProvider.getAuthentication(accessToken)).thenReturn(jwtInfoToken);
    }

    @Test
    void getDoctorTalonsByParam() throws Exception {
        UUID userId = UUID.fromString("dfe17b44-33d2-4fc7-8f11-3ff27b8a9988");
        JwtAuthentication jwtInfoToken = setupJwtAuthentication(userId, Set.of(new Role("DOCTOR")));
        setupJwtMocks(jwtInfoToken);
        PersonShortDto personShortDto = PersonShortDto.builder()
                .personId(101)
                .firstName("Семен")
                .lastName("Соколов")
                .patronymic("Петрович")
                .gender(Gender.MALE)
                .birthday(LocalDate.of(2001, 02, 25))
        .build();
        PositionShortDto positionShortDto = PositionShortDto.builder()
                .id(1)
                .name("position junior_medical_staff name1")
                .build();
        when(structureFeignClient.getEmployeeStatusAndPositionShortDtoByEmployeeId(101)).thenReturn(EmployeeStatus.WORK;
        when(structureFeignClient.findPositionShortDtoByEmployeeId(101)).thenReturn(positionShortDto);
        when(personFeignClient.getPersonShortDto(101L)).thenReturn(personShortDto);
        mockMvc.perform(
                get()
        )

    }
}
