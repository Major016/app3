package cn.fintecher.fplms.service.model.response;

import lombok.Data;

/**
 * CloudMobileWechatAddFirendResponse
 */
@Data
public class CloudMobileWechatAddFriendResponse {

    private String uid;
    private String phoneSha256;
    private String realName;
    private String caseNumber;
    private String socialRelations;
    private String virtualPhoneNumber;
}
