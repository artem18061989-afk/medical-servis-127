package academy.kata.mis.medicalservice;

import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.medicalservice.dto.auth.JwtAuthentication;
import academy.kata.mis.medicalservice.dto.auth.Role;
import academy.kata.mis.medicalservice.util.JwtProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.mockito.Mockito.when;

@Disabled
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ContextIT {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @PersistenceContext
    protected EntityManager entityManager;

    @MockBean
    private KafkaAuditMessageClient kafkaAuditMessageClient;

    @MockBean
    protected JwtProvider jwtProvider;

    @SneakyThrows
    protected JwtAuthentication setJwtAuthentication(String userId, Set<String> roles) {
        JwtAuthentication jwtTokenInfo = new JwtAuthentication();
        jwtTokenInfo.setUserId(UUID.fromString(userId));
        jwtTokenInfo.setRoles(roles.stream().map(Role::new).collect(Collectors.toSet()));
        jwtTokenInfo.setAuthenticated(true);

        when(jwtProvider.getTokenFromRequest("Bearer token")).thenReturn("token");
        when(jwtProvider.validateAccessToken("token")).thenReturn(true);
        when(jwtProvider.getAuthentication("token")).thenReturn(jwtTokenInfo);

        return jwtTokenInfo;
    }

    protected JwtAuthentication setJwtAuthentication(String userId, String role) {
        return setJwtAuthentication(userId, Set.of(role));
    }
}