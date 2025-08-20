package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Talon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    @Query("""
            SELECT t FROM Talon t
            LEFT JOIN FETCH t.patient p
            WHERE p.personId=:patientId
            """)
    Set<Talon> findTalonsByPatientId(Long patientId);
}

