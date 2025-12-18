package academy.kata.mis.medicalservice.controller.outer.patient.patient_appeal_controller;


import academy.kata.mis.medicalservice.ContextIT;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import academy.kata.mis.medicalservice.dto.entity.person.PersonWithStructureDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitPriceDateDto;
import academy.kata.mis.medicalservice.feign.EconomicFeignClient;
import academy.kata.mis.medicalservice.feign.PersonFeignClient;
import academy.kata.mis.medicalservice.feign.StructureFeignClient;
import academy.kata.mis.medicalservice.util.JwtProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class GetAppealFullInfoIT extends ContextIT {

    @MockBean
    private JwtProvider jwtProvider;
    private final String accessToken = "Bearer token";

    @MockBean
    private StructureFeignClient structureFeignClient;
    @MockBean
    private EconomicFeignClient economicFeignClient;
    @MockBean
    private PersonFeignClient personFeignClient;


    @Test
    void getAppealTry() throws Exception {
        Long patientId = 3L;
        UUID userId = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");

        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);





        when(structureFeignClient.getPositionsShortDto(anyList()))
                .thenReturn(fakeEmployees(2l));
        when(economicFeignClient.getPricesForVisits(anyList()))
                .thenReturn(fakeVisits(3l));
        //when(personFeignClient.getPersonShortDtos(anySet()))
        //        .thenReturn(fakePeople(5l));



        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/1")
                                .param("patientId", patientId.toString())
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

    }


    List<PersonWithStructureDto> fakeEmployees(Long num) {
        List<PersonWithStructureDto> result = new ArrayList<>();
        PersonWithStructureDto e1, e2, e3;
        e1 = PersonWithStructureDto.builder()
                .personId(10l)
                .structureId(11l)
                .structureName("hirurg")
                .build();
        e2 = PersonWithStructureDto.builder()
                .personId(11l)
                .structureId(22l)
                .structureName("vrach")
                .build();
        e3 = PersonWithStructureDto.builder()
                .personId(3l)
                .structureId(33l)
                .structureName("patologoanatom")
                .build();

        result.add(e1);
        result.add(e2);
        result.add(e3);
        return result;
    }

    List<VisitPriceDateDto> fakeVisits(Long num) {
        List<VisitPriceDateDto> result = new ArrayList<>();
        VisitPriceDateDto v1, v2, v3, v4, v5;

        LocalDate d1 = LocalDate.of(2025, Month.OCTOBER, 10);
        LocalDate d2 = LocalDate.of(2025, Month.NOVEMBER, 07);
        LocalDate d3 = LocalDate.of(2025, Month.NOVEMBER, 07);
        LocalDate d4 = LocalDate.of(2025, Month.NOVEMBER, 13);


        v1 = VisitPriceDateDto.builder()
                .visitId(3l)
                .medicalOrg(1l)
                .medicalService(9l)
                .visitDate(d1)
                .price(BigDecimal.valueOf(9999999))
                .build();
        v2 = VisitPriceDateDto.builder()
                .visitId(4l)
                .medicalOrg(10l)
                .medicalService(8l)
                .visitDate(d2)
                .price(BigDecimal.valueOf(888888888))
                .build();
        v3 = VisitPriceDateDto.builder()
                .visitId(1l)
                .medicalOrg(31l)
                .medicalService(31l)
                .visitDate(d3)
                .price(BigDecimal.valueOf(777777777))
                .build();
        v4 = VisitPriceDateDto.builder()
                .visitId(2l)
                .medicalOrg(1l)
                .medicalService(6l)
                .visitDate(d4)
                .price(BigDecimal.valueOf(666666666))
                .build();
        v5 = VisitPriceDateDto.builder()
                .visitId(2l)
                .medicalOrg(31l)
                .medicalService(6l)
                .visitDate(d4)
                .price(BigDecimal.valueOf(555555555))
                .build();

        result.add(v1);
        result.add(v2);
        result.add(v3);
        result.add(v4);

        return result;
    }

    List<PersonShortDto> fakePeople(Long num) {
        List<PersonShortDto> result = new ArrayList<>();

        PersonShortDto p1, p2, p3, p4;

        p1 = PersonShortDto.builder()
                .personId(3l)
                .firstName("PaTiEnT")
                .build();
        p2 = PersonShortDto.builder()
                .personId(10l)
                .firstName("Doctor1")
                .build();
        p3 = PersonShortDto.builder()
                .personId(11l)
                .firstName("Doctor2")
                .build();
        p4 = PersonShortDto.builder()
                .personId(12l)
                .firstName("Doctor3")
                .build();

        result.add(p1);
        result.add(p2);
        result.add(p3);
        result.add(p4);

        return result;

    }



    //проверка нет пациента
    //нет аппила вообще
    //аппил чужой - незя
    //аппил без визитов(?)

    //аппил три визита
    //аппил один визит три услуги



}
