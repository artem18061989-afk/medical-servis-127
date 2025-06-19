package academy.kata.mis.medicalservice.dto.entity.department;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorForDirectorDto;
import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;

import java.util.List;

public record DepartmentForDirector(long departmentId,
                                    String name,
                                    DoctorShortDto chief,
                                    DoctorShortDto IoChief,
                                    List<DoctorForDirectorDto> doctors) {
}
