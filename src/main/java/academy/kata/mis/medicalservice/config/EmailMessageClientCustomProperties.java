package academy.kata.mis.medicalservice.config;

import academy.kata.mis.emailmessageclient.config.EmailMessageClientProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EmailMessageClientCustomProperties {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServer;

    @Value("${kafka.producer.topic.send-email-message-topic}")
    private String sendEmailMessageTopic;

    @Bean
    public EmailMessageClientProperties emailMessageClientProperties() {
        EmailMessageClientProperties emailMessageClientProperties = new EmailMessageClientProperties();
        emailMessageClientProperties.setHost(bootstrapServer);
        emailMessageClientProperties.setSendEmailMessageTopic(sendEmailMessageTopic);
        return emailMessageClientProperties;
    }
}