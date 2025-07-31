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

    @Value("${kafka.producer.topic.send-email-message-topic.dlt}")
    private String sendToDeadLetterTopic;

    @Value("${app.email-message-client-enabled}")
    private boolean enableEmailMessageClient;

    @Bean
    public EmailMessageClientProperties emailMessageClientProperties() {
        EmailMessageClientProperties emailMessageClientProperties = new EmailMessageClientProperties();
        emailMessageClientProperties.setHost(bootstrapServer);
        emailMessageClientProperties.setSendEmailMessageTopic(sendEmailMessageTopic);
        emailMessageClientProperties.setDeadLetterTopic(sendToDeadLetterTopic);
        emailMessageClientProperties.setEnableEmailMessageClient(enableEmailMessageClient);
        return emailMessageClientProperties;
    }
}