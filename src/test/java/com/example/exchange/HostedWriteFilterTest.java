package com.example.exchange;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class HostedWriteFilterTest {
    @Test
    void protectsHostedWritesButAllowsReads() throws Exception {
        assertEquals(200, request(true, "secret", "GET", null));
        assertEquals(401, request(true, "secret", "POST", null));
        assertEquals(401, request(true, "secret", "POST", "wrong"));
        assertEquals(200, request(true, "secret", "POST", "secret"));
        assertEquals(401, request(true, "", "POST", ""));
        assertEquals(200, request(false, "", "POST", null));
    }

    private int request(boolean enabled, String key, String method, String supplied) throws Exception {
        var request = new MockHttpServletRequest(method, "/api/orders");
        if (supplied != null) request.addHeader("X-Exchange-Key", supplied);
        var response = new MockHttpServletResponse();
        new HostedWriteFilter(enabled, key).doFilter(request, response, new MockFilterChain());
        return response.getStatus();
    }
}
