package cn.caijiajia.collectioncore.service.cycle;

import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.domain.bo.CycleQualityInvokeBo;
import cn.caijiajia.collectioncore.domain.enums.cycle.CycleQualityTypeEnum;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liuxiang2640
 * @date 2022/4/16
 * description: 循环质检结果接口补偿类
 */
@Component("cycleQualityResultCompensateServiceImpl")
public class CycleQualityResultCompensateServiceImpl extends AbstractXunHuanCompensationService {

    @Autowired
    private QualityCallbackService qualityCallbackService;


    @Override
    public boolean process(ExternalCallCompensationLogResp externalCallCompensationLogResp) {
        CycleQualityInvokeBo cycleQualityInvokeBo = JSON.parseObject(externalCallCompensationLogResp.getParam(), CycleQualityInvokeBo.class);
        return qualityCallbackService.handleQualityResult(cycleQualityInvokeBo.getSourceId(),cycleQualityInvokeBo.getCheckListId(), cycleQualityInvokeBo.getCallbackLogId(), CycleQualityTypeEnum.getEnum(cycleQualityInvokeBo.getCycleQualityTypeCode()));
    }
}
