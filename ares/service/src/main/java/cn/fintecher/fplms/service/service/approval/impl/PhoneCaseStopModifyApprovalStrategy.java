package cn.fintecher.fplms.service.service.approval.impl;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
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
import cn.fintecher.fplms.service.service.enums.StopStatusEnum;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 电话停催修改审批
 *
 * @author shijianpeng
 */
@Service
public class PhoneCaseStopModifyApprovalStrategy extends AbstractApprovalStrategy<List<CaseStopRecordModel>> {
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
        // 获取审批详情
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
        // 修改停催记录
        ApplyStatus applyStatus = approvalResultDTO.getApplyStatus();
        String applyNo = approvalResultDTO.getApplyNo();
        // 停催记录
        List<StopCollectionRecord> stopCollectionRecordList = stopCollectionRecordRepository.findByApplyNo(applyNo);
        stopCollectionRecordList.forEach(stopCollectionRecord -> {
            if (ApplyStatus.PASS.equals(applyStatus)) {
                // 通过修改停催记录
                caseStopService.passCaseStopRecord(stopCollectionRecord, userModel);
                Long contId = stopCollectionRecord.getContId();
                // 获取个人联系人
                Optional.ofNullable(caseStopService.getPersonalContacts(contId, stopCollectionRecord.getCaseNumber()))
                        .ifPresent(personalContactList -> {
                                    personalContactList.forEach(personalContact -> {
                                        personalContact.setPausePhoneDueDate(stopCollectionRecord.getStopEndDate());
                                    });
                                    // 修改个人联系人停催记录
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
            // 拒绝修改停催记录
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
        // assemble
        return super.assemblePendingMsg(caseApplyRecord, this.getNoticeMsgName(caseApplyRecord.getApplyCategory()));
    }

    /**
     * assemble
     *
     * @param stopCollectionRecord stopCollectionRecord
     * @param stopCollection       stopCollection
     */
    private void assembleStopCollection(StopCollectionRecord stopCollectionRecord, StopCollection stopCollection) {
        stopCollection.setStopEndDate(stopCollectionRecord.getStopEndDate());
        stopCollection.setStopReason(stopCollectionRecord.getReason());
        stopCollection.setStopRemark(stopCollectionRecord.getRemark());
    }

    /**
     * 获取消息类型
     *
     * @param applyCategory applyCategory
     * @return NoticeMsgName
     */
    private NoticeMsgName getNoticeMsgName(ApplyCategory applyCategory) {
        return ApplyCategory.PHONE_CASE_STOP_MODIFY.equals(applyCategory) ?
                NoticeMsgName.PHONE_CASE_STOP_MODIFY : NoticeMsgName.PHONE_CASE_MEDIATE_MODIFY;
    }

}