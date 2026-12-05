package com.universidad.geo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class NominatimClientConfig {

    @Value("${nominatim.url}")
    private String nominatimUrl;

    @Value("${nominatim.user-agent}")
    private String userAgent;

    @Bean
    public RestClient nominatimRestClient() {
        return RestClient.builder()
                .baseUrl(nominatimUrl)
                .defaultHeader("User-Agent", userAgent)
                .defaultHeader("Accept", "application/json")
                .build();
    }
}