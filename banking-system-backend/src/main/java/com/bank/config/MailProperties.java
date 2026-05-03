package com.bank.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "mail")
public class MailProperties {

    private String enable = "0";

    public boolean isEnable() {
        return "1".equals(enable) || "true".equalsIgnoreCase(enable);
    }

    public void setEnable(String enable) {
        this.enable = enable;
    }
}
