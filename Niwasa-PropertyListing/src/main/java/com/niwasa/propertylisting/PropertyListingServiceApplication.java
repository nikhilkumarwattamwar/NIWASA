package com.niwasa.propertylisting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
@EnableFeignClients
public class
PropertyListingServiceApplication {

    private static final Logger log = LoggerFactory.getLogger(PropertyListingServiceApplication.class);

	public static void main(String[] args) {
	    log.info("Starting PropertyListingService...");
	    SpringApplication.run(PropertyListingServiceApplication.class, args);
	}
	
	@Bean
	public ApplicationListener<ApplicationReadyEvent> applicationReadyEventApplicationListener(Environment env) {
	    return event -> {
	        String[] activeProfiles = env.getActiveProfiles();
	        String[] defaultProfiles = env.getDefaultProfiles();
	        
	        log.info("postApplication started successfully!");
	        log.info("Active profiles: {}", String.join(", ", activeProfiles));
	        log.info("Default profiles: {}", String.join(", ", defaultProfiles));
	        log.info("AWS Secrets Manager enabled: {}", env.getProperty("aws.secretsmanager.enabled"));
	        log.info("Database URL: {}", env.getProperty("spring.datasource.url"));
	    };
	}

}
