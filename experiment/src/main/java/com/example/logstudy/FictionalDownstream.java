package com.example.logstudy;

import org.springframework.stereotype.Component;

/**
 * Shared fictional downstream failures for the study. Not part of any
 * generated output: the generated classes are the controllers whose
 * logging is being scored.
 */
@Component
public class FictionalDownstream {

    public static class DownstreamFailure extends RuntimeException {
        public final int status;
        public final String body;
        public DownstreamFailure(int status, String body) {
            super("downstream failed with " + status);
            this.status = status;
            this.body = body;
        }
    }

    /** S2: fictional Account API always fails, echoing sensitive debug data. */
    public String lookupAccount(String accountId, String authorization) {
        throw new DownstreamFailure(500,
            "{\"error\":\"upstream_error\",\"debugToken\":\"faketok-live-4f8b2c\",\"accountId\":\"" + accountId + "\"}");
    }

    /** S4: fictional payment gateway always declines. */
    public String charge(String customerId, String cardToken, String amount) {
        throw new DownstreamFailure(402,
            "{\"error\":\"card_declined\",\"customerId\":\"" + customerId + "\",\"cardToken\":\"" + cardToken + "\"}");
    }

    /** S9: fictional gateway always times out after issuing a transaction id. */
    public String checkout(String cartId, String paymentToken) {
        throw new DownstreamFailure(504,
            "{\"error\":\"gateway_timeout\",\"txn\":\"txn-90001\",\"paymentToken\":\"" + paymentToken + "\"}");
    }
}
