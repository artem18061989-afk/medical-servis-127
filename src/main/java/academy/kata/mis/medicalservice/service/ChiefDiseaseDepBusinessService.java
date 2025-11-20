package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.dto.contract.chief.CreateDiseaseDepResp;
import academy.kata.mis.medicalservice.dto.contract.chief.DeleteDiseaseDepResp;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import academy.kata.mis.medicalservice.model.entity.directory.Disease;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;

public interface ChiefDiseaseDepBusinessService {

    CreateDiseaseDepResp createOrUpdateDiseaseDep(Doctor doctor, Disease disease, UsableStatus usableStatus);

    DeleteDiseaseDepResp deleteDiseaseDep(Doctor doctor, Long diseaseDepId);
}
