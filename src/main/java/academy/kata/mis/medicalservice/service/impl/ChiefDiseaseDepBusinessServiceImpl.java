package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.chief.CreateDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepDto;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.entity.DiseaseDep;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.service.ChiefDiseaseDepBusinessService;
import academy.kata.mis.medicalservice.service.DiseaseDepService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChiefDiseaseDepBusinessServiceImpl implements ChiefDiseaseDepBusinessService {

    private final DiseaseDepService diseaseDepService;

    @Override
    public CreateDiseaseDepResp createOrUpdateDiseaseDep(Doctor doctor,
                                                         Disease disease,
                                                         UsableStatus usableStatus) {
        CreateDiseaseDepResp response = diseaseDepService.findByDepartmentAndDisease(
                doctor.getDepartment().getDepartmentId(), disease.getDiseaseId()
        ).map(existing -> {
            existing.setUsableStatus(usableStatus);
            DiseaseDep updated = diseaseDepService.save(existing);
            return new CreateDiseaseDepResp(toDto(updated));
        }).orElseGet(() -> {
            DiseaseDep dep = diseaseDepService.createDiseaseDep(
                    doctor.getDepartment(), disease, usableStatus
            );
            return new CreateDiseaseDepResp(toDto(dep));
        });

        log.debug("Создано/обновлено заболевание для doctorId={}, diseaseId={}, status={}",
                doctor.getEmployeeId(), disease.getDiseaseId(), usableStatus);

        return response;
    }

    @Override
    public DeleteDiseaseDepResp deleteDiseaseDep(Doctor doctor, Long diseaseDepId) {
        Long departmentId = doctor.getDepartment().getDepartmentId();

        DiseaseDep diseaseDep = diseaseDepService.findByIdAndDepartmentId(diseaseDepId, departmentId);

        diseaseDepService.deleteDiseaseDep(diseaseDep);

        DeleteDiseaseDepResp response = new DeleteDiseaseDepResp(toDto(diseaseDep));

        log.debug("Удалено заболевание diseaseDepId={} из отделения {}", diseaseDepId, departmentId);

        return response;
    }

    private DiseaseDepDto toDto(DiseaseDep dep) {
        return DiseaseDepDto.builder()
                .diseaseDepId(dep.getId())
                .diseaseId(dep.getDisease().getDiseaseId())
                .name(dep.getDisease().getName())
                .identifier(dep.getDisease().getIdentifier())
                .usableStatus(dep.getUsableStatus())
                .build();
    }
}
