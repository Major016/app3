package cn.fintecher.fplms.service.model.response;

import lombok.Data;

/**
 * 数禾用户号码平台联系人信息
 */
@Data
public class CustomerContactInfoVO {
    private String useName;
    private String createdAt;
    private String extendInfo;
    private String id;
    private String phone;
    private String phoneType;
    private String sourceScene;
    private String sourceSystem;
    private String uid;
    private String updatedAt;
    private String useRelation;
}
