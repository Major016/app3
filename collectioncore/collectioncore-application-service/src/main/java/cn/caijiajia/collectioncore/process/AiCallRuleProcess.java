package cn.caijiajia.collectioncore.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.feign.ListhubClient;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/27 20:11
 */
@Slf4j
@Service
public class AiCallRuleProcess extends BaseBizFlowProcess<AiCallSendContext> {

    @Autowired
    private ListhubClient listhubClient;

    @Autowired
    private Configs config;

    @Autowired
    private CollectionCoreService collectionCoreService;

    @Override
    protected ProcessResult doProcess(ProcessContext<AiCallSendContext> processContext, AiCallSendContext aiCallSendContext) {
        ProcessResult processResult = ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();

        boolean inRange = collectionCoreService.withinTheOutboundCallTimeRange();
        if (!inRange) {
            log.warn("不在外呼时段 bizSerial:{}", aiCallSendContext.getBizSerial());
            aiCallSendContext.setExecStatus(ExecStatus.FAIL);
            aiCallSendContext.setStatusDetail(StatusDetail.ILLEGAL_PERIOD);
            processContext.getFacts().put("isIllegalPeriod", 1);
            throw new CjjServerException(ErrorResponseConstant.CALL_TIME_EXCEPTION_CODE, String.format(ErrorResponseConstant.CALL_TIME_EXCEPTION_MSG, aiCallSendContext.getBizSerial()));
        }


        boolean uidIsOnTheBlacklist = collectionCoreService.uidIsOnTheBlacklist(aiCallSendContext.getUid());
        if (uidIsOnTheBlacklist) {
            log.warn("命中用户黑名单 bizSerial:{}", aiCallSendContext.getBizSerial());
            aiCallSendContext.setExecStatus(ExecStatus.FAIL);
            aiCallSendContext.setStatusDetail(StatusDetail.BLACKLIST_UID);
            processContext.getFacts().put("isBlackUser", 1);
            throw new CjjServerException(ErrorResponseConstant.UID_BLACK_LIST_EXCEPTION_CODE, String.format(ErrorResponseConstant.UID_BLACK_LIST_EXCEPTION_MSG, aiCallSendContext.getBizSerial()));
        }

        boolean mobileIsOnTheBlacklist = collectionCoreService.mobileIsOnTheBlacklist(aiCallSendContext.getMobile());
        if (mobileIsOnTheBlacklist) {
            log.warn("命中手机黑名单 bizSerial:{}", aiCallSendContext.getBizSerial());
            aiCallSendContext.setExecStatus(ExecStatus.FAIL);
            aiCallSendContext.setStatusDetail(StatusDetail.BLACKLIST_MOBILE);
            processContext.getFacts().put("isBlackMobile", 1);
            throw new CjjServerException(ErrorResponseConstant.MOBILE_BLACK_LIST_EXCEPTION_CODE, String.format(ErrorResponseConstant.MOBILE_BLACK_LIST_EXCEPTION_MSG, aiCallSendContext.getBizSerial()));
        }

        return processResult;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
