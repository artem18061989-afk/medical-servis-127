package academy.kata.mis.medicalservice.dto.contract.doctor;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import org.springframework.stereotype.Component;

@Component
public class DoctorConverter {
    public DoctorShortDto toShortDto(Doctor doctor) {
        return DoctorShortDto.builder()
                .doctorId(doctor.getEmployeeId())
                .build();
    }
}
