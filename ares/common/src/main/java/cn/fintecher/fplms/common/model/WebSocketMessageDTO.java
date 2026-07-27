package cn.fintecher.fplms.common.model;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class WebSocketMessageDTO {
    private Long userId;
    private JSONObject data;
}
