package com.example.k8sdemo;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HelloController {

    @Value("${GREETING:Hello, Kubernetes!}")
    private String greeting;

    @Value("${SECRET_TOKEN:unset}")
    private String secretToken;

    @GetMapping("/hello")
    public Map<String, Object> hello(@RequestHeader(value = "X-Request-Id", required = false) String reqId) {
        Map<String, Object> body = new HashMap<>();
        body.put("message", greeting);
        body.put("time", Instant.now().toString());
        body.put("requestId", reqId);
        body.put("tokenPresent", !"unset".equals(secretToken));
        return body;
    }
}
