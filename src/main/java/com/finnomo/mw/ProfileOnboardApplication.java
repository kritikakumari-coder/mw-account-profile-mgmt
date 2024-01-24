package com.finnomo.mw;

import static io.grpc.Metadata.ASCII_STRING_MARSHALLER;

import java.io.IOException;

import org.modelmapper.ModelMapper;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.circuitbreaker.EnableCircuitBreaker;
import org.springframework.cloud.netflix.hystrix.dashboard.EnableHystrixDashboard;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

import com.finnomo.mw.config.CorrelationIdHeaderPassingFilter;
import com.finnomo.mw.constants.ApplicationConstants;
import com.finnomo.mw.grpc.controller.AgentCodeConfigController;
import com.finnomo.mw.grpc.controller.KycLimitMasterConfigController;
import com.finnomo.mw.grpc.controller.LocationUpdateController;
import com.finnomo.mw.grpc.controller.OrgAccessFunctionalityConfigController;
import com.finnomo.mw.grpc.controller.RestConfigServiceController;
import com.finnomo.mw.service.ClaimAccountServiceImpl;
import com.finnomo.mw.service.DelinkCustomerAccountServiceImpl;

import ch.qos.logback.classic.Level;
import io.grpc.Metadata;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.ServerCall;
import io.grpc.ServerCall.Listener;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootApplication
@EnableAsync(proxyTargetClass = true)
@EnableCircuitBreaker
@EnableHystrixDashboard
public class ProfileOnboardApplication {

	@Value("${auth.username}")
	String username;

	@Value("${auth.password}")
	String password;

	@Value("${profile.grpc.port}")
	String port;

	@Autowired
	private ClaimAccountServiceImpl claimAccountServiceImpl;

	@Autowired
	private DelinkCustomerAccountServiceImpl delinkCustomerAccountService;

	@Autowired
	private AgentCodeConfigController agentCodeConfig;
	@Autowired
	private OrgAccessFunctionalityConfigController orgAccessFunctionalityConfigController;

	@Autowired
	private RestConfigServiceController restConfigServiceController;

	@Autowired
	private KycLimitMasterConfigController kycLimitMasterConfigController;
	
	@Autowired
	private LocationUpdateController locationUpdateController;

	public static void main(String[] args) {
		SpringApplication.run(ProfileOnboardApplication.class, args);
	}

	@Bean
	// @LoadBalanced
	public WebClient.Builder getWebClientBuilder() {
		final int size = 16 * 1024 * 1024;
        final ExchangeStrategies strategies = ExchangeStrategies.builder()
            .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(size))
            .build();
		return WebClient.builder().filter(new CorrelationIdHeaderPassingFilter())
				.exchangeStrategies(strategies).defaultHeaders(header -> header.setBasicAuth(username, password));

	}

	@Bean
	public void grpc() {
		log.info("Starting grpc server from main");
		Server server = ServerBuilder.forPort(Integer.parseInt(port)).addService(claimAccountServiceImpl)
				.addService(delinkCustomerAccountService).addService(agentCodeConfig)
				.addService(orgAccessFunctionalityConfigController).addService(restConfigServiceController)
				.addService(kycLimitMasterConfigController).addService(locationUpdateController)
				.intercept(new CorrelationServerInterceptor()).build();

		try {
			server.start();
		} catch (IOException e) {
			try {
				server.awaitTermination();
			} catch (InterruptedException e1) {
				e1.printStackTrace();
				log.info(" {} , Interrupted! : {}", Level.WARN, e);
				// Restore interrupted state...
				Thread.currentThread().interrupt();

			}
			e.printStackTrace();
		}

	}

	@Bean
	public ModelMapper modelMapper() {
		ModelMapper modelMapper = new ModelMapper();
		modelMapper.getConfiguration().setAmbiguityIgnored(true);
		return modelMapper;
	}

	@Bean
	public WebClient webClient2() {
		return WebClient.builder().defaultHeaders(header -> header.setBasicAuth(username, password))
				.filter(new CorrelationIdHeaderPassingFilter()).build();
	}
	
	class CorrelationServerInterceptor implements ServerInterceptor {
		@Override
		public <ReqT, RespT> Listener<ReqT> interceptCall(ServerCall<ReqT, RespT> call, Metadata headers,
				ServerCallHandler<ReqT, RespT> next) {
			log.info("Recieved following metadata: " + headers);

			String correlationId = headers
					.get(Metadata.Key.of(ApplicationConstants.CORRELATION_ID, ASCII_STRING_MARSHALLER));
			log.info("correlation id: " + correlationId);
			MDC.put(ApplicationConstants.CORRELATION_ID, correlationId);

			return next.startCall(call, headers);
		}
	}
	@Bean
    public WebClient webClient() {
        final int size = 16 * 1024 * 1024;
        final ExchangeStrategies strategies = ExchangeStrategies.builder()
            .codecs(codecs -> codecs.defaultCodecs().maxInMemorySize(size))
            .build();
        return WebClient.builder()
            .exchangeStrategies(strategies)
            .build();
    }
	
}
