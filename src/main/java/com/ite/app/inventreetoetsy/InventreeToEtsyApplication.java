package com.ite.app.inventreetoetsy;

import com.ite.app.inventreetoetsy.service.auth.EtsyTokenManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.PropertySource;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;

import tools.jackson.databind.ObjectMapper;

@SpringBootApplication
@PropertySource(value = {"file:${app.config.path}/application.properties"})
public class InventreeToEtsyApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventreeToEtsyApplication.class, args);
	}

	@Bean
	public ObjectMapper objectMapper() {
		return new ObjectMapper();
	}

	@Bean
	public RestTemplate restTemplate(){
		return new RestTemplate();
	}
	@Bean
	RestClient restClientDefault(){
		return RestClient.create();
	}
	@Bean(name = "etsyClient")
	RestClient etsyClient(EtsyTokenManager manager, @Value("${etsy.clientid.secret}") String etsyClientIdSecret) {

		return RestClient.builder()
				.requestInterceptor((request, body, execution) -> {

					request.getHeaders().setBearerAuth(
							manager.getAccessToken()
					);
					request.getHeaders().set("x-api-key",
							etsyClientIdSecret
					);

					return execution.execute(request, body);
				})
				.build();
	}
}
