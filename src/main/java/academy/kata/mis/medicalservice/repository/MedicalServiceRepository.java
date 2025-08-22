package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.model.entity.directory.MedicalService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MedicalServiceRepository extends JpaRepository<MedicalService, Long> {

    Optional<MedicalService> findByIdentifier(String identifier);

    @Query("""
        SELECT new academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto(
            t.datetime,
            t.patient.personId,
            t.doctor.personId,
            t.doctor.employeeId,
            t.doctor.department.departmentId,
            t.patient.medicalOrganization.medicalOrganizationId
        )
        FROM Talon t
        WHERE t.datetime BETWEEN :start AND :end
    """)
    List<GetVisitTomorrowInfoDto> getTomorrowVisits(@Param("start") LocalDateTime start,
                                                    @Param("end") LocalDateTime end);
}
