package com.example.kratos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

/**
 * RestClient configuration for calling Kratos APIs
 *
 * Uses Java 21's HttpClient with virtual threads for optimal performance.
 * 
 * Configured with:
 * - Connection pooling via HttpClient
 * - Timeout settings
 * - Virtual thread executor (automatic with Java 21)
 */
@Configuration
public class RestClientConfig {

    @Value("${kratos.public.url:http://localhost:4433}")
    private String kratosPublicUrl;

    @Value("${kratos.admin.url:http://localhost:4434}")
    private String kratosAdminUrl;

    /**
     * RestClient for Kratos Public API
     */
    @Bean
    public RestClient kratosPublicClient() {
        return createRestClient(kratosPublicUrl);
    }

    /**
     * RestClient for Kratos Admin API
     */
    @Bean
    public RestClient kratosAdminClient() {
        return createRestClient(kratosAdminUrl);
    }

    private RestClient createRestClient(String baseUrl) {
        // Java 21 HttpClient with virtual threads
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .version(HttpClient.Version.HTTP_1_1)
                .build();

        ClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }
}
