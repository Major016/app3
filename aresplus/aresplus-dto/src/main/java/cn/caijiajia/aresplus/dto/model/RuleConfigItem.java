package cn.caijiajia.aresplus.dto.model;

import lombok.Data;

import java.util.Date;

@Data
public class RuleConfigItem {
    private Long id;

    private Long ruleConfigId;

    private String itemCode;

    private String itemName;

    private String itemGroup;

    private String configMode;

    private Integer priority;

    private Date createdAt;

    private Date updatedAt;

    private String configValue;
}
