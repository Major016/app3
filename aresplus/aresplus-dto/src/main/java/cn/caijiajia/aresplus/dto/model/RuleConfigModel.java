package cn.caijiajia.aresplus.dto.model;

import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
public class RuleConfigModel {
    private Long id;

    private String ruleName;

    private String ruleConfigType;

    private String status;

    private String replaceConfigStatus;

    private String bpmCode;

    private String bpmSecondCategory;

    private String bpmThirdCategory;

    private String ruleDescription;

    private List<Long> roleIdList;

    private String createdBy;

    private String updatedBy;

    private Date createdAt;

    private Date updatedAt;

    private List<Map<String, Object>> itemDetails;
}
