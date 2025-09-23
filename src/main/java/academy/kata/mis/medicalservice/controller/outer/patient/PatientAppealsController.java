package academy.kata.mis.medicalservice.controller.outer.patient;

import academy.kata.mis.medicalservice.dto.contract.patient.GetAppealFullInfoForPatientResp;
import academy.kata.mis.medicalservice.dto.contract.patient.GetAppealsByPatientResp;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

//@PreAuthorize("hasAuthority('PATIENT')")
@RestController
@RequestMapping("/api/medical/patient/appeal")
public class PatientAppealsController {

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
    public GetAppealFullInfoForPatientResp getAppealFullInfo(Long patientId,
                                                             Long appealId) {
        return null;
    }
}

