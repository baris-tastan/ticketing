package com.ticketcompany.payment_service.payment;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.ticketcompany.payment_service.bank.FakeBank;

@Service
public class RefundProcessor {

    private static final Logger log = LoggerFactory.getLogger(RefundProcessor.class);

    private final PaymentRepository paymentRepository;
    private final FakeBank fakeBank;

    public RefundProcessor(PaymentRepository paymentRepository, FakeBank fakeBank) {
        this.paymentRepository = paymentRepository;
        this.fakeBank = fakeBank;
    }

    public void refund(Long bookingId) {
        Optional<Payment> found = paymentRepository.findByBookingId(bookingId);
        if (found.isEmpty()) {
            log.warn("Refund requested for booking {} but no payment exists; ignoring", bookingId);
            return;
        }
        Payment payment = found.get();

        if (payment.getStatus() == PaymentStatus.REFUNDED) {
            log.info("Duplicate refund request for booking {}; already refunded", bookingId);
            return;
        }
        if (payment.getStatus() != PaymentStatus.APPROVED) {
            log.warn("Refund requested for booking {} but payment is {}; nothing to refund", bookingId, payment.getStatus());
            return;
        }

        fakeBank.refund(bookingId, payment.getAmount(), payment.getPaymentToken());
        payment.refund();
        paymentRepository.save(payment);
        log.info("Refunded payment for booking {}", bookingId);
    }
}