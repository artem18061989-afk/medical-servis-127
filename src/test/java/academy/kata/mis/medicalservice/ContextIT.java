package academy.kata.mis.medicalservice;

import academy.kata.mis.auditclient.kafka.KafkaAuditMessageClient;
import academy.kata.mis.emailmessageclient.config.EmailMessageClientProperties;
import academy.kata.mis.emailmessageclient.service.KafkaEmailMessageClient;
import academy.kata.mis.reportclient.kafka.KafkaGenericClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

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
    private KafkaEmailMessageClient kafkaEmailMessageClient;

    @MockBean
    protected KafkaGenericClient<Object> reportKafkaClient;

}