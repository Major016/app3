package cn.caijiajia.aresplus.consumer;

import cn.caijiajia.aresplus.application.service.reduction.ReductionService;
import cn.caijiajia.aresplus.dto.req.reduction.ReductionSignInfoReq;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcReductionApply;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Objects;

/**
 * 意愿结果
 *
 * @author wangdayong
 */
@Component
@Slf4j
public class IntentionResultConsumer implements MessageListener {

    @Resource
    private ReductionService reductionService;

    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        log.info("message:{}", messageBody);
        if (StringUtils.isBlank(messageBody)) {
            return;
        }
        JSONObject data = JSONObject.parseObject(messageBody);
        String scene = data.getString("scene");
        String bizSerialNo = data.getString("bizSerialNo");
        if (!scene.equals("STRONG_EVIDENCE_AFTER_LOANING")) {
            log.warn("意愿视频不是赋强业务");
            return;
        }
        PlcReductionApply reductionApply = reductionService.queryReductionApply(bizSerialNo);
        if (Objects.isNull(reductionApply)) {
            log.warn("减免编号不存在bizSerialNo:{}", bizSerialNo);
            return;
        }
        //发起赋强
        ReductionSignInfoReq req = ReductionSignInfoReq.builder().reductionNo(bizSerialNo).uid(reductionApply.getUid()).build();
        reductionService.reductionContractSign(req);
    }
}
