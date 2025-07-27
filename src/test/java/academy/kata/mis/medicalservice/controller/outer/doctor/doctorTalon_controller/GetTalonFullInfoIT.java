package academy.kata.mis.medicalservice.controller.outer.doctor.doctorTalon_controller;

import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.service.DoctorService;
import academy.kata.mis.medicalservice.service.TalonService;
import academy.kata.mis.medicalservice.util.JwtProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/clear.sql")
@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, value = "/scripts/controller/outer/doctor/doctorTalon_controller/GetTalonFullInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS, value = "/scripts/clear.sql")


public class GetTalonFullInfoIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;

    @MockBean
    private PersonFeignClient personFeignClient;

    @Autowired
    private TalonService talonService;

    @Autowired
    private DoctorService doctorService;

    private final String accessToken = "Bearer token";
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void getTalonFullInfo_unauthorizedDoctor_forbidden() throws Exception {
        // Arrange
        Long talonId = 1L;
        UUID wrongUserId = UUID.randomUUID(); // Несоответствующий пользователь

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(wrongUserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(false);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        // Act & Assert
        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talonId.toString())
                        .header("Authorization", accessToken))
                        .andExpect(status().isForbidden());
    }

    @Test
    void getTalonFullInfo_authorizedDoctor_succeful() throws Exception {
        // Arrange
        Long talonId = 51L;
        UUID UserId = UUID.fromString("0e8e16b9-a474-41f6-9d78-0fe41e6aa564");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(UserId);
        jwtInfoToken.setRoles(Set.of(new Role("DOCTOR")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest(accessToken)).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);

        // Act & Assert
        mockMvc.perform(get("/api/medical/doctor/talon/full-info")
                        .param("talonId", talonId.toString())
                        .header("Authorization", accessToken))
                        .andExpect(status().isOk());
    }



}
