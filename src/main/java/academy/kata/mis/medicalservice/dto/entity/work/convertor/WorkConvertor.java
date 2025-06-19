package academy.kata.mis.medicalservice.dto.entity.work.convertor;

import academy.kata.mis.medicalservice.dto.entity.work.StartAndFiredDateDto;
import academy.kata.mis.medicalservice.dto.feign.GetPositionDetailsDto;
import org.springframework.stereotype.Component;

@Component
public class WorkConvertor {

    public StartAndFiredDateDto getPositionDetailsDtoToStartAndFiredDate(GetPositionDetailsDto getPositionDetailsDto) {
        return StartAndFiredDateDto.builder()
                .startToWork(getPositionDetailsDto.startAndFiredDate().startToWork())
                .firedDate(getPositionDetailsDto.startAndFiredDate().firedDate())
                .build();
    }
}
