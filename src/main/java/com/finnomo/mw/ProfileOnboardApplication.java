package com.finnomo.mw;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;

@SpringBootApplication
@EnableAsync(proxyTargetClass = true)
public class ProfileOnboardApplication {

	@Value("${auth.username}")
	String username;

	@Value("${auth.password}")
	String password;

	public static void main(String[] args) {
		SpringApplication.run(ProfileOnboardApplication.class, args);
	}

	@Bean
	//@LoadBalanced
	public WebClient.Builder getWebClientBuilder() {
		return WebClient.builder().defaultHeaders(header -> header.setBasicAuth(username, password));

	}
}
