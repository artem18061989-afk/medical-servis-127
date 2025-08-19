package academy.kata.mis.medicalservice.service.impl;

import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import academy.kata.mis.medicalservice.model.entity.Sample;
import academy.kata.mis.medicalservice.repository.SampleRepository;
import academy.kata.mis.medicalservice.service.SampleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SampleServiceImpl implements SampleService {
    private final SampleRepository sampleRepository;

    @Override
    public Sample findSampleById(Long sampleId) {
        return Optional.ofNullable(sampleRepository.findSampleById(sampleId))
                .orElseThrow(() -> new NotFoundException("Шаблон id=" + sampleId + " не найден"));
    }
}