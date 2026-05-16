package cz.cvut.fel.nss.libraflow.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;

/**
 * CatalogService - kompletně oddělená Bounded Context pro správu katalogu.
 * <ul>
 *   <li>JPA repositories: book/author CRUD v PostgreSQL</li>
 *   <li>Elasticsearch repositories: fulltext search read model (CQRS pattern)</li>
 *   <li>Hazelcast: cache search results (Cache-Aside pattern)</li>
 *   <li>Kafka: producer (catalog topic) + consumer (orders topic) = Saga participant</li>
 * </ul>
 */
@SpringBootApplication
@EnableKafka
@EnableJpaRepositories(basePackages = "cz.cvut.fel.nss.libraflow.catalog.repository")
//@EnableElasticsearchRepositories(basePackages = "cz.cvut.fel.nss.libraflow.catalog.search")
@ComponentScan(basePackages = {
        "cz.cvut.fel.nss.libraflow.catalog",
        "cz.cvut.fel.nss.libraflow.common"
})
public class CatalogServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CatalogServiceApplication.class, args);
    }
}
