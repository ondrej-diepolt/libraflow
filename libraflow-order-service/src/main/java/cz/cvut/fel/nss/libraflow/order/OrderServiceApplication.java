package cz.cvut.fel.nss.libraflow.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
@EnableJpaRepositories(basePackages = "cz.cvut.fel.nss.libraflow.order.repository")
// @EnableElasticsearchRepositories(basePackages = "cz.cvut.fel.nss.libraflow.order.search")
@ComponentScan(basePackages = {
        "cz.cvut.fel.nss.libraflow.order",
        "cz.cvut.fel.nss.libraflow.common"
})
public class OrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}
