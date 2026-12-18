
package com.privatemail.privatemail_backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@Service
public class AddyApiService {

    private final RestClient restClient;

    public AddyApiService(
            @Value("${addy.api.base-url}") String baseUrl,
            @Value("${addy.api.key}") String apiKey) {

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer " + apiKey
                )
                .defaultHeader(
                        HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE
                )
                .build();
    }

    public String getTokenDetails() {
        return restClient.get()
                .uri("/api/v1/api-token-details")
                .retrieve()
                .body(String.class);
    }

    public String getDomainOptions() {
        return restClient.get()
                .uri("/api/v1/domain-options")
                .retrieve()
                .body(String.class);
    }

    public String createAlias(String websiteName) {

        Map<String, Object> request = new HashMap<>();

        request.put("domain", "saicharan.anonaddy.me");
        request.put("description", "For " + websiteName);
        request.put("format", "random_characters");

        return restClient.post()
                .uri("/api/v1/aliases")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(String.class);
    }

    public String getAlias(String aliasId) {
        return restClient.get()
                .uri("/api/v1/aliases/{id}", aliasId)
                .retrieve()
                .body(String.class);
    }

    // Activate an alias
    public void activateAlias(String aliasId) {

        restClient.post()
                .uri("/api/v1/active-aliases")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("id", aliasId))
                .retrieve()
                .toBodilessEntity();
    }

    // Deactivate an alias
    public void deactivateAlias(String aliasId) {

        restClient.delete()
                .uri("/api/v1/active-aliases/{id}", aliasId)
                .retrieve()
                .toBodilessEntity();
    }

    // Delete an alias
    public void deleteAlias(String aliasId) {

        restClient.delete()
                .uri("/api/v1/aliases/{id}", aliasId)
                .retrieve()
                .toBodilessEntity();
    }
}
