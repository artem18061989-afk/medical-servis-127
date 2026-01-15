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
import com.fasterxml.jackson.core.JsonProcessingException;
import org.hamcrest.core.Is;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD,
        value = "/scripts/controller/outer/patient/patient_appeal_controller/GetAppealFullInfo.sql")
@Sql(executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD, value = "/scripts/clear.sql")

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
    void patientNotFound() throws Exception {
        UUID userId = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");
        testSettings(userId);

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/1")
                                .param("patientId", String.valueOf(13L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isNotFound());

    }

    @Test
    void patientNotUser() throws Exception {
        UUID userId = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");
        testSettings(userId);

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/1")
                                .param("patientId", String.valueOf(12L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isUnauthorized());
    }

    @Test
    void appealNotFound() throws Exception {
        UUID userId = UUID.fromString("6829e2d3-0fd9-4005-9215-6a94a44cdcaa");
        testSettings(userId);

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/5")
                                .param("patientId", String.valueOf(12L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isNotFound());
    }



    @Test
    void getAppealWithOneVisit() throws Exception {

        UUID userId = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");

        testSettings(userId);

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/1")
                                .param("patientId", String.valueOf(10L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.appealId", Is.is(1)))
                .andExpect(jsonPath("$.appealStatus", Is.is("OPEN")))
                .andExpect(jsonPath("$.patient.patientId", Is.is(10)))
                .andExpect(jsonPath("$.patient.person.personId", Is.is(10)))
                .andExpect(jsonPath("$.patient.person.firstName", Is.is("PaTiEnT")))
                .andExpect(jsonPath("$.disease.diseaseDepId", Is.is(100)))
                .andExpect(jsonPath("$.disease.diseaseId", Is.is(1)))
                .andExpect(jsonPath("$.disease.name", Is.is("Животик болит")))
                .andExpect(jsonPath("$.disease.identifier", Is.is("GIV-001")))
                .andExpect(jsonPath("$.visits[0].visitId", Is.is(300)))
                .andExpect(jsonPath("$.visits[0].visitTime", Is.is("2025-01-12T10:00:00")))
                .andExpect(jsonPath("$.visits[0].doctor.doctorId", Is.is(4005)))
                .andExpect(jsonPath("$.visits[0].doctor.person.personId", Is.is(5005)))
                .andExpect(jsonPath("$.visits[0].doctor.person.firstName", Is.is("Ветеринар")))
                .andExpect(jsonPath("$.visits[0].doctor.position.id", Is.is(33)))
                .andExpect(jsonPath("$.visits[0].doctor.position.name", Is.is("ОТРАБАТЫВАЕТ ЦЕЛЕВОЕ")))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].serviceDepId", Is.is(201)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].serviceId", Is.is(501)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].name", Is.is("Прописать таблеточку")))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].identifier", Is.is("TAB-001")))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].money", Is.is(100501)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].usableStatus", Is.is("ENABLE")))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[1].serviceDepId", Is.is(200)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[1].serviceId", Is.is(500)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[1].name", Is.is("Написать справочку")))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[1].identifier", Is.is("SPR-001")))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[1].money", Is.is(100500)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[1].usableStatus", Is.is("ENABLE")))
        ;

    }

    //если позиция не найдена в структурном сервисе, то ему присваивается значение не найдено
    @Test
    void getAppealWithOneVisitAllPersonsNotFoundInStructureService() throws Exception {

        UUID userId = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");

        testSettings(userId);
        when(structureFeignClient.getPositionsShortDto(anyList()))
                .thenReturn(new ArrayList<>());

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/1")
                                .param("patientId", String.valueOf(10L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$", Is.is("Сотрудник не найден в базе, за дополнительными сведениями пожалуйста обратитесь к администратору.")));

    }

    //если цена не найдена в эконом сервисе, то ей присваивается значение ноль
    @Test
    void getAppealWithOneVisitAllPricesNotFoundInEconomicService() throws Exception {

        UUID userId = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");

        testSettings(userId);
        when(economicFeignClient.getPricesForVisits(anyList(), anyList(), anyList(), anyList()))
                .thenReturn(new ArrayList<>());

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/1")
                                .param("patientId", String.valueOf(10L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$", Is.is("Невозможно определить цену, пожалуйста обратитесь к администратору.")));

    }

    @Test
    void getAppealWithOneVisitAllPersonsNotFoundInPersonService() throws Exception {

        UUID userId = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");

        testSettings(userId);
        when(personFeignClient.getPersonShortDtos(anySet()))
                .thenReturn(new ArrayList<>());

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/1")
                                .param("patientId", String.valueOf(10L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$", Is.is("Личность не найдена в базе личностей, пожалуйста обратитесь к администратору.")));

    }

    //1 визит в отделении 1 организации 1, визиты 2-3 в отделении 2
    @Test void getAppealWithThreeVisits() throws Exception {

        UUID userId = UUID.fromString("31c2cd49-939a-4227-ae8e-c95b0a4456b6");

        testSettings(userId);

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/2")
                                .param("patientId", String.valueOf(10L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visits.length()", Is.is(3)))
                .andExpect(jsonPath("$.visits[0].medicalServicesDep[0].serviceDepId", Is.is(203)))
                .andExpect(jsonPath("$.visits[1].medicalServicesDep[0].serviceDepId", Is.is(202)))
                .andExpect(jsonPath("$.visits[2].medicalServicesDep[0].serviceDepId", Is.is(200)))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

        //200 первая медорганизация, 202 и 203 - вторая
    }

    @Test
    void getAppealNoVisits() throws Exception {

        UUID userId = UUID.fromString("780e70be-c901-4deb-8baa-9f58ba4a39d2");

        testSettings(userId);

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/3")
                                .param("patientId", String.valueOf(11L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

    }

    @Test
    void getAppealTwoVisitsDuplicateServices() throws Exception {

        UUID userId = UUID.fromString("780e70be-c901-4deb-8baa-9f58ba4a39d2");

        testSettings(userId);

        mockMvc.perform(
                        get("/api/medical/patient/appeal/by/4")
                                .param("patientId", String.valueOf(11L))
                                .contentType(MediaType.APPLICATION_JSON)
                                .header("Authorization", accessToken)
                )
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

    }


    List<PersonWithStructureDto> fakeEmployees() {
        List<PersonWithStructureDto> result = new ArrayList<>();
        PersonWithStructureDto e1, e2, e3, e4, e5;
        e1 = PersonWithStructureDto.builder()
                .personId(5001l)
                .structureId(11l)
                .structureName("МЕД СТАФФ")
                .build();
        e2 = PersonWithStructureDto.builder()
                .personId(5002l)
                .structureId(22l)
                .structureName("ПОНАБРАЛИ ПО ОБЪЯВЛЕНИЮ")
                .build();
        e3 = PersonWithStructureDto.builder()
                .personId(5003l)
                .structureId(33l)
                .structureName("ИНТЕРН НЕДОВРАЧ")
                .build();
        e4 = PersonWithStructureDto.builder()
                .personId(5004l)
                .structureId(33l)
                .structureName("ГЕН ДИРЕКТОР")
                .build();
        e5 = PersonWithStructureDto.builder()
                .personId(5005l)
                .structureId(33l)
                .structureName("ОТРАБАТЫВАЕТ ЦЕЛЕВОЕ")
                .build();

        result.add(e1);
        result.add(e2);
        result.add(e3);
        result.add(e4);
        result.add(e5);
        return result;
    }

    List<VisitPriceDateDto> fakeVisits() {
        List<VisitPriceDateDto> result = new ArrayList<>();
        VisitPriceDateDto v00, v01,v1, v2, v3, v4, v50, v51;

        LocalDate d0 = LocalDate.of(2025, Month.JANUARY, 12);
        LocalDate d1 = LocalDate.of(2025, Month.FEBRUARY, 12);
        LocalDate d2 = LocalDate.of(2025, Month.MARCH, 12);
        LocalDate d3 = LocalDate.of(2025, Month.APRIL, 12);
        LocalDate d4 = LocalDate.of(2025, Month.MAY, 12);
        LocalDate d5 = LocalDate.of(2025, Month.JUNE, 12);


        v00 = VisitPriceDateDto.builder()
                .visitId(300l)
                .medicalOrg(1l)
                .medicalService(500l)
                .visitDate(d0)
                .price(BigDecimal.valueOf(100500))
                .build();
        v01 = VisitPriceDateDto.builder()
                .visitId(300l)
                .medicalOrg(1l)
                .medicalService(501l)
                .visitDate(d0)
                .price(BigDecimal.valueOf(100501))
                .build();

        v1 = VisitPriceDateDto.builder()
                .visitId(301l)
                .medicalOrg(1l)
                .medicalService(500l)
                .visitDate(d1)
                .price(BigDecimal.valueOf(999999))
                .build();
        v2 = VisitPriceDateDto.builder()
                .visitId(302l)
                .medicalOrg(1l)
                .medicalService(500l)
                .visitDate(d2)
                .price(BigDecimal.valueOf(777777))
                .build();
        v3 = VisitPriceDateDto.builder()
                .visitId(303l)
                .medicalOrg(1l)
                .medicalService(501l)
                .visitDate(d3)
                .price(BigDecimal.valueOf(888888))
                .build();

        v4 = VisitPriceDateDto.builder()
                .visitId(304l)
                .medicalOrg(2l)
                .medicalService(501l)
                .visitDate(d4)
                .price(BigDecimal.valueOf(666666))
                .build();
        v50 = VisitPriceDateDto.builder()
                .visitId(305l)
                .medicalOrg(2l)
                .medicalService(500l)
                .visitDate(d5)
                .price(BigDecimal.valueOf(444444))
                .build();
        v51 = VisitPriceDateDto.builder()
                .visitId(305l)
                .medicalOrg(2l)
                .medicalService(501l)
                .visitDate(d5)
                .price(BigDecimal.valueOf(555555))
                .build();


        result.add(v00);
        result.add(v01);

        result.add(v1);
        result.add(v2);
        result.add(v3);

        result.add(v4);
        result.add(v50);
        result.add(v51);


        return result;
    }

    List<PersonShortDto> fakePeople() {
        List<PersonShortDto> result = new ArrayList<>();

        PersonShortDto p1, p2, p3, p4, p5, p6, p7;

        p1 = PersonShortDto.builder()
                .personId(10l)
                .firstName("PaTiEnT")
                .build();
        p2 = PersonShortDto.builder()
                .personId(11l)
                .firstName("Скандальный пациент")
                .build();
        p3 = PersonShortDto.builder()
                .personId(5001l)
                .firstName("Хирург")
                .build();
        p4 = PersonShortDto.builder()
                .personId(5002l)
                .firstName("Патологоанатом")
                .build();
        p5 = PersonShortDto.builder()
                .personId(5003l)
                .firstName("Судмедэксперт")
                .build();
        p6 = PersonShortDto.builder()
                .personId(5004l)
                .firstName("Тайский массажист")
                .build();
        p7 = PersonShortDto.builder()
                .personId(5005l)
                .firstName("Ветеринар")
                .build();

        result.add(p1);
        result.add(p2);
        result.add(p3);
        result.add(p4);
        result.add(p5);
        result.add(p6);
        result.add(p7);

        return result;

    }


    void testSettings(UUID userId) throws JsonProcessingException {
        JwtAuthentication jwtInfoToken = new JwtAuthentication();
        jwtInfoToken.setUserId(userId);
        jwtInfoToken.setRoles(Set.of(new Role("PATIENT")));
        jwtInfoToken.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtInfoToken);


        when(structureFeignClient.getPositionsShortDto(anyList()))
                .thenReturn(fakeEmployees());
        when(economicFeignClient.getPricesForVisits(anyList(), anyList(), anyList(), anyList()))
                .thenReturn(fakeVisits());
        when(personFeignClient.getPersonShortDtos(anySet()))
                .thenReturn(fakePeople());
    }



    //проверка нет пациента
    //нет аппила вообще
    //аппил чужой - незя
    //аппил без визитов(?)

    //аппил три визита
    //аппил один визит три услуги



}
