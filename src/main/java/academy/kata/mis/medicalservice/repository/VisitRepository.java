package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Visit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VisitRepository extends JpaRepository<Visit, Long> {

    @Query("SELECT DISTINCT ms.medicalServiceId " +
           "FROM Visit v " +
           "JOIN v.medicalServicesDep msd " +
           "JOIN msd.medicalService ms " +
           "WHERE v = :visit")
    List<Long> findMedicalServiceIdsByVisit(@Param("visit") Visit visit);
}