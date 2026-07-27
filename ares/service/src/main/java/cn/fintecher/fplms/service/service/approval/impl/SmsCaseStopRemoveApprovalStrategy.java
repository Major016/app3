package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.NoticeMsgName;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.dto.approval.ApprovalResultDTO;
import cn.fintecher.fplms.service.model.CaseStopRecordModel;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.repository.PersonalContactRepository;
import cn.fintecher.fplms.service.repository.StopCollectionRecordRepository;
import cn.fintecher.fplms.service.repository.StopCollectionRepository;
import cn.fintecher.fplms.service.service.CaseStopService;
import cn.fintecher.fplms.service.service.approval.AbstractApprovalStrategy;
import cn.fintecher.fplms.service.service.enums.RemoveApplyStatusEnum;
import cn.fintecher.fplms.service.service.enums.StopStatusEnum;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 短信停催解除审批
 *
 * @author shijianpeng
 */
@Service
public class SmsCaseStopRemoveApprovalStrategy extends AbstractApprovalStrategy<List<CaseStopRecordModel>> {
    @Resource
    private CaseStopService caseStopService;
    @Resource
    private StopCollectionRepository stopCollectionRepository;
    @Resource
    private StopCollectionRecordRepository stopCollectionRecordRepository;
    @Resource
    private PersonalContactRepository personalContactRepository;

    @Override
    public ApplyDetailResponse<List<CaseStopRecordModel>> getApproval(String applyNo, UserModel userModel) {
        // 获取停催记录
        ApplyDetailResponse<List<CaseStopRecordModel>> applyDetailResponse = super.getSimpleApproval(applyNo);
        if (applyDetailResponse == null) {
            return null;
        }
        // 获取停催记录
        applyDetailResponse.setData(caseStopService.getCaseStopRecordModel(applyNo));
        return applyDetailResponse;
    }

    @Override
    protected void doBusinessAfterApproveOver(ApprovalResultDTO approvalResultDTO, UserModel userModel) {
        ApplyStatus applyStatus = approvalResultDTO.getApplyStatus();
        String applyNo = approvalResultDTO.getApplyNo();
        // 获取停催记录
        List<StopCollectionRecord> stopCollectionRecordList = stopCollectionRecordRepository.findByApplyNo(applyNo);
        stopCollectionRecordList.forEach(stopCollectionRecord -> {
            // 通过
            if (ApplyStatus.PASS.equals(applyStatus)) {
                caseStopService.passCaseStopRecord(stopCollectionRecord, userModel);
                Long contId = stopCollectionRecord.getContId();
                // 获取个人联系方式
                Optional.ofNullable(caseStopService.getPersonalContacts(contId, stopCollectionRecord.getCaseNumber()))
                        .ifPresent(personalContactList -> {
                                    personalContactList.forEach(personalContact -> {
                                        personalContact.setPauseSms(CommonFlag.NO);
                                        personalContact.setPauseSmsDate(null);
                                        personalContact.setPauseSmsDueDate(null);
                                    });
                                    // 更新个人联系方式
                                    personalContactRepository.saveAll(personalContactList);
                                    List<Long> contIdList = personalContactList.stream().map(PersonalContact::getId).collect(Collectors.toList());
                                    Optional.ofNullable(stopCollectionRepository.findByContId(contIdList, stopCollectionRecord.getStopType(), StopStatusEnum.STOPPING.getStatus()))
                                            .ifPresent(stopCollectionList -> {
                                                stopCollectionList.forEach(stopCollection -> this.assembleStopCollection(stopCollectionRecord, stopCollection));
                                                stopCollectionRepository.saveAll(stopCollectionList);
                                            });
                                }
                        );
            }
            // 拒绝
            if (ApplyStatus.REJECT.equals(applyStatus)) {
                caseStopService.rejectCaseStopRecord(stopCollectionRecord, userModel);
            }
        });
    }

    @Override
    protected void doBusinessAfterOverdue(String applyNo) {
        // 审批过期
        caseStopService.overdueCaseStopRecord(applyNo);
    }

    @Override
    protected MsgNotice buildPendingMsg(CaseApplyRecord caseApplyRecord) {
        // 获取消息类型
        return super.assemblePendingMsg(caseApplyRecord, this.getNoticeMsgName(caseApplyRecord.getApplyCategory()));
    }

    /**
     * assemble
     *
     * @param stopCollectionRecord stopCollectionRecord
     * @param stopCollection       stopCollection
     */
    private void assembleStopCollection(StopCollectionRecord stopCollectionRecord, StopCollection stopCollection) {
        Date now = new Date();
        stopCollection.setStopReason(stopCollectionRecord.getReason());
        stopCollection.setStopStatus(StopStatusEnum.REMOVED.getStatus());
        stopCollection.setRemoveApplyStatus(RemoveApplyStatusEnum.PASS.getStatus());
        stopCollection.setRemoveTime(now);
        stopCollection.setRemoveUserName(stopCollectionRecord.getApplyUserName());
        stopCollection.setRemoveRealName(stopCollectionRecord.getApplyRealName());
        stopCollection.setRemoveFromSystem(stopCollectionRecord.getFromSystem());
        stopCollection.setRemoveReason(stopCollectionRecord.getReason());
        stopCollection.setRemoveRemark(stopCollectionRecord.getRemark());
    }

    /**
     * 获取消息类型
     *
     * @param applyCategory applyCategory
     * @return NoticeMsgName
     */
    private NoticeMsgName getNoticeMsgName(ApplyCategory applyCategory) {
        return ApplyCategory.SMS_CASE_STOP_REMOVE.equals(applyCategory) ?
                NoticeMsgName.SMS_CASE_STOP_REMOVE : NoticeMsgName.SMS_CASE_MEDIATE_REMOVE;
    }
}
