package cn.caijiajia.collectioncore.service.cycle;


import cn.caijiajia.collectioncore.common.resp.cycle.CycleUploadTextResp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import cn.caijiajia.collectioncore.repository.cycle.PushQualityOrderBORepository;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.CycleUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/14
 */
@Slf4j
@Service
public class PushTextCompensationServiceImpl extends AbstractXunHuanCompensationService {

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private PushQualityOrderBORepository pushQualityOrderBORepository;

    @Autowired
    private Configs configs;

    @Override
    public boolean process(ExternalCallCompensationLogResp data) {
        //可重试次数
        Integer definedNum = configs.getUploadRecordRepeatNum() == null ? 3 : configs.getUploadRecordRepeatNum();
        List<PushQualityOrder> pushQualityOrderList = pushQualityOrderBORepository.loadByActionSerial(data.getBizId());
        if (CollectionUtils.isEmpty(pushQualityOrderList)) {
            log.error("pushTextCompensationServiceImpl compensation record is null,actionSerial is [{}]", data.getBizId());
            return Boolean.FALSE;
        }
        PushQualityOrder pushQualityOrder = pushQualityOrderList.get(0);
        //当前重试次数
        Integer repeatNum = 0;
        CycleUploadTextResp cycleUploadTextResp = null;
        boolean success = invokeXunHuanUploadText(cycleUploadTextResp, data, pushQualityOrder, repeatNum, definedNum);
        //回调后还会更新，需要精确更新
        PushQualityOrder updateOrder = CycleUtil.getUpdateOrder(pushQualityOrder);
        Integer updateResult = pushQualityOrderBORepository.update(updateOrder);
        if (updateResult <= 0) {
            log.error("pushTextCompensationServiceImpl update pushQualityOrder error [{}]", JSON.toJSONString(pushQualityOrder));
            return Boolean.FALSE;
        }
        return success;
    }

    private boolean invokeXunHuanUploadText(CycleUploadTextResp cycleUploadTextResp, ExternalCallCompensationLogResp data,
                                            PushQualityOrder pushQualityOrder, Integer repeatNum, Integer definedNum) {
        try {
            if (repeatNum <= definedNum) {
                repeatNum++;
                pushQualityOrder.setPushNum(pushQualityOrder.getPushNum() == null ? 1 : pushQualityOrder.getPushNum() + 1);
                cycleUploadTextResp = collectionGatewayAdaptor.sendMsg(data.getChannel(), AiChannelApiEnum.getEnum(data.getInterfaceKey()), data.getParam(), CycleUploadTextResp.class);
                log.info("repeatNum:[{}], pushTextCompensationServiceImpl textCheck cycle upload recording response:[{}]", repeatNum, cycleUploadTextResp == null ? null : JSON.toJSONString(cycleUploadTextResp));
                while (repeatNum <= definedNum && (cycleUploadTextResp == null || !cycleUploadTextResp.isSuccess())) {
                    repeatNum++;
                    pushQualityOrder.setPushNum(pushQualityOrder.getPushNum() == null ? 1 : pushQualityOrder.getPushNum() + 1);
                    cycleUploadTextResp = collectionGatewayAdaptor.sendMsg(data.getChannel(), AiChannelApiEnum.getEnum(data.getInterfaceKey()), data.getParam(), CycleUploadTextResp.class);
                    log.info("repeatNum:[{}], pushTextCompensationServiceImpl textCheck cycle upload recording response:[{}]", repeatNum, cycleUploadTextResp == null ? null : JSON.toJSONString(cycleUploadTextResp));
                }
                return dealPushTextResponse(cycleUploadTextResp, pushQualityOrder);
            } else {
                return Boolean.FALSE;
            }
        } catch (Exception e) {
            log.error("repeatNum:[{}], pushTextCompensationServiceImpl textCheck cycle upload recording error,pushQualityOrder[{}]", repeatNum, JSON.toJSONString(pushQualityOrder), e);
            return invokeXunHuanUploadText(cycleUploadTextResp, data, pushQualityOrder, repeatNum, definedNum);
        }
    }

    private boolean dealPushTextResponse(CycleUploadTextResp cycleUploadTextResp, PushQualityOrder pushQualityOrder) {
        if (cycleUploadTextResp.isSuccess()) {
            pushQualityOrder.setPushStatus(Boolean.TRUE);
            return Boolean.TRUE;
        } else {
            pushQualityOrder.setPushStatus(Boolean.FALSE);
            return Boolean.FALSE;
        }
    }
}
