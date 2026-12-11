package com.erp.system.persistence.custom.repository;

import com.erp.system.common.util.ValidateUtil;
import com.erp.system.payload.response.WebsiteAppointmentEnquiryResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebsiteAppointmentEnquiryCustomRepository {

    private final DatabaseClient databaseClient;

    public Mono<Page<WebsiteAppointmentEnquiryResponse>> getEnquiryList(String search, String status, int page, int size) {
        StringBuilder whereClause = new StringBuilder(" WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        if (!ValidateUtil.isNullEmpty(status)) {
            whereClause.append(" AND LOWER(status) = :status");
            params.put("status", status.trim().toLowerCase());
        }

        if (!ValidateUtil.isNullEmpty(search)) {
            String trimmedSearch = search.trim();
            whereClause.append(" AND (LOWER(name) LIKE :searchPattern OR phone_number LIKE :rawSearchPattern)");
            params.put("searchPattern", "%" + trimmedSearch.toLowerCase() + "%");
            params.put("rawSearchPattern", "%" + trimmedSearch + "%");
        }

        boolean isPagination = size > 0;
        Pageable pageable = isPagination ? PageRequest.of(Math.max(0, page), size) : Pageable.unpaged();

        StringBuilder queryBuilder = new StringBuilder("SELECT id, name, phone_number, appointment_date, preferred_time, service, message, source, status, whatsapp_status, created_at, updated_at FROM website_appointment_enquiries")
                .append(whereClause)
                .append(" ORDER BY created_at DESC");

        if (isPagination) {
            queryBuilder.append(" LIMIT ").append(pageable.getPageSize())
                    .append(" OFFSET ").append(pageable.getOffset());
        }

        String countSql = "SELECT COUNT(*) FROM website_appointment_enquiries" + whereClause;

        DatabaseClient.GenericExecuteSpec dataSpec = databaseClient.sql(queryBuilder.toString());
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            dataSpec = dataSpec.bind(entry.getKey(), entry.getValue());
        }

        DatabaseClient.GenericExecuteSpec countSpec = databaseClient.sql(countSql);
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            countSpec = countSpec.bind(entry.getKey(), entry.getValue());
        }
        final DatabaseClient.GenericExecuteSpec finalCountSpec = countSpec;

        Mono<java.util.List<WebsiteAppointmentEnquiryResponse>> itemsMono = dataSpec.map((row, metadata) -> WebsiteAppointmentEnquiryResponse.builder()
                        .id(row.get("id", UUID.class))
                        .name(row.get("name", String.class))
                        .phoneNumber(row.get("phone_number", String.class))
                        .appointmentDate(row.get("appointment_date", LocalDate.class))
                        .preferredTime(row.get("preferred_time", String.class))
                        .service(row.get("service", String.class))
                        .message(row.get("message", String.class))
                        .source(row.get("source", String.class))
                        .status(row.get("status", String.class))
                        .whatsappStatus(row.get("whatsapp_status", String.class))
                        .createdAt(row.get("created_at", LocalDateTime.class))
                        .updatedAt(row.get("updated_at", LocalDateTime.class))
                        .build())
                .all()
                .collectList();

        Mono<Long> countMono = finalCountSpec.map((row, metadata) -> row.get(0, Long.class))
                .one()
                .defaultIfEmpty(0L);

        return Mono.zip(itemsMono, countMono)
                .map(tuple -> new PageImpl<>(tuple.getT1(), pageable, tuple.getT2()));
    }

    public Mono<Map<String, Long>> getEnquirySummary() {
        String sql = "SELECT " +
                "COUNT(*) AS total, " +
                "COUNT(*) FILTER (WHERE UPPER(status) = 'NEW') AS new_count, " +
                "COUNT(*) FILTER (WHERE UPPER(status) = 'CONTACTED') AS contacted_count, " +
                "COUNT(*) FILTER (WHERE UPPER(status) = 'CONFIRMED') AS confirmed_count " +
                "FROM website_appointment_enquiries";

        return databaseClient.sql(sql)
                .map((row, metadata) -> {
                    Map<String, Long> summary = new HashMap<>();
                    Long total = row.get("total", Long.class);
                    Long newCount = row.get("new_count", Long.class);
                    Long contactedCount = row.get("contacted_count", Long.class);
                    Long confirmedCount = row.get("confirmed_count", Long.class);
                    summary.put("total", total != null ? total : 0L);
                    summary.put("newCount", newCount != null ? newCount : 0L);
                    summary.put("contactedCount", contactedCount != null ? contactedCount : 0L);
                    summary.put("confirmedCount", confirmedCount != null ? confirmedCount : 0L);
                    return summary;
                })
                .one()
                .defaultIfEmpty(Map.of("total", 0L, "newCount", 0L, "contactedCount", 0L, "confirmedCount", 0L));
    }
}
