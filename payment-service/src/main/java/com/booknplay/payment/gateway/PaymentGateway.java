package com.booknplay.payment.gateway;

import com.booknplay.payment.domain.Payment;

public interface PaymentGateway {

    String process(Payment payment) throws Exception;

    boolean supports(String method);
}

