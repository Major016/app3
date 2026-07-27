package cn.caijiajia.collectioncore.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.collectioncore.domain.bo.AiCallMobileInfoBo;
import cn.caijiajia.collectioncore.domain.bo.ParamExecuteContext;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/19 10:01
 */
@Service
@Slf4j
public class AiCallSendPreProcess extends BaseBizFlowProcess<AiCallSendContext> {

    @Autowired
    private CollectionCoreService collectionCoreService;



    @Override
    protected ProcessResult doProcess(ProcessContext<AiCallSendContext> processContext, AiCallSendContext aiCallSendContext) {

        ProcessResult processResult = ProcessResult.builder()
                .processExecStatus(BizFlowStatus.SUCCESS)
                .build();

        AiCallRecord aiCallRecordAdd = aiCallSendContext.getAiCallRecord();
        String uid = aiCallSendContext.getUid();
        AiCallTemplate aiCallTemplate = aiCallSendContext.getAiCallTemplate();

        //1、实时参数
        if (StringUtils.isNotBlank(aiCallTemplate.getParamList())) {
            List<String> paramKeys = Arrays.asList(aiCallTemplate.getParamList().split(","));
            Map<String, String> param = collectionCoreService.getParam(paramKeys, aiCallRecordAdd.getBizSerial()
                    , ParamExecuteContext.builder().uid(uid)
                            .mobile(aiCallRecordAdd.getMobile())
                            .tenant(aiCallRecordAdd.getTenant())
                            .aiCallTemplateCode(aiCallTemplate.getTemplateCode())
                            .build());
            aiCallRecordAdd.setParam(JSON.toJSONString(param));
            if (param == null){
                aiCallSendContext.setExecStatus(ExecStatus.FAIL);
                aiCallSendContext.setStatusDetail(StatusDetail.GET_TASK_PARAM_FAIL);
                processResult.setProcessExecStatus(BizFlowStatus.ERROR);
                return processResult;
            }
            for (String paramKey : paramKeys) {
                //因为供应商对模板中的参数都是强校验，如果为空则接口就报错了，所以此处快速失败原则
                if(StringUtils.isBlank(param.get(paramKey))){
                    aiCallSendContext.setExecStatus(ExecStatus.FAIL);
                    aiCallSendContext.setStatusDetail(StatusDetail.GET_TASK_PARAM_FAIL);
                    processResult.setProcessExecStatus(BizFlowStatus.ERROR);
                    return processResult;
                }
            }
        }
        //2、用户名
        aiCallSendContext.setName(collectionCoreService.getName(uid));
        String contextMobile = aiCallSendContext.getMobile();
        log.info("上游透传手机号contextMobile:{}", contextMobile);
        //上游传参使用透传手机号
        if (aiCallTemplate.getOutbondTarget().equals("EXTERNAL_PARAM") && StringUtils.isBlank(contextMobile)) {
            log.warn("上游透传手机号为空bizSerial:{}", aiCallSendContext.getBizSerial());
            aiCallSendContext.setExecStatus(ExecStatus.FAIL);
            aiCallSendContext.setStatusDetail(StatusDetail.EXTERNAL_PARAM_ISNULL);
            processResult.setProcessExecStatus(BizFlowStatus.ERROR);
            throw new CjjServerException(ErrorResponseConstant.EXTERNAL_PARAM_ISNULL_CODE, String.format(ErrorResponseConstant.EXTERNAL_PARAM_ISNULL_CODE_MSG, aiCallSendContext.getTemplateCode()));
        }
        String mobile = null;
        String userRelation = null;
        if (aiCallTemplate.getOutbondTarget().equals("EXTERNAL_PARAM")) {
            mobile = contextMobile;
            userRelation = "EXTERNAL_PARAM";
        } else {
            //3、手机号
            AiCallMobileInfoBo mobileInfo;
            try {
                mobileInfo = collectionCoreService.getMobileInfo(uid, aiCallTemplate.getOutbondTarget());
            } catch (Exception e) {
                log.warn("getMobileInfo exception,uid:{}", uid, e);
                aiCallSendContext.setExecStatus(ExecStatus.FAIL);
                aiCallSendContext.setStatusDetail(StatusDetail.SYSTEM_ERROR);
                processResult.setProcessExecStatus(BizFlowStatus.ERROR);
                throw new CjjServerException(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_CODE, String.format(ErrorResponseConstant.CAN_NOT_FETCH_MOBILE_EXCEPTION_MSG, aiCallSendContext.getUid()));
            }
            mobile = mobileInfo.getMobile();
            userRelation = mobileInfo.getUserRelation();
        }
        log.info("手机号mobile:{}", mobile);
        aiCallSendContext.setMobile(mobile);
        aiCallRecordAdd.setMobile(mobile);
        aiCallRecordAdd.setUserRelation(userRelation);
        //4、contId
        Long contId = collectionCoreService.getContId(aiCallRecordAdd.getCaseNumber(), mobile);
        aiCallRecordAdd.setContId(contId);
        return processResult;
    }



    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }




}
