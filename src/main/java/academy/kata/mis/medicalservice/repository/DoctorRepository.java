package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Doctor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    @Query("""
            SELECT d
                FROM Doctor d
                JOIN FETCH d.department dep
                JOIN FETCH dep.medicalOrganization
            WHERE d.userId = :userId
            """)
    List<Doctor> findAllByUserIdWithDepAndMed(UUID userId);

    @Query("""
             SELECT d
             FROM Doctor d
             WHERE d.employeeId = :employeeId
            """)
    Doctor findDoctorById(@Param("employeeId") long employeeId);

    @Query("""
            SELECT d.employeeId
            From Doctor d
            WHERE d.userId = :userId
            """)
    List<Long> findDoctorsIdsByUserId(UUID userId);

    @Query("""
            SELECT d.department.departmentId
            FROM Doctor d
            WHERE d.employeeId = :employeeId
            """)
    Long findDepartmentIdByEmployeeId(@Param("employeeId") long employeeId);

    @EntityGraph(attributePaths = {
            "department.medicalOrganization"
    })
    @Query("SELECT d FROM Doctor d WHERE d.employeeId = :doctorId")
    Doctor getByEmployeeIdWithMedOrg(Long doctorId);

    @EntityGraph(attributePaths = {
            "department",
            "department.medicalOrganization",
            "visits.appeal",
            "visits.medicalServicesDep",
            "visits.medicalServicesDep.medicalService"
    })
    @Query("""
            SELECT DISTINCT d FROM Doctor d
            JOIN d.visits v
            WHERE v.visitTime >= :startTime
            AND v.visitTime <= :endTime
            """)
    List<Doctor> getActiveDoctorsForPeriod(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Query("SELECT d FROM Doctor d " +
            "LEFT JOIN FETCH d.department dep " +
            "LEFT JOIN FETCH dep.medicalOrganization " +
            "WHERE d.employeeId = :doctorId")
    Optional<Doctor> findWithDepartmentAndMedicalOrganization(@Param("doctorId") Long doctorId);

    @EntityGraph(attributePaths = {"department", "department.medicalOrganization", "visits"})
    @Query("SELECT DISTINCT d FROM Doctor d JOIN d.visits v " +
            "WHERE v.visitTime BETWEEN :startTime AND :endTime")
    List<Doctor> getActiveDoctorsForPeriodWithVisits(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    boolean existsByEmployeeId(Long doctorId);


    @Query("""
       SELECT d
       FROM Doctor d
       JOIN FETCH d.department dep
       JOIN FETCH dep.medicalOrganization
       WHERE dep.departmentId = :departmentId
       """)
    List<Doctor> findAllByDepartmentId(@Param("departmentId") Long departmentId);
}