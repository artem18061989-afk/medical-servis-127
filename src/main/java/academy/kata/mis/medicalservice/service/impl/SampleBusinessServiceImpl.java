package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetSampleByIdResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.sample.SampleDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import academy.kata.mis.medicalservice.model.entity.Sample;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.service.SampleBusinessService;
import academy.kata.mis.medicalservice.service.SampleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SampleBusinessServiceImpl implements SampleBusinessService {
    private final SampleService sampleService;

    @Override
    public GetSampleByIdResp getSampleByIdResponse(Long sampleId, Long doctorId) {
        Sample sample = sampleService.findSampleById(sampleId);

        // Собираем DiseaseDepShortDto
        DiseaseDepShortDto diseaseDepDto = DiseaseDepShortDto.builder()
                .diseaseDepId(sample.getDiseaseDep().getId())
                .diseaseId(sample.getDiseaseDep().getDisease().getDiseaseId())
                .name(sample.getDiseaseDep().getDisease().getName())
                .identifier(sample.getDiseaseDep().getDisease().getIdentifier())
                .build();

        // Собираем MedicalServiceDepShortDto с фильтрацией
        Set<MedicalServiceDepShortDto> medicalServicesDto = sample.getMedicalServicesDep().stream()
                .filter(service -> service.getUsableStatus() == UsableStatus.ENABLE)
                .map(service -> MedicalServiceDepShortDto.builder()
                        .serviceDepId(service.getId())
                        .serviceId(service.getMedicalService().getMedicalServiceId())
                        .name(service.getMedicalService().getName())
                        .identifier(service.getMedicalService().getIdentifier())
                        .build())
                .collect(Collectors.toSet());

        // Собираем итоговый SampleDto
        SampleDto sampleDto = new SampleDto(
                sample.getId(),
                sample.getName(),
                sample.getDescription(),
                diseaseDepDto,
                new ArrayList<>(medicalServicesDto));

        return new GetSampleByIdResp(sampleDto);
    }
}
