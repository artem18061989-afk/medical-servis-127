package academy.kata.mis.medicalservice.config;

import academy.kata.mis.auditclient.config.AuditClientProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AuditClientCustomProperties {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServer;

    @Value("${spring.application.name}")
    private String applicationName;

    @Value("${kafka.producer.topic.audit-topic}")
    private String auditTopicName;

    @Bean
    public AuditClientProperties auditClientProperties() {
        AuditClientProperties auditClientProperties = new AuditClientProperties();
        auditClientProperties.setHost(bootstrapServer);
        auditClientProperties.setApplicationName(applicationName);
        auditClientProperties.setEnableAuditClient(true);
        auditClientProperties.setAuditTopicName(auditTopicName);
        return auditClientProperties;
    }
}
