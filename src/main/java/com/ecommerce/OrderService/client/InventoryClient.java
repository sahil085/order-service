package com.ecommerce.OrderService.client;

import com.ecommerce.OrderService.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class InventoryClient {

    private final RestTemplate restTemplate;

    @Value("${services.inventory.base-url}")
    private String inventoryBaseUrl;

    public void validateAvailability(Long productId, Integer quantity) {
        String url = inventoryBaseUrl + "/products/" + productId + "/availability?quantity=" + quantity;

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-User", UserContext.getUser());
        headers.set("X-Role", UserContext.getRole());

        try {
            restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);
        } catch (HttpStatusCodeException ex) {
            throw new RuntimeException(ex.getResponseBodyAsString());
        }
    }
}
