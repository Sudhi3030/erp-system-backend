package com.erp.system.payload.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
@RequiredArgsConstructor
public class ApiResponse {

    private Boolean status;
    private String message;
    private String statusCode;

}
