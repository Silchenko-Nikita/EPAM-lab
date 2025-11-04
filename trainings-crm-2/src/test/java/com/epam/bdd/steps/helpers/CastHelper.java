package com.epam.bdd.steps.helpers;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.test.web.reactive.server.EntityExchangeResult;

@Component
public class CastHelper {
    @Autowired
    private ObjectMapper objectMapper;

    public <T> T bodyAs(EntityExchangeResult<?> resp, Class<T> type) {
        Object body = resp.getResponseBody();
        if (body == null) return null;
        if (type.isInstance(body)) return type.cast(body);
        if (body instanceof byte[] bytes) {
            try {
                return objectMapper.readValue(bytes, type);
            } catch (Exception e) {
                throw new AssertionError("Failed to deserialize response body", e);
            }
        }
        throw new AssertionError("Unexpected body type: " + body.getClass());
    }
}
