package com.erp.system.service.finance.impl;
import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.persistence.repository.PaymentRepository;
import com.erp.system.service.finance.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;

    @Override
    public Mono<ApiGetResponse> getAllPayments() {
        return paymentRepository.findByIsDeleteFalseOrderByPaymentDateDesc()
                .collectList()
                .map(list -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(list);
                    return res;
                });
    }

    @Override
    public Mono<ApiGetResponse> getPaymentsByInvoice(UUID invoiceId) {
        return paymentRepository.findByInvoiceIdAndIsDeleteFalse(invoiceId)
                .collectList()
                .map(list -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(list);
                    return res;
                });
    }
}