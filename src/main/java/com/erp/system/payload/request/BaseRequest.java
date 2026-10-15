package com.erp.system.payload.request;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class BaseRequest {
    private UUID uuid;
    private UUID userId;
    private int pageSize;
    private int pageNo;
    private String filter;
    private String searchKey;
    private String genderFilter;
    private String priceRangeFilter;
}
