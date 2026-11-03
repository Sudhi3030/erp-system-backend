package com.erp.system.persistence.repository;

import com.erp.system.persistence.entity.WebsiteAppointmentEnquiry;
import org.springframework.data.r2dbc.repository.R2dbcRepository;

import java.util.UUID;

public interface WebsiteAppointmentEnquiryRepository extends R2dbcRepository<WebsiteAppointmentEnquiry, UUID> {
}
