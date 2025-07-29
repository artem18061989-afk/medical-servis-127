package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.entity.talon.TalonShortDto;
import academy.kata.mis.medicalservice.model.entity.Talon;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class TalonMapper {

    public List<TalonShortDto> getTalonsShort(Set<Talon> talons) {
        return talons.stream().map(talon -> {
                    boolean isAssigned = talon.getPatient() != null;
                    return new TalonShortDto(talon.getId(), talon.getDatetime().toLocalTime(), isAssigned);
                })
                .toList();
    }
}
