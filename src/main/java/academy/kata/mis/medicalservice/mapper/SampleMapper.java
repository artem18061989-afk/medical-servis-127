package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetSampleByIdResp;
import academy.kata.mis.medicalservice.dto.entity.sample.SampleDto;
import academy.kata.mis.medicalservice.model.entity.Sample;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SampleMapper {

    private final DiseaseDepMapper diseaseDepMapper;
    private final MedicalServiceDepMapper medicalServiceDepMapper;

    public GetSampleByIdResp getSampleByIdResponse(Sample sample) {
        SampleDto sampleDto = new SampleDto(
                sample.getId(),
                sample.getName(),
                sample.getDescription(),
                diseaseDepMapper.getDiseaseDepShortDto(sample.getDiseaseDep()),
                medicalServiceDepMapper.getMedicalServiceDepShortDtos(sample.getMedicalServicesDep()));
        log.debug("Маппинг шаблона id={} в sampleDto", sample.getId());
        return new GetSampleByIdResp(sampleDto);
    }
}