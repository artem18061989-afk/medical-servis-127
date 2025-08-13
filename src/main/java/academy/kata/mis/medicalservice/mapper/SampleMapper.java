package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetSampleByIdResp;
import academy.kata.mis.medicalservice.dto.entity.disease.DiseaseDepShortDto;
import academy.kata.mis.medicalservice.dto.entity.sample.SampleDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepShortDto;
import academy.kata.mis.medicalservice.model.entity.Sample;
import academy.kata.mis.medicalservice.model.enums.UsableStatus;
import academy.kata.mis.medicalservice.service.SampleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class SampleMapper {
    private final SampleService sampleService;

    public GetSampleByIdResp getSampleByIdResponse(Long sampleId, Long doctorId) {
        Sample sample = sampleService.findSampleById(sampleId);

        // Используем Optional для проверки diseaseDep и его полей
        DiseaseDepShortDto diseaseDepDto = Optional.ofNullable(sample.getDiseaseDep())
                .map(diseaseDep -> {
                    // Проверяем, что disease не null
                    return Optional.ofNullable(diseaseDep.getDisease())
                            .map(disease -> new DiseaseDepShortDto(
                                    diseaseDep.getId(),
                                    disease.getDiseaseId(),
                                    disease.getName(),
                                    disease.getIdentifier()))
                            .orElseThrow(() -> {
                                log.error("Disease is null for sample id={}", sampleId);
                                return new IllegalStateException("Invalid sample data: disease is missing");
                            });
                })
                .orElseThrow(() -> {
                    log.error("DiseaseDep is null for sample id={}", sampleId);
                    return new IllegalStateException("Invalid sample data: diseaseDep is missing");
                });

        // Используем Optional для безопасной работы с medicalServicesDep
        List<MedicalServiceDepShortDto> medicalServicesDto = Optional.ofNullable(sample.getMedicalServicesDep())
                .map(services -> services.stream()
                        .filter(service -> service.getUsableStatus() == UsableStatus.ENABLE)
                        .map(service -> MedicalServiceDepShortDto.builder()
                                .serviceDepId(service.getId())
                                .serviceId(service.getMedicalService().getMedicalServiceId())
                                .name(service.getMedicalService().getName())
                                .identifier(service.getMedicalService().getIdentifier())
                                .build())
                        .toList())
                .orElse(List.of());

        // Создаем SampleDto
        SampleDto sampleDto = new SampleDto(
                sample.getId(),
                sample.getName(),
                sample.getDescription(),
                diseaseDepDto,
                medicalServicesDto);

        return new GetSampleByIdResp(sampleDto);
    }
}