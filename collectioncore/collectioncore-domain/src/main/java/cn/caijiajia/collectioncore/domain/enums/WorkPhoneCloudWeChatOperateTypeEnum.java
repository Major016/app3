package cn.caijiajia.collectioncore.domain.enums;

import lombok.Getter;
/**
 * WorkPhoneCloudWeChatOperateTypeEnum enum
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Getter
public enum WorkPhoneCloudWeChatOperateTypeEnum {

    FRIENDS_CHAT("好友聊天"), SAY_HELLO("打招呼"), REPLY_TO_SAY_HELLO("回复打招呼");
    private String desc;

    WorkPhoneCloudWeChatOperateTypeEnum( String desc){
        this.desc=desc;
    }

}
