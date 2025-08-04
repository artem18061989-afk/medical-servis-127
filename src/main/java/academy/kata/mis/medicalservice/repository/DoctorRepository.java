package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorWithVisitsFullInfo;
import academy.kata.mis.medicalservice.model.entity.Doctor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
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
    @Query("""
            SELECT d FROM Doctor d
            JOIN FETCH d.department dep
            JOIN FETCH dep.medicalOrganization 
            JOIN FETCH d.visits v
            JOIN FETCH v.medicalServicesDep msd
            JOIN FETCH msd.medicalService
            WHERE v.visitTime >= :startInc
            """)
    List<Doctor> getActiveDoctorsForPeriod(@Param("startInc") LocalDateTime startInc,
                                                             @Param("endInc") LocalDateTime endInc);
}