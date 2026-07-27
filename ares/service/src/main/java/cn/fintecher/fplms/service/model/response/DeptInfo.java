package cn.fintecher.fplms.service.model.response;

import lombok.Data;

@Data
public class DeptInfo {
    private String orgId;
    private String orgName;
    private String parentId;
    private Integer order;
    private String pathId;
    private String pathLabel;
    private String orgType;
}
