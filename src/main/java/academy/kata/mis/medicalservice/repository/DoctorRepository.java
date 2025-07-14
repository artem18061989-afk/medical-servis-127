package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Doctor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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

    @EntityGraph(attributePaths = {
            "department",
            "department.medicalOrganization"
    })
    @Query("SELECT d FROM Doctor d WHERE d.employeeId = :doctor_id")
    Doctor getByEmployeeIdWithDepAndOrg(Long doctor_id);
}