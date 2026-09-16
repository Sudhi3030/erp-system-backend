package com.erp.system.payload.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class LeadSourceCountDTO {

    private String source;
    private Long count;
}
