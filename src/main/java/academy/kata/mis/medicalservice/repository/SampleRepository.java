package academy.kata.mis.medicalservice.repository;

import academy.kata.mis.medicalservice.model.entity.Sample;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

public interface SampleRepository extends JpaRepository<Sample, Long> {
    @EntityGraph(attributePaths = {"diseaseDep.disease", "medicalServicesDep.medicalService"})
    Sample findSampleById(Long id); // @EntityGraph чтобы репозиторий подтягивал сразу все связанные сущности
}