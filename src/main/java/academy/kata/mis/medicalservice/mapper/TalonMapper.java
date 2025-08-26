package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.contract.doctor.GetDoctorsTalonsResp;
import academy.kata.mis.medicalservice.dto.entity.department.DepartmentDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorDto;
import academy.kata.mis.medicalservice.dto.entity.organization.OrganizationDto;
import academy.kata.mis.medicalservice.dto.entity.patient.PatientShortDto;
import academy.kata.mis.medicalservice.dto.entity.talon.DailyFreeTalonsDto;
import academy.kata.mis.medicalservice.dto.entity.talon.FreeTalonDetailsDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonFullDto;
import academy.kata.mis.medicalservice.dto.entity.talon.TalonShortDto;
import academy.kata.mis.medicalservice.model.entity.Talon;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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

    public GetDoctorsTalonsResp toGetDoctorsTalonsResp(long totalCount, List<DailyFreeTalonsDto> days) {
        return new GetDoctorsTalonsResp(totalCount, days);
    }

    public DailyFreeTalonsDto getDailyFreeTalons(LocalDate date, List<FreeTalonDetailsDto> talons) {
        return new DailyFreeTalonsDto(date, talons);
    }

    public FreeTalonDetailsDto toFreeTalonDetailsDto(Talon talon, long employeeId) {
        return new FreeTalonDetailsDto(
                talon.getId(),
                talon.getDatetime(),
                false,
                employeeId
        );
    }

    public List<DailyFreeTalonsDto> groupTalonsByDay(List<Talon> talons) {
        return talons.stream()
                .collect(Collectors.groupingBy(t -> t.getDatetime().toLocalDate()))
                .entrySet().stream()
                .map(entry -> getDailyFreeTalons(
                        entry.getKey(),
                        entry.getValue().stream()
                                .map(t -> toFreeTalonDetailsDto(t, t.getDoctor().getEmployeeId()))
                                .collect(Collectors.toList())
                ))
                .collect(Collectors.toList());
    }

    public TalonFullDto toFullDto(Talon talon, DepartmentDto department,
                                  OrganizationDto organization,
                                  DoctorDto doctor,
                                  PatientShortDto patient) {
        return new TalonFullDto(talon.getId(), talon.getDatetime(), organization, department, doctor, patient);

    }
}
