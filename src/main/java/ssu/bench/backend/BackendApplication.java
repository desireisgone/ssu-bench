package ssu.bench.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import ssu.bench.backend.config.properties.SecurityProperties;

@SpringBootApplication
@EnableJpaRepositories(basePackages = {"ssu.bench.backend.repository"})
@EnableConfigurationProperties({SecurityProperties.class})
public class BackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
