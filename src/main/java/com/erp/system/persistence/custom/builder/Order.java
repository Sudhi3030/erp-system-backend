package com.erp.system.persistence.custom.builder;

import com.erp.system.persistence.custom.constants.OrderType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class Order {

    private Column columnName;

    private OrderType orderType;

}
