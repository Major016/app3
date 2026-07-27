package cn.caijiajia.collectioncore.service.cycle;

import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.domain.bo.CycleQualityInvokeBo;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liuxiang2640
 * @date 2022/4/16
 * description: 循环ASR接口补偿类
 */
@Component("cycleAsrCompensateServiceImpl")
public class CycleAsrCompensateServiceImpl extends AbstractXunHuanCompensationService{

    @Autowired
    private QualityCallbackService qualityCallbackService;

    @Override
    public boolean process(ExternalCallCompensationLogResp externalCallCompensationLogResp) {
        CycleQualityInvokeBo cycleQualityInvokeBo = JSON.parseObject(externalCallCompensationLogResp.getParam(), CycleQualityInvokeBo.class);
        return qualityCallbackService.handleAsr(cycleQualityInvokeBo.getSourceId(), cycleQualityInvokeBo.getCallbackLogId());
    }
}
