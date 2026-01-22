package com.booknplay.payment.gateway;

import com.booknplay.payment.domain.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
public class CardPaymentGateway implements PaymentGateway {

    private static final Logger log = LoggerFactory.getLogger(CardPaymentGateway.class);

    @Override
    public String process(Payment payment) throws Exception {
        log.info("Processing card payment for booking {}", payment.getBookingId());
        TimeUnit.MILLISECONDS.sleep(300);
        return "CARD-" + UUID.randomUUID();
    }

    @Override
    public boolean supports(String method) {
        return "CARD".equalsIgnoreCase(method);
    }
}

