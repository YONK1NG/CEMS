package com.cems.config;

import com.cems.common.enums.UserRole;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import static org.junit.jupiter.api.Assertions.*;

class JacksonConfigTest {
    public record Input(String id, Boolean enabled, UserRole role) {}
    @Test void strictTokensAndProperties() throws Exception {
        Jackson2ObjectMapperBuilder builder = new Jackson2ObjectMapperBuilder();
        new JacksonConfig().strictJson().customize(builder);
        ObjectMapper mapper = builder.build();
        assertEquals(new Input("1", true, UserRole.STUDENT),
                mapper.readValue("{\"id\":\"1\",\"enabled\":true,\"role\":\"STUDENT\"}", Input.class));
        for (String bad : new String[]{"{\"id\":1}", "{\"enabled\":\"true\"}", "{\"enabled\":1}",
                "{\"role\":0}", "{\"extra\":1}", "{\"id\":\"1\",\"id\":\"2\"}", "{} {}"}) {
            assertThrows(JsonProcessingException.class, () -> mapper.readValue(bad, Input.class), bad);
        }
    }
}
