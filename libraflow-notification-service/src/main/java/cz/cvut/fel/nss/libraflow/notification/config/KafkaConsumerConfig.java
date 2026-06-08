package cz.cvut.fel.nss.libraflow.notification.config;

import cz.cvut.fel.nss.libraflow.common.events.DomainEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration class for Apache Kafka consumer infrastructure within the notification service.
 * <p>This class sets up the components required to consume inbound message events,
 * specifically targeting {@link DomainEvent} payloads. It enables Spring Kafka listener
 * capabilities and configures safe deserialization mechanisms.</p>
 */
@Configuration
@EnableKafka
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    /**
     * Creates and configures the {@link ConsumerFactory} for Kafka consumers.
     * <p>Configures deserialization error handling by wrapping the core {@link JsonDeserializer}
     * into an {@link ErrorHandlingDeserializer} to safeguard the consumer from poison-pill messages
     * that would otherwise block the partition execution. It also explicitly defines the trusted
     * packages permitted for payload deserialization.</p>
     *
     * @return a configured {@link ConsumerFactory} instance for {@link DomainEvent}
     */
    @Bean
    public ConsumerFactory<String, DomainEvent> consumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "cz.cvut.fel.nss.libraflow.common.events");
        return new DefaultKafkaConsumerFactory<>(props);
    }

    /**
     * Creates the container factory responsible for initializing Kafka listener endpoints.
     * <p>This factory wires up the custom consumer factory to background listener containers
     * driven by the {@code @KafkaListener} annotation framework.</p>
     *
     * @return a {@link ConcurrentKafkaListenerContainerFactory} instance
     */
    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, DomainEvent> kafkaListenerContainerFactory() {
        var factory = new ConcurrentKafkaListenerContainerFactory<String, DomainEvent>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }
}