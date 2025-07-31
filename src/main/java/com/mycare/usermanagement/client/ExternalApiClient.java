package com.mycare.usermanagement.client;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExternalApiClient {
    
    private final WebClient.Builder webClientBuilder;
    
    public String getIpAddress() {
        try {
            WebClient webClient = webClientBuilder.baseUrl("https://api.ipify.org").build();
            
            String ipAddress = webClient.get()
                    .uri("/?format=text")
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
                    
            log.debug("Retrieved IP address: {}", ipAddress);
            return ipAddress;
        } catch (Exception e) {
            log.error("Error fetching IP address: ", e);
            return "unknown";
        }
    }
    
    public String getCountryFromIp(String ipAddress) {
        if ("unknown".equals(ipAddress)) {
            return "unknown";
        }
        
        try {
            WebClient webClient = webClientBuilder.baseUrl("http://ip-api.com").build();
            
            JsonNode response = webClient.get()
                    .uri("/json/{ip}", ipAddress)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();
                    
            if (response != null && response.has("country")) {
                String country = response.get("country").asText();
                log.debug("Retrieved country {} for IP {}", country, ipAddress);
                return country;
            }
            
            return "unknown";
        } catch (Exception e) {
            log.error("Error fetching country for IP {}: ", ipAddress, e);
            return "unknown";
        }
    }
}