package cz.cvut.fel.nss.libraflow.order.config;

import cz.cvut.fel.nss.libraflow.common.events.BookUnavailable;
import cz.cvut.fel.nss.libraflow.common.events.CopiesDecremented;
import cz.cvut.fel.nss.libraflow.common.events.CopiesIncremented;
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

@Configuration
@EnableKafka
@EnableRetry
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ProducerFactory<String, Object> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        props.put(ProducerConfig.ACKS_CONFIG, "all");
        props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, Object> kafkaTemplate(){
        return new KafkaTemplate<>(producerFactory());
    }

    @Bean
    public ConsumerFactory<String, CopiesDecremented> copiesDecrementedConsumerFactory() {
        return jsonConsumerFactory(CopiesDecremented.class, "order-service-copies-decremented");
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, CopiesDecremented>
    copiesDecrementedListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, CopiesDecremented> f =
                new ConcurrentKafkaListenerContainerFactory<>();
        f.setConsumerFactory(copiesDecrementedConsumerFactory());
        return f;
    }

    @Bean
    public ConsumerFactory<String, BookUnavailable> bookUnavailableConsumerFactory() {
        return jsonConsumerFactory(BookUnavailable.class, "order-service-book-unavailable");
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, BookUnavailable>
    bookUnavailableListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, BookUnavailable> f =
                new ConcurrentKafkaListenerContainerFactory<>();
        f.setConsumerFactory(bookUnavailableConsumerFactory());
        return f;
    }

    @Bean
    public ConsumerFactory<String, CopiesIncremented> copiesIncrementedConsumerFactory() {
        return jsonConsumerFactory(CopiesIncremented.class, "order-service-copies-incremented");
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, CopiesIncremented>
    copiesIncrementedListenerFactory() {
        ConcurrentKafkaListenerContainerFactory<String, CopiesIncremented> f =
                new ConcurrentKafkaListenerContainerFactory<>();
        f.setConsumerFactory(copiesIncrementedConsumerFactory());
        return f;
    }

    private <T> ConsumerFactory<String, T> jsonConsumerFactory(Class<T> targetClass, String groupId) {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ErrorHandlingDeserializer.class);
        props.put(ErrorHandlingDeserializer.VALUE_DESERIALIZER_CLASS, JsonDeserializer.class);
        props.put(JsonDeserializer.TRUSTED_PACKAGES, "cz.cvut.fel.nss.libraflow.common.events");
        props.put(JsonDeserializer.VALUE_DEFAULT_TYPE, targetClass.getName());
        props.put(JsonDeserializer.USE_TYPE_INFO_HEADERS, false);
        return new DefaultKafkaConsumerFactory<>(props);
    }

}
