package pe.edu.pe.msempresa.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    @Bean
    public NewTopic empresaEventsTopic() {
        return TopicBuilder.name("empresa.events").partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic empresaSelectedTopic() {
        return TopicBuilder.name("empresa.selected").partitions(1).replicas(1).build();
    }
}
