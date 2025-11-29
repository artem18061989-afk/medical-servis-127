package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Visit;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    @Query("SELECT DISTINCT ms.medicalServiceId " +
           "FROM Visit v " +
           "JOIN v.medicalServicesDep msd " +
           "JOIN msd.medicalService ms " +
           "WHERE v = :visit")
    List<Long> findMedicalServiceIdsByVisit(@Param("visit") Visit visit);

    // 1 Посещения по докторам
    @Query("""
        SELECT v.doctor.employeeId, COUNT(v)
        FROM Visit v
        WHERE v.doctor.employeeId IN :doctorsId
          AND v.visitTime >= :start
          AND v.visitTime < :end
        GROUP BY v.doctor.employeeId
    """)
    List<Object[]> countVisitsByDoctor(@Param("doctorsId") List<Long> doctorsId,
                                       @Param("start") LocalDateTime start,
                                       @Param("end") LocalDateTime end);

    // 2 Посещения по отделениям
    @Query("""
        SELECT v.doctor.department.departmentId, COUNT(v)
        FROM Visit v
        WHERE v.doctor.employeeId IN :doctorsId
          AND v.visitTime >= :start
          AND v.visitTime < :end
        GROUP BY v.doctor.department.departmentId
    """)
    List<Object[]> countVisitsByDepartment(@Param("doctorsId") List<Long> doctorsId,
                                           @Param("start") LocalDateTime start,
                                           @Param("end") LocalDateTime end);

    // 3 Уникальные пациенты по организациям
    @Query("""
        SELECT a.patient.medicalOrganization.medicalOrganizationId, COUNT(DISTINCT a.patient.personId)
        FROM Visit v
        JOIN v.appeal a
        WHERE v.doctor.employeeId IN :doctorsId
          AND v.visitTime >= :start
          AND v.visitTime < :end
        GROUP BY a.patient.medicalOrganization.medicalOrganizationId
    """)
    List<Object[]> countUniquePatientsByOrg(@Param("doctorsId") List<Long> doctorsId,
                                            @Param("start") LocalDateTime start,
                                            @Param("end") LocalDateTime end);

    @Query("""
            SELECT DISTINCT v
            FROM Visit v
            JOIN FETCH v.doctor d
            JOIN FETCH d.department ddep
            JOIN FETCH ddep.medicalOrganization mo
            JOIN FETCH v.medicalServicesDep msd
            JOIN FETCH msd.medicalService ms
            JOIN FETCH msd.department dep
            JOIN FETCH dep.medicalOrganization
            WHERE d.employeeId IN :doctorsId AND v.visitTime BETWEEN :startDate AND :endDate
            """)
    Slice<Visit> findVisitsByDate(
            @Param("doctorsId") List<Long> doctorsId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable
    );
}