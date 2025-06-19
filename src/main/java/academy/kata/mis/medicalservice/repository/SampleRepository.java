package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Sample;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SampleRepository extends JpaRepository<Sample, Long> {

}
