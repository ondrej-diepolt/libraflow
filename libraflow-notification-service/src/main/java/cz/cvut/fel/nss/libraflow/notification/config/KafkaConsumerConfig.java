package cz.cvut.fel.nss.libraflow.notification.config;

import cz.cvut.fel.nss.libraflow.common.events.DueDateApproaching;
import cz.cvut.fel.nss.libraflow.common.events.OrderApproved;
import cz.cvut.fel.nss.libraflow.common.events.OrderRejected;
import cz.cvut.fel.nss.libraflow.common.events.UserRegistered;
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

@Configuration
@EnableKafka
public class KafkaConsumerConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderApproved> orderApprovedListenerFactory() {
        return listenerFactory(OrderApproved.class, "notification-service-approved");
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, OrderRejected> orderRejectedListenerFactory() {
        return listenerFactory(OrderRejected.class, "notification-service-rejected");
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, DueDateApproaching> dueDateApproachingListenerFactory() {
        return listenerFactory(DueDateApproaching.class, "notification-service-reminder");
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, UserRegistered> userRegisteredListenerFactory() {
        return listenerFactory(UserRegistered.class, "notification-service-welcome");
    }

    private <T> ConcurrentKafkaListenerContainerFactory<String, T> listenerFactory(
            Class<T> targetClass, String groupId) {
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
        ConsumerFactory<String, T> cf = new DefaultKafkaConsumerFactory<>(props);
        ConcurrentKafkaListenerContainerFactory<String, T> f = new ConcurrentKafkaListenerContainerFactory<>();
        f.setConsumerFactory(cf);
        return f;
    }
}
