package com.booknplay.payment.gateway;

import com.booknplay.payment.domain.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class UpiPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(UpiPaymentGateway.class);

    @Override
    public String process(Payment payment) throws Exception {
        log.info("Processing UPI payment for booking {}", payment.getBookingId());
        TimeUnit.MILLISECONDS.sleep(150);
        return "UPI-" + UUID.randomUUID();
    }

    @Override
    public boolean supports(String method) {
        return "UPI".equalsIgnoreCase(method);
    }
}

