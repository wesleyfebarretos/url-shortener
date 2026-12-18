package io.github.wesleyfebarretos.urlshortener.idgenerator;

import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.Flyway;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;

@SpringBootApplication
@Slf4j
public class IdGeneratorApplication {
    static void main(String[] args) {
        if (args.length > 0 && "migrate".equalsIgnoreCase(args[0])) {
            runMigrations(args);
        } else {
            SpringApplication.run(IdGeneratorApplication.class, args);
        }
    }

    private static void runMigrations(String[] args) {
        try (var context = new SpringApplicationBuilder(MigrationConfiguration.class)
                .web(WebApplicationType.NONE)
                .run(args)) {
            var environment = context.getEnvironment();

            Flyway.configure()
                    .dataSource(
                            environment.getRequiredProperty("spring.datasource.url"),
                            environment.getRequiredProperty("spring.datasource.username"),
                            environment.getProperty("spring.datasource.password", "")
                    )
                    .locations("classpath:db/migration")
                    .load()
                    .migrate();

            log.info("Flyway migrations completed.");
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class MigrationConfiguration {
    }
}
