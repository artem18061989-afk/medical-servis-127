package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.dto.feign.GetVisitTomorrowInfoDto;
import academy.kata.mis.medicalservice.model.entity.Talon;
import feign.Param;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface TalonRepository extends JpaRepository<Talon, Long> {
    @Query("""
            SELECT t FROM Talon t
            LEFT JOIN FETCH t.patient p 
            LEFT JOIN FETCH t.doctor d
            WHERE d.employeeId= :doctorId
            AND CAST(t.datetime AS date ) = :date 
            """)
    Set<Talon> findAllByIdAndDate(Long doctorId, LocalDate date);

    @Query("""
                SELECT DISTINCT t FROM Talon t
                JOIN FETCH t.doctor d
                WHERE d.employeeId = :doctorId
                  AND t.patient IS NULL
                  AND t.datetime >= :dateStart
                  AND t.datetime <= :dateEnd
            """)
    Set<Talon> findFreeTalonsByDoctorIdAndDateRange(Long doctorId, LocalDateTime dateStart, LocalDateTime dateEnd);

    @Query("SELECT COUNT(t) > 0 FROM Talon t " +
            "JOIN t.doctor d " +
            "JOIN d.department dep " +
            "WHERE t.patient.personId = :patientId " +
            "AND dep.departmentId = :departmentId " +
            "AND t.datetime > CURRENT_TIMESTAMP")
    boolean existsActiveTalonInDepartment(@Param("patientId") Long patientId,
                                          @Param("departmentId") Long departmentId);

    @Query("SELECT t FROM Talon t " +
            "JOIN FETCH t.doctor d " +
            "JOIN FETCH d.department dep " +
            "WHERE t.id = :id")
    Optional<Talon> findTalonWithDoctorAndDepartmentById(@Param("id") Long id);

    @Query(" SELECT t " +
            "FROM Talon t " +
            "WHERE t.doctor.employeeId = :doctorId " +
            "AND t.datetime BETWEEN :start and :end "+
            "ORDER BY t.datetime ASC")
    List<Talon> findTalonsByDoctorWithDateAndSort(@Param("doctorId") long doctorId,
                                                  @Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end, Sort sort);

    @Query(" SELECT t " +
            "FROM Talon t " +
            "WHERE t.doctor.employeeId = :doctorId " +
            "AND t.datetime BETWEEN :start and :end "+
            "ORDER BY t.datetime DESC")
    List<Talon> findTalonsByDoctorWithDateAndSortDESC(@Param("doctorId") long doctorId,
                                                  @Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end, Sort sort);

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
    List<GetVisitTomorrowInfoDto> getTomorrowVisits(@org.springframework.data.repository.query.Param("start") LocalDateTime start,
                                                    @org.springframework.data.repository.query.Param("end") LocalDateTime end);
}
