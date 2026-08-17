package com.erp.system.payload.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class ApiGetResponse extends ApiResponse {

    private Object result;
    private long totalElements;
    private int noOfElements;
    private int noOfPages;

}
