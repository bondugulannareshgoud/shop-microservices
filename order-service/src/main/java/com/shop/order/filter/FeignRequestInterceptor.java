package com.shop.order.filter;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.slf4j.MDC;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignRequestInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {

        String correlationId = MDC.get("correlationId");
        String transactionId = MDC.get("transactionId");
        String requestId = MDC.get("requestId");

        if (correlationId != null) {
            template.header("X-Correlation-ID", correlationId);
        }

        if (transactionId != null) {
            template.header("X-Transaction-ID", transactionId);
        }

        if (requestId != null) {
            template.header("X-Request-ID", requestId);
        }
    }
}