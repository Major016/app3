package cn.fintecher.fplms.service.web;

import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.common.model.WebSocketMessageDTO;
import cn.fintecher.fplms.service.service.notice.MessagePushService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * @Auther: xiaqun
 * @Description: websocket相关接口
 * @Date: 19:08 2020/12/21
 */

@RestController
@RequestMapping("/api/websocketController")
@Api(value = "websocket相关接口")
public class WebsocketController {
    private static final Logger log = LoggerFactory.getLogger(WebsocketController.class);

    @Autowired
    private MessagePushService messagePushService;

    /**
     * 发送websocket消息
     * userId:发送对象
     */
    @PostMapping("/sendMessage")
    @ApiOperation(value = "发送websocket消息", notes = "发送websocket消息")
    public ResponseEntity<Void> sendUser(@RequestBody WebSocketMessageDTO webSocketMessageDTO) {
        log.debug("REST request to send user,{},{}", webSocketMessageDTO.getUserId(), webSocketMessageDTO.getData());
        JSONObject jsonObject = webSocketMessageDTO.getData();
        WebSocketMessage message = JSON.parseObject(jsonObject.toJSONString(), WebSocketMessage.class);
        messagePushService.pushMsg(webSocketMessageDTO.getUserId(), message);

        return ResponseEntity.ok().build();
    }

}
