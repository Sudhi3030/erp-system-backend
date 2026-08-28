package com.erp.system.payload.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class LoginResponse extends ApiResponse {

    private String token;
    private String type;
    private UserResponse user;
}
