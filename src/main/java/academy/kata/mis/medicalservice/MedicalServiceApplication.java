package academy.kata.mis.medicalservice;

import academy.kata.mis.auditclient.config.KafkaAuditAutoConfiguration;
import academy.kata.mis.emailmessageclient.config.KafkaEmailMessageAutoConfig;
import academy.kata.mis.rbac.annotation.EnableRbacSecurity;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Import;

@EnableFeignClients
@EnableDiscoveryClient
@SpringBootApplication
@EnableRbacSecurity
@Import({KafkaAuditAutoConfiguration.class,
        KafkaEmailMessageAutoConfig.class,
        KafkaEmailMessageAutoConfig.class})
public class MedicalServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicalServiceApplication.class, args);
    }

}
