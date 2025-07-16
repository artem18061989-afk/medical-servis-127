package academy.kata.mis.medicalservice.feign;

import academy.kata.mis.medicalservice.dto.entity.person.PersonShortDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Set;

@FeignClient(name = "person-service")
public interface PersonFeignClient {

    @GetMapping("/internal/person/short")
    PersonShortDto getPersonShortDto(@RequestParam(name = "person_id") long personId);

    @GetMapping("/internal/person/shorts/by-ids")
    List<PersonShortDto> getPersonShortDtos(@RequestParam(name = "personIds") Set<Long> personIds);
}
