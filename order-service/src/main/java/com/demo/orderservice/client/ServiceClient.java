package com.demo.orderservice.client;

import com.demo.orderservice.exception.ProductNotFoundException;
import com.demo.orderservice.exception.ServiceUnavailableException;
import com.demo.orderservice.exception.UserNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Component
public class ServiceClient {
    private static final Logger logger = LoggerFactory.getLogger(ServiceClient.class);

    private final RestTemplate restTemplate;

    @Value("${services.user-service.url}")
    private String userServiceUrl;

    @Value("${services.product-service.url}")
    private String productServiceUrl;

    public ServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Map<String, Object> getUserById(String userId) {
        String url = userServiceUrl + "/users/" + userId;
        
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new UserNotFoundException(userId);
            }
            logger.error("Error calling user service", e);
            throw new ServiceUnavailableException("User Service", e);
        } catch (RestClientException e) {
            logger.error("User service unavailable", e);
            throw new ServiceUnavailableException("User Service", e);
        }
    }

    public Map<String, Object> getProductById(String productId) {
        String url = productServiceUrl + "/products/" + productId;
        
        try {
            return restTemplate.getForObject(url, Map.class);
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ProductNotFoundException(productId);
            }
            logger.error("Error calling product service", e);
            throw new ServiceUnavailableException("Product Service", e);
        } catch (RestClientException e) {
            logger.error("Product service unavailable", e);
            throw new ServiceUnavailableException("Product Service", e);
        }
    }
}
