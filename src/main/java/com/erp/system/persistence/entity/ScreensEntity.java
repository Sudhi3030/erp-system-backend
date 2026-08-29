package com.erp.system.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(callSuper = true)
@Table("screens")
public class ScreensEntity extends BasicEntity{

    @Id
    private UUID uuid;
    private String screenName;
    private String description;
}
