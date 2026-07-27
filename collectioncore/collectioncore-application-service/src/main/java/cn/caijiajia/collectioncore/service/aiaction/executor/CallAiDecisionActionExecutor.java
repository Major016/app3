package cn.caijiajia.collectioncore.service.aiaction.executor;

import cn.caijiajia.collectioncore.domain.bo.aiaction.ActionContactInfo;
import cn.caijiajia.collectioncore.domain.bo.aiaction.AiCallActionParams;
import cn.caijiajia.collectioncore.domain.enums.aidecision.ActionType;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.collectioncore.service.aicall.DhAiCallService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

/**
 * 拨打电话动作执行器
 *
 * @author yaosongbing
 **/
@Service
public class CallAiDecisionActionExecutor extends AbstractAiDecisionActionExecutor {


    @Autowired
    private DhAiCallService dhAiCallService;




    /**
     * 执行外呼动作的具体处理逻辑。
     *
     * @param actionExecuteRecord 动作执行记录
     */
    @Override
    protected void doExecute(ActionExecuteRecord actionExecuteRecord) {
        AiCallActionParams aiCallActionParams = JSON.parseObject(actionExecuteRecord.getParamsJson(), AiCallActionParams.class);

        if (Objects.isNull(aiCallActionParams) ||  StringUtils.isBlank(aiCallActionParams.getRuleCode())) {
            throw new CjjServerException(10001,"人群规则码为空");
        }


        ActionContactInfo actionContactInfo = super.queryActionContactInfo(actionExecuteRecord.getUid(), aiCallActionParams.getTarget());
        if (Objects.isNull(actionContactInfo)) {
            throw new CjjServerException(10001, "外呼对象为空");
        }

        String bizSerial = UUID.randomUUID().toString().toLowerCase();
        actionExecuteRecord.setBizSerial(bizSerial);
        //更新 bizSerial
        super.updateActionBizSerial(actionExecuteRecord);

        //开始外呼
        dhAiCallService.aiDecisionActionSend(actionExecuteRecord, actionContactInfo);
    }

    /**
     * 判断是否支持外呼类动作。
     *
     * @param actionType 动作类型
     * @return true-支持
     */
    @Override
    public boolean supports(ActionType actionType) {
        return ActionType.CALL_SELF.equals(actionType) || ActionType.CALL_THIRD.equals(actionType);
    }
}
