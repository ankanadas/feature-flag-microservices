package com.demo.orderservice.service;

import com.demo.orderservice.exception.FeatureFlagException;
import com.launchdarkly.sdk.LDContext;
import com.launchdarkly.sdk.server.LDClient;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FeatureFlagService {
    private static final Logger logger = LoggerFactory.getLogger(FeatureFlagService.class);
    private static final String EXPRESS_CHECKOUT_FLAG = "express-checkout";

    @Value("${launchdarkly.sdk-key}")
    private String sdkKey;

    private LDClient ldClient;

    @PostConstruct
    public void init() {
        try {
            ldClient = new LDClient(sdkKey);
            logger.info("LaunchDarkly client initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize LaunchDarkly client", e);
            throw new FeatureFlagException("Failed to initialize feature flag service", e);
        }
    }

    @PreDestroy
    public void cleanup() {
        if (ldClient != null) {
            try {
                ldClient.close();
                logger.info("LaunchDarkly client closed");
            } catch (Exception e) {
                logger.error("Error closing LaunchDarkly client", e);
            }
        }
    }

    public boolean isExpressCheckoutEnabled(String userId) {
        if (userId == null || userId.isEmpty()) {
            return false;
        }

        try {
            LDContext context = LDContext.builder(userId)
                .build();
            
            return ldClient.boolVariation(EXPRESS_CHECKOUT_FLAG, context, false);
        } catch (Exception e) {
            logger.error("Error evaluating feature flag for user: " + userId, e);
            return false; // Safe default
        }
    }
}
