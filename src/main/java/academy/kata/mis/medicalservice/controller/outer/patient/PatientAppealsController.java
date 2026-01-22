package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.contract.patient.GetAppealFullInfoForPatientResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetAppealsByPatientResp;
import academy.kata.mis.medicalservice.model.entity.Appeal;
import academy.kata.mis.medicalservice.model.entity.Patient;
import academy.kata.mis.medicalservice.model.exception.AuthException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.service.AppealBusinessService;
import academy.kata.mis.medicalservice.service.AppealService;
import academy.kata.mis.medicalservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.UUID;


@Slf4j
@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/medical/patient/appeal")
public class PatientAppealsController {

    private final AppealService appealService;
    private final PatientService patientService;
    private final AppealBusinessService appealBusinessService;

    /*
    пациент получает все свои заболевания с пагинацией

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
     необходимо:
      - вернуть все заболевания пациента с пагинацией отсортированные по дате начала лечения (LIFO)
     */
    public GetAppealsByPatientResp getAppealsByPatient(Long patientId,
                                                       int count,
                                                       int page) {
        return null;
    }

    /* todo Марина Шеина
    пациент получает полную информацию по своему заболеванию
    выполнить задачу в 2 этапа:
    1 этап
     - не делать запросы в другие микросервисы. если для респонса чего то нехватает - возвращаешь null
     - покрыть тестами
    2 этап
     - сделать запросы в другие сервисы и дополнить ответ
     - править тесты

    необходимо проверить:
     - пациент существует
     - авторизованный пользователь является этим пациентом
     - обращение существует
     - пациент является собственноком обращения
     необходимо:
      - вернуть заболевание пациента с посещениями отсортированными в убывающем порядке по дате
     */
    @GetMapping("/by/{appealId}")
    public GetAppealFullInfoForPatientResp getAppealFullInfo(@RequestParam Long patientId, @PathVariable Long appealId, Principal principal) {

        log.debug("[getAppealFullInfo request] patientId={} appealId={} with principal={}", patientId, appealId, principal);

        Patient patient = patientService.findOnlyPatientById(patientId);
        if (patient == null) {
            log.error("Not found patient with id: : {}", patientId);
            throw new NotFoundException("Пациент не существует  0__о");
        }

        JwtAuthentication authentication = (JwtAuthentication) SecurityContextHolder.getContext().getAuthentication();
        UUID authUserId = (UUID) authentication.getPrincipal();
        if (!patient.getUserId().equals(authUserId)) {
            log.error("Not allowed information about patient {}", patient.getUserId());
            throw new AuthException("Доступ запрещён >__<\n" + patient.getUserId()
                    + "\n" + authUserId);
        }


        Appeal appeal = appealService.findAppealByPatientAndAppeal(appealId, patientId);
        if (appeal == null) {
            log.warn("Appeal with ID {} not found for current patient", appealId);
            throw new NotFoundException("Обращение не найдено :(");
        }

        GetAppealFullInfoForPatientResp response = appealBusinessService.getAppealFullInfoForPatient(appeal);

        log.debug("[getAppealFullInfo] response={}", response);

        return response;
    }
}

