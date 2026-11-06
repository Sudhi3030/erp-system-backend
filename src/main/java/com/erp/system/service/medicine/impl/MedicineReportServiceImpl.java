package com.erp.system.service.medicine.impl;

import com.erp.system.payload.response.ApiGetResponse;
import com.erp.system.payload.response.PatientMedicineSummaryResponse;
import com.erp.system.payload.response.TopSellingMedicineResponse;
import com.erp.system.persistence.custom.repository.MedicineCustomRepository;
import com.erp.system.service.medicine.MedicineReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineReportServiceImpl implements MedicineReportService {

    private final MedicineCustomRepository customRepository;

    @Override
    public Mono<ApiGetResponse> getRevenueReport(String period, LocalDate fromDate, LocalDate toDate) {
        LocalDate[] range = resolveDateRange(period, fromDate, toDate);
        return customRepository.getRevenueReport(range[0], range[1], period)
                .map(report -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(report);
                    return res;
                });
    }

    @Override
    public Mono<ApiGetResponse> getProfitReport(String period, LocalDate fromDate, LocalDate toDate) {
        // Profit report is equivalent to Revenue report which contains Sales Revenue, COGS, and Gross Profit
        return getRevenueReport(period, fromDate, toDate);
    }

    @Override
    public Mono<ApiGetResponse> getStockValuation() {
        return customRepository.getStockValuation()
                .map(valuation -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(valuation);
                    return res;
                });
    }

    @Override
    public Mono<ApiGetResponse> getTopSellingMedicines(String period, LocalDate fromDate, LocalDate toDate, int limit) {
        LocalDate[] range = resolveDateRange(period, fromDate, toDate);
        int topLimit = limit > 0 ? limit : 10;

        return customRepository.getTopSellingMedicines(range[0], range[1], topLimit)
                .collectList()
                .map(list -> {
                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(list);
                    res.setTotalElements((long) list.size());
                    res.setNoOfElements(list.size());
                    res.setNoOfPages(1);
                    return res;
                });
    }

    @Override
    public Mono<ApiGetResponse> getPatientWiseReport(String search, int page, int size) {
        int limit = size > 0 ? size : 10;
        long offset = (long) Math.max(page, 0) * limit;

        return customRepository.getPatientMedicineSummaries(search, limit, offset)
                .collectList()
                .zipWith(customRepository.countPatientMedicineSummaries(search))
                .map(tuple -> {
                    List<PatientMedicineSummaryResponse> list = tuple.getT1();
                    Long total = tuple.getT2();

                    ApiGetResponse res = new ApiGetResponse();
                    res.setResult(list);
                    res.setTotalElements(total);
                    res.setNoOfElements(list.size());
                    res.setNoOfPages((int) Math.ceil((double) total / limit));
                    return res;
                });
    }

    private LocalDate[] resolveDateRange(String period, LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null || toDate != null) {
            return new LocalDate[]{fromDate, toDate};
        }

        LocalDate now = LocalDate.now();
        if (period == null || period.trim().isEmpty() || "this_month".equalsIgnoreCase(period)) {
            return new LocalDate[]{now.with(TemporalAdjusters.firstDayOfMonth()), now.with(TemporalAdjusters.lastDayOfMonth())};
        } else if ("today".equalsIgnoreCase(period)) {
            return new LocalDate[]{now, now};
        } else if ("this_week".equalsIgnoreCase(period)) {
            return new LocalDate[]{now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)), now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))};
        } else if ("this_year".equalsIgnoreCase(period)) {
            return new LocalDate[]{now.with(TemporalAdjusters.firstDayOfYear()), now.with(TemporalAdjusters.lastDayOfYear())};
        } else if ("all".equalsIgnoreCase(period)) {
            return new LocalDate[]{null, null};
        }

        return new LocalDate[]{now.with(TemporalAdjusters.firstDayOfMonth()), now.with(TemporalAdjusters.lastDayOfMonth())};
    }
}

