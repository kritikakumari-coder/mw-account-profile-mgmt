package com.finnomo.mw;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.service.ClaimAccountServiceImpl;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.extern.slf4j.Slf4j;

@Slf4j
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
	public WebClient.Builder getWebClientBuilder() {
		return WebClient.builder().defaultHeaders(header -> header.setBasicAuth(username, password));

	}

	@Autowired
	private ClaimAccountServiceImpl claimAccountServiceImpl;

	@Bean
	public void grpc() {
		log.info("Starting grpc server from main");
		Server server = ServerBuilder.forPort(9090).addService(claimAccountServiceImpl).build();

		try {
			server.start();
		} catch (IOException e) {
			try {
				server.awaitTermination();
			} catch (InterruptedException e1) {
				e1.printStackTrace();
			}
			e.printStackTrace();
		}

	}
}
