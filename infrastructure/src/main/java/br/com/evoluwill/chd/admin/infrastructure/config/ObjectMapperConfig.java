package br.com.evoluwill.chd.admin.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.com.evoluwill.chd.admin.infrastructure.config.json.Json;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class ObjectMapperConfig {

    @Bean
    public JsonMapper jsonMapper() {
        return (JsonMapper) Json.mapper();
    }
}
