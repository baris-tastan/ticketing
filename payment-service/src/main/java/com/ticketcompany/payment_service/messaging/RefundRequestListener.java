package com.ticketcompany.payment_service.messaging;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import com.ticketcompany.payment_service.payment.RefundProcessor;

@Component
public class RefundRequestListener {

    private final RefundProcessor refundProcessor;
    private final JsonMapper jsonMapper;

    public RefundRequestListener(RefundProcessor refundProcessor, JsonMapper jsonMapper) {
        this.refundProcessor = refundProcessor;
        this.jsonMapper = jsonMapper;
    }

    @KafkaListener(topics = "refund-requests")
    public void onRefundRequested(String json) {
        RefundRequestedEvent request = jsonMapper.readValue(json, RefundRequestedEvent.class);
        refundProcessor.refund(request.bookingId());
    }
}