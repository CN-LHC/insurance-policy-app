package com.insurance.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("insurance_policy")
public class InsurancePolicy {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long carTypeId;

    private Long companyId;

    private Long coverageAreaId;

    private String rules;

    private String conditions;

    private String rebateRules;

    private String notes;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    // 非数据库字段，用于关联查询
    @TableField(exist = false)
    private String carTypeName;

    @TableField(exist = false)
    private String companyName;

    @TableField(exist = false)
    private String coverageAreaName;
}
