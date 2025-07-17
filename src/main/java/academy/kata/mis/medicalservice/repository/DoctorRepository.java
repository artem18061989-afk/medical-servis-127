package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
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

    @Query("""
            SELECT DISTINCT d FROM Doctor d
            LEFT JOIN FETCH d.talons t 
            LEFT JOIN FETCH t.patient p
            WHERE d.employeeId = :doctorId
            AND (t IS NULL OR CAST(t.datetime AS date) = :date)
            ORDER BY t.datetime
            """)
    Doctor getDoctorWithTalonsByIdAndDate(@Param("doctorId") Long doctorId, @Param("date") LocalDate date);
}