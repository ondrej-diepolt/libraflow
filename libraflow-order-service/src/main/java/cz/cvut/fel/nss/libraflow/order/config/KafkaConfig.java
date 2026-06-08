package cz.cvut.fel.nss.libraflow.order.config;

import cz.cvut.fel.nss.libraflow.common.events.DomainEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.ErrorHandlingDeserializer;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.retry.annotation.EnableRetry;

import java.util.HashMap;
import java.util.Map;

/**
 * Configuration class for Apache Kafka messaging infrastructure.
 * <p>This class sets up the necessary Spring Kafka beans for both producing and
 * consuming message events, specifically tailored for handling {@link DomainEvent} payloads.
 * It enables Kafka listener capabilities and configures resilient producer settings
 * such as idempotence and all-node acknowledgments.</p>
 */
@Configuration
@EnableKafka
@EnableRetry
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    /**
     * Creates and configures the {@link ProducerFactory} for Kafka producers.
     * <p>Sets up connection details, key/value serializers, and ensures high durability
     * by enabling idempotence and requiring acknowledgments from all synchronized replicas.</p>
     *
     * @return a configured {@link ProducerFactory} instance for {@link DomainEvent}
     */
    @Bean
    public ProducerFactory<String, DomainEvent> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        return new DefaultKafkaProducerFactory<>(props);
    }

    /**
     * Creates a {@link KafkaTemplate} wrapper for high-level producer operations.
     *
     * @return a {@link KafkaTemplate} ready for executing send operations
     */
    @Bean
    public KafkaTemplate<String, DomainEvent> kafkaTemplate(){
        return new KafkaTemplate<>(producerFactory());
    }

    /**
     * Creates and configures the {@link ConsumerFactory} for Kafka consumers.
     * <p>Configures deserialization error handling by wrapping the core {@link JsonDeserializer}
     * into an {@link ErrorHandlingDeserializer} to prevent poison-pill scenarios from blocking the partition.
     * It also defines trusted packages permitted for JSON deserialization.</p>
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
     * <p>This factory wires up the consumer factory to background listener containers
     * driven by the {@code @KafkaListener} annotation.</p>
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