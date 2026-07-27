package cn.caijiajia.aresjob.consumer;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresjob.service.AiScriptService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;


/**
 * The type Ai script by summary consumer.
 */
@Slf4j
@Service
public class AiScriptBySummaryConsumer implements MessageListener {

    @Autowired
    private AiScriptService aiScriptService;

    @Autowired
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Override
    public void onMessage(Message message) {
        String messageBody = new String(message.getBody(), Charset.defaultCharset());
        JSONObject jsonObject = JSONObject.parseObject(messageBody);
        String caseNumber = jsonObject.getString("caseNumber");
        if(StringUtils.isBlank(caseNumber)){
            return;
        }
        PlcCaseInfo plcCaseInfo = plcCaseInfoMapper.findByCaseNumber(caseNumber);
        if(plcCaseInfo==null||StringUtils.isBlank(plcCaseInfo.getUid())){
            return;
        }
        aiScriptService.executeAiScript(plcCaseInfo.getUid(),"AI_SUMMARY_SUCCESS",caseNumber);
        log.info("job execute message:{}", messageBody);
    }

}