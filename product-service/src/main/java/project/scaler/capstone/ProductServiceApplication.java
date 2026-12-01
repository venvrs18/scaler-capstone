package project.scaler.capstone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.elasticsearch.repository.config.EnableElasticsearchRepositories;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "project.scaler.capstone")
@EnableJpaRepositories(basePackages = "project.scaler.capstone.repository.jpa")
@EnableElasticsearchRepositories(basePackages = "project.scaler.capstone.repository.es")
public class ProductServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}