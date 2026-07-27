package cn.caijiajia.collectioncore.service.cycle;


import cn.caijiajia.collectioncore.common.req.cycle.PushTextCheckRequest;
import cn.caijiajia.collectioncore.common.req.cycle.TextCheckRequest;
import cn.caijiajia.collectioncore.common.resp.cycle.ExternalCallCompensationLogResp;
import cn.caijiajia.collectioncore.config.structmap.cycle.PushQualityOrderStructMapper;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PushQualityOrder;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/07/15
 */
@Slf4j
@Service
public class PushTextCheckCompensationServiceImpl extends AbstractXunHuanCompensationService {

    @Autowired
    private PushQualityOrderService pushQualityOrderService;

    @Autowired
    private PushQualityOrderStructMapper pushQualityOrderStructMapper;

    @Override
    public boolean process(ExternalCallCompensationLogResp data) {
        String param = data.getParam();
        PushTextCheckRequest pushTextCheckRequest = JSON.parseObject(param, PushTextCheckRequest.class);
        log.info("compensation pushTextCheck request body:[{}]", JSON.toJSONString(pushTextCheckRequest));
        PushQualityOrder pushQualityOrder = pushQualityOrderStructMapper.mapPushTextCheck(pushTextCheckRequest);
        pushQualityOrder.setQualityDataId(pushTextCheckRequest.getTextId().toString());
        Map<String, String> userDefinedValues = pushTextCheckRequest.getUserDefinedValues();
        userDefinedValues.put("textType", pushTextCheckRequest.getTextType());
        userDefinedValues.put("textId", pushTextCheckRequest.getTextId().toString());
        TextCheckRequest textCheckRequest = TextCheckRequest.builder()
                .category(pushTextCheckRequest.getSessionType())
                .build();
        try {
            if (QualityDataTypeEnum.MSG_TYPE.getCode().equals(pushTextCheckRequest.getTextType()) || QualityDataTypeEnum.WECHAT_TYPE.getCode().equals(pushTextCheckRequest.getTextType())) {
                //组装质检参数和流水表参数
                boolean isSuccess = pushQualityOrderService.buildTextRequest(pushTextCheckRequest, pushQualityOrder, textCheckRequest, userDefinedValues);
                if (!isSuccess) {
                    log.error("compensation textId is not exist[{}]", pushTextCheckRequest.getTextId());
                    return false;
                }
            } else {
                return false;
            }
            userDefinedValues.entrySet().removeIf(entry -> StringUtils.isEmpty(entry.getValue()));
            pushQualityOrder.setCustomParam(JSON.toJSONString(userDefinedValues));
            textCheckRequest.setUser_defined_values(userDefinedValues);
            //落流水表
            Integer result = pushQualityOrderService.addPushQualityOrder(pushQualityOrder);
            if (result <= 0) {
                log.error("compensation pushTextCheck add pushQualityOrder error [{}]", JSON.toJSONString(pushQualityOrder));
                return false;
            }
            //推送质检
            pushQualityOrderService.textCheck(textCheckRequest, pushTextCheckRequest.getBizChannel(), pushQualityOrder);
        } catch (Exception e) {
            log.error("compensation pushTextCheck error,request[{}]", JSON.toJSONString(pushTextCheckRequest), e);
            return false;
        }
        return true;
    }
}
