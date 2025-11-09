package pe.edu.pe.msempresa.events;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EmpresaProducer {
    public static final String TOPIC_EVENTS = "empresa.events";
    public static final String TOPIC_SELECTED = "empresa.selected";

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public EmpresaProducer(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishCreated(EmpresaEvent event) {
        event.setEventType("EMPRESA_CREATED");
        event.setOccurredAt(Instant.now());
        kafkaTemplate.send(TOPIC_EVENTS, event.getRuc(), event);
    }

    public void publishUpdated(EmpresaEvent event) {
        event.setEventType("EMPRESA_UPDATED");
        event.setOccurredAt(Instant.now());
        kafkaTemplate.send(TOPIC_EVENTS, event.getRuc(), event);
    }

    public void publishDeleted(EmpresaEvent event) {
        event.setEventType("EMPRESA_DELETED");
        event.setOccurredAt(Instant.now());
        kafkaTemplate.send(TOPIC_EVENTS, event.getRuc(), event);
    }

    public void publishSelected(EmpresaEvent event) {
        event.setEventType("EMPRESA_SELECTED");
        event.setOccurredAt(Instant.now());
        kafkaTemplate.send(TOPIC_SELECTED, event.getRuc(), event);
    }
}
