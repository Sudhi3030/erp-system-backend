package com.erp.system.persistence.custom.builder;

import com.erp.system.persistence.custom.constants.OrderType;
import lombok.Builder;

@Builder
public class Column {

    private String columnName;

    private String alias;

    private OrderType orderType;

    public String columnName() {
        return columnName;
    }

    public String alias() {
        return alias;
    }

}
