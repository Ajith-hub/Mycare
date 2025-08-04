package com.mycare.usermanagement.client;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExternalApiClient {
    
    private final WebClient.Builder webClientBuilder;
    
    public String getIpAddress() {
        try {
            WebClient webClient = webClientBuilder
                    .baseUrl("https://api.ipify.org")
                    .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                    .build();
            
            String ipAddress = webClient.get()
                    .uri("/?format=text")
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
                    
            log.debug("Retrieved IP address: {}", ipAddress);
            return ipAddress != null ? ipAddress.trim() : "127.0.0.1";
        } catch (Exception e) {
            log.warn("Error fetching IP address, using fallback: {}", e.getMessage());
            return "127.0.0.1";
        }
    }
    
    public String getCountryFromIp(String ipAddress) {
        if ("unknown".equals(ipAddress) || "127.0.0.1".equals(ipAddress)) {
            return "Local";
        }
        
        try {
            WebClient webClient = webClientBuilder
                    .baseUrl("http://ip-api.com")
                    .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
                    .build();
            
            JsonNode response = webClient.get()
                    .uri("/json/{ip}", ipAddress)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(3))
                    .block();
                    
            if (response != null && response.has("country")) {
                String country = response.get("country").asText();
                log.debug("Retrieved country {} for IP {}", country, ipAddress);
                return country;
            }
            
            return "Unknown";
        } catch (Exception e) {
            log.warn("Error fetching country for IP {}, using fallback: {}", ipAddress, e.getMessage());
            return "Unknown";
        }
    }
}