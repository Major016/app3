package cn.fintecher.fplms.service.service.approval.impl;

import cn.caijiajia.aresplus.dto.enums.DeleteStatus;
import cn.caijiajia.collectioncore.common.req.WorkPhoneShutdownOrRestartReq;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.feignclient.WorkPhoneFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.enums.WorkPhoneOperateStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.MsgNotice;
import cn.fintecher.fplms.entity.domain.PlcCloudMobileAccount;
import cn.fintecher.fplms.entity.domain.PlcMobileOperationLog;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.ApplyContentModel;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.repository.PlcCloudMobileAccountRepository;
import cn.fintecher.fplms.service.repository.PlcMobileOperationLogRepository;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * CloudMobileShutdownOrRestartApprovalStrategy
 * @author duanchengmin
 * @version 1.0
 * @date 2023/5/11 17:38
 */
@Service
public class CloudMobileShutdownOrRestartApprovalStrategy extends AbstractApprovalStrategy {

    @Autowired
    private PlcMobileOperationLogRepository operationLogRepository;

    @Autowired
    private WorkPhoneFeignClient workPhoneFeignClient;

    @Autowired
    private PlcCloudMobileAccountRepository plcCloudMobileAccountRepository;

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
        operationLogRepository.updateOperateStatusByApplyNo(WorkPhoneOperateStatus.FAILED.name(),applyNo );
        return ;
    }

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        //审批拒绝
        if(ApplyStatus.REJECT.equals(approvalResultDTO.getApplyStatus())){
            operationLogRepository.updateOperateStatusByApplyNo(WorkPhoneOperateStatus.FAILED.name(),approvalResultDTO.getApplyNo() );
            return ;
        }
        //审批通过
        //step1.修改记录为处理中，状态为PROCESSING
        PlcMobileOperationLog plcMobileOperationLog=operationLogRepository.queryPlcMobileOperationLogByApplyNo(approvalResultDTO.getApplyNo());
        if(!WorkPhoneOperateStatus.INIT.name().equals(plcMobileOperationLog.getStatus())){
            throw new CjjClientException(500, "云手机已经重启或正在重启中，无需重复操作，申请号为:{}" + approvalResultDTO.getApplyNo());
        }
        operationLogRepository.updateOperateStatusByApplyNo(WorkPhoneOperateStatus.PROCESSING.name(),approvalResultDTO.getApplyNo() );
        //step2.调用collectioncore关机或者重启接口
        WorkPhoneShutdownOrRestartReq workPhoneShutdownOrRestartReq=new WorkPhoneShutdownOrRestartReq();
        workPhoneShutdownOrRestartReq.setType(plcMobileOperationLog.getType());
        workPhoneShutdownOrRestartReq.setBizId(plcMobileOperationLog.getBizId());
        workPhoneShutdownOrRestartReq.setDeviceId(plcMobileOperationLog.getDeviceId());
        ResultDto resultDto=null;
        try {
            logger.info("调用collectionCore请求参数:{}",workPhoneShutdownOrRestartReq);
            resultDto=workPhoneFeignClient.shutdownOrRestart(workPhoneShutdownOrRestartReq);
        }catch (Exception e){
            logger.error("调用collectionCore关机重启接口失败",e);
            //重启记录置为失败
            operationLogRepository.updateOperateStatusByApplyNo(WorkPhoneOperateStatus.FAILED.name(),approvalResultDTO.getApplyNo() );
        }
        if(resultDto==null || resultDto.getCode()!=200 ){
            operationLogRepository.updateOperateStatusByApplyNo(WorkPhoneOperateStatus.FAILED.name(),approvalResultDTO.getApplyNo() );
        }
    }

    @Override
    public ApplyDetailResponse getApproval(String applyNo, UserModel userModel) {
        ApplyDetailResponse applyDetailResponse= super.getApproval(applyNo, userModel);
        PlcMobileOperationLog plcMobileOperationLog = operationLogRepository.queryPlcMobileOperationLogByApplyNo(applyNo);
        if (plcMobileOperationLog != null) {
            PlcCloudMobileAccount cloudMobileAccount =  plcCloudMobileAccountRepository.selectByStaffUserName(plcMobileOperationLog.getOperatorUserName(), DeleteStatus.NO.getCode());
            if(Objects.nonNull(cloudMobileAccount)){
                ApplyContentModel applyContentModel = ApplyContentModel.builder()
                        .deviceId(plcMobileOperationLog.getDeviceId())
                        .reason(plcMobileOperationLog.getReason())
                        .type(plcMobileOperationLog.getType())
                        .workPhoneNumber(StringUtils.EMPTY)
                        .account(cloudMobileAccount.getMobileAccount())
                        .build();
                applyDetailResponse.setApplyContent(applyContentModel);
            }
        }
        return applyDetailResponse;
    }

    @Override
    protected MsgNotice buildPendingMsg(CaseApplyRecord caseApplyRecord) {
        return super.assemblePendingMsg(caseApplyRecord, NoticeMsgName.WORK_PHONE_CLOSE_RESTART);
    }
}
