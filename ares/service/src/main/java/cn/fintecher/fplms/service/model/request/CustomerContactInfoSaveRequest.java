package cn.fintecher.fplms.service.model.request;

import lombok.Data;

@Data
public class CustomerContactInfoSaveRequest {
    private String phone;
    private String phoneType;
    private String userRelation;
    private String useName;
}
