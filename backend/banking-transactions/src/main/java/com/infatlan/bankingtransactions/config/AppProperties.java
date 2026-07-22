package com.infatlan.bankingtransactions.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Long defaultAdministratorId) {}