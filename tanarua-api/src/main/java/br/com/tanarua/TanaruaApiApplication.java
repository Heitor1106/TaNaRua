package br.com.tanarua;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "br.com.tanarua")
@EnableJpaRepositories(basePackages = "br.com.tanarua.repository")
@EntityScan(basePackages = "br.com.tanarua.domain.entity")
public class TanaruaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(TanaruaApiApplication.class, args);
    }
}
