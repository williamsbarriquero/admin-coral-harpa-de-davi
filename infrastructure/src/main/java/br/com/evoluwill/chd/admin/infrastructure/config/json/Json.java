package br.com.evoluwill.chd.admin.infrastructure.config.json;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.util.StdDateFormat;

public enum Json {
    INSTANCE;

    public static ObjectMapper mapper() {
        return INSTANCE.mapper.rebuild().build();
    }

    public static String writeValueAsString(final Object obj) {
        return INSTANCE.mapper.writeValueAsString(obj);
    }

    public static <T> T readValue(final String json, final Class<T> clazz) {
        return INSTANCE.mapper.readValue(json, clazz);
    }

    private final JsonMapper mapper = JsonMapper.builder().defaultDateFormat(new StdDateFormat())
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES,
                    DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES,
                    DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS, DateTimeFeature.WRITE_DATE_KEYS_AS_TIMESTAMPS)
            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
}
