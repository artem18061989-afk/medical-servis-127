package academy.kata.mis.medicalservice.service;

import academy.kata.mis.medicalservice.model.entity.Sample;

public interface SampleService {
    Sample findSampleById(Long sampleId);
}