package cn.fintecher.fplms.common.model;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class SseSendMessage {
    private String userId;
    private WebSocketMessage data;
}
