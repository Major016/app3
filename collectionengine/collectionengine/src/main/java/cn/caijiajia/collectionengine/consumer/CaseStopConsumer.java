package cn.caijiajia.collectionengine.consumer;

import cn.caijiajia.collectionengine.bo.CaseStopMsg;
import cn.caijiajia.collectionengine.service.RecommendCaseInfoService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 停催消息
 *
 * @author shijianpeng
 */
@Component
public class CaseStopConsumer {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private RecommendCaseInfoService recommendCaseInfoService;

    public void consumer(@Payload CaseStopMsg caseStopMsg) {
        logger.info("caseStopMsg:{}", caseStopMsg);
        if (caseStopMsg == null) {
            return;
        }
        String caseNumber = caseStopMsg.getCaseNumber();
        if (StringUtils.isNotBlank(caseNumber)) {
            recommendCaseInfoService.updateCaseWhenCaseStop(caseNumber);
        }
    }

}
