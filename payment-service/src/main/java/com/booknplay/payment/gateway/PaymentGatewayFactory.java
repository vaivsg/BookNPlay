package com.booknplay.payment.gateway;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PaymentGatewayFactory {

    private final List<PaymentGateway> gateways;

    public PaymentGatewayFactory(List<PaymentGateway> gateways) {
        this.gateways = gateways;
    }

    public PaymentGateway resolve(String method) {
        return gateways.stream()
                .filter(gateway -> gateway.supports(method))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unsupported payment method: " + method));
    }
}

