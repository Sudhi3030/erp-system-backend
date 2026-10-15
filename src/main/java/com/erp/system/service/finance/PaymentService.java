package com.erp.system.service.finance;
import com.erp.system.payload.response.ApiGetResponse;
import reactor.core.publisher.Mono;
import java.util.UUID;

public interface PaymentService {
    Mono<ApiGetResponse> getAllPayments();
    Mono<ApiGetResponse> getPaymentsByInvoice(UUID invoiceId);
}