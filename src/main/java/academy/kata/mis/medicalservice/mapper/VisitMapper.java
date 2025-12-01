package academy.kata.mis.medicalservice.mapper;

import academy.kata.mis.medicalservice.dto.entity.doctor.DoctorShortDto;
import academy.kata.mis.medicalservice.dto.entity.price.PriceByServiceAndOrgShortDto;
import academy.kata.mis.medicalservice.dto.entity.service.MedicalServiceDepFullDto;
import academy.kata.mis.medicalservice.dto.entity.service.ServiceShortDto;
import academy.kata.mis.medicalservice.dto.entity.visit.VisitFullDto;
import academy.kata.mis.medicalservice.model.entity.MedicalServiceDep;
import academy.kata.mis.medicalservice.model.entity.Visit;
import academy.kata.mis.medicalservice.model.exception.BusinessValidationException;
import academy.kata.mis.medicalservice.model.exception.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Slf4j
@Component
public class VisitMapper {

    public List<ServiceShortDto> getServicesFromVisits(List<Visit> visits) {
        List<ServiceShortDto> result = new ArrayList<>();

        for (Visit v : visits) {
            for (MedicalServiceDep e : v.getMedicalServicesDep()) {
                result.add(new ServiceShortDto(
                        v.getDoctor().getEmployeeId(),
                        v.getDoctor().getDepartment().getDepartmentId(),
                        v.getDoctor().getDepartment().getMedicalOrganization().getMedicalOrganizationId(),
                        e.getMedicalService().getMedicalServiceId(),
                        v.getVisitTime().toLocalDate()
                ));
            }
        }
        return result;
    }

    public List<VisitFullDto> getVisitsFullDto(Set<Visit> visits, DoctorShortDto doctorShortDto,
                                               List<PriceByServiceAndOrgShortDto> prices, Long orgId) {

        return visits.stream()
                .map(visit -> createVisitFullDto(visit, doctorShortDto, prices, orgId))
                .toList();
    }
    //Создает VisitFullDto с полной информацией о визите
    private VisitFullDto createVisitFullDto(Visit visit, DoctorShortDto doctorShortDto,
                                            List<PriceByServiceAndOrgShortDto> prices,
                                            Long orgId) {
        List<MedicalServiceDep> deps = visit.getMedicalServicesDep();
        if (deps == null || deps.isEmpty()) {
            log.debug("Medical services list is null or empty for visitId={}", visit.getId());
            throw new NotFoundException("No medical services found for visit ID: " + visit.getId());
        }
        LocalDate visitDate = visit.getVisitTime().toLocalDate();

        List<MedicalServiceDepFullDto> medicalServiceDtos = deps.stream()
                .map(serviceDep -> createMedicalServiceDepFullDto(serviceDep, prices, orgId, visitDate))
                .toList();

        return new VisitFullDto(
                visit.getId(),
                visit.getVisitTime(),
                doctorShortDto,
                medicalServiceDtos
        );
    }
    //Создает MedicalServiceDepFullDto с полной информацией об услуге отделения, включая актуальную цену
    private MedicalServiceDepFullDto createMedicalServiceDepFullDto(MedicalServiceDep serviceDep,
                                                                    List<PriceByServiceAndOrgShortDto> prices,
                                                                    Long orgId, LocalDate visitDate) {
        if (serviceDep == null) {
            log.debug("[createMedicalServiceDepFullDto]MedicalServiceDep is null");
            throw new NotFoundException("MedicalServiceDep cannot be null");
        }
        Long serviceId = serviceDep.getMedicalService().getMedicalServiceId();

        BigDecimal price = prices.stream()
                .filter(p -> Objects.equals(p.medicalServiceId(), serviceId))
                .filter(p -> !visitDate.isBefore(p.dateStart())) // visitDate >= dateStart
                .filter(p -> p.dateEnd() == null || !visitDate.isAfter(p.dateEnd())) // visitDate <= dateEnd
                .findFirst()
                .map(PriceByServiceAndOrgShortDto::money)
                .orElseThrow(() -> {
                    log.debug("[createMedicalServiceDepFullDto]Price not found for medicalServiceId={} and orgId={}", serviceId, orgId);
                    return new BusinessValidationException(("Price not found for medicalService")
                    );
                });

        return new MedicalServiceDepFullDto(
                serviceDep.getId(),
                serviceId,
                serviceDep.getMedicalService().getName(),
                serviceDep.getMedicalService().getIdentifier(),
                price,
                serviceDep.getUsableStatus()
        );
    }
}

