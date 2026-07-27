package cn.caijiajia.collectioncore.listener;

import cn.caijiajia.collectioncore.domain.bo.AiSmsReceiptsMsg;
import cn.caijiajia.collectioncore.service.aisms.AiSmsActionService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 交互式短信发送结果回执
 * @author liuxiang2640
 * @date 2024/4/24
 */
@Component
@Slf4j
public class AiSmsReceiptsListener  {

    @Resource
    private AiSmsActionService aiSmsActionService;

    /**
     * 短信回执消费
     * @param aiSmsReceiptsMsg 回执参数
     */
    public void aiSmsReceipts(@Payload AiSmsReceiptsMsg aiSmsReceiptsMsg) {
        //1、根据短信唯一流水号找到发送记录，更新短信供应商、状态、内容等字段
        log.info("AiSmsReceiptsListener, 接受消息内容为：{}" , JSONObject.toJSONString(aiSmsReceiptsMsg));
        if (StringUtils.isAnyBlank(aiSmsReceiptsMsg.getTransSerial(),
                aiSmsReceiptsMsg.getContent(),
                aiSmsReceiptsMsg.getStatus(),
                aiSmsReceiptsMsg.getMsgId())) {
            log.warn("通知中心短信回执mq消息缺失字段，请找通知中心排查");
            return;
        }
        aiSmsActionService.receiptsUpdate(aiSmsReceiptsMsg);
    }



}
