package cn.caijiajia.aresplus.dto.req.sms;

import lombok.Data;

import java.util.List;

@Data
public class SendWorkPhoneMsgRequest {
    private String msgId;
    private List<String> phones;
    private String msgContent;
    private String uid;
    private String deviceId;
    private Integer simSlot;
}
