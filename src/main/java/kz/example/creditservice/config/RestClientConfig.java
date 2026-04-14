package kz.example.creditservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Value("${ml.service.url}")
    private String mlServiceUrl;

    @Value("${ml.service.timeout-seconds}")
    private int timeoutSeconds;

    /**
     * RestClient (Spring 6 / Boot 3.2) для обращения к ML FastAPI-сервису.
     * Таймаут задаётся через application.yml (ml.service.timeout-seconds).
     */
    @Bean("mlRestClient")
    public RestClient mlRestClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int timeoutMs = (int) Duration.ofSeconds(timeoutSeconds).toMillis();
        factory.setConnectTimeout(timeoutMs);
        factory.setReadTimeout(timeoutMs);

        return RestClient.builder()
                .baseUrl(mlServiceUrl)
                .requestFactory(factory)
                .build();
    }
}
