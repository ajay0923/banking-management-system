package com.bank.config;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class SwaggerEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    private static final String PROPERTY_SOURCE_NAME = "swaggerEnablePropertySource";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String swaggerEnable = environment.getProperty("swagger_enable", "1");
        String enabled = "1".equals(swaggerEnable) ? "true" : "false";

        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("springdoc.api-docs.enabled", enabled);
        properties.put("springdoc.swagger-ui.enabled", enabled);
        environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, properties));
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
