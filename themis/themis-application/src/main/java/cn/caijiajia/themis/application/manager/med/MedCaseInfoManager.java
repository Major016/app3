package cn.caijiajia.themis.application.manager.med;

import cn.caijiajia.aresplus.dto.req.med.MedCaseLeaveUpdateReq;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.enums.ApplyStatus;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.med.approval.MedCaseLeaveApprovalBO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedLeaveRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 调解案件
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MedCaseInfoManager {
    @Resource
    private MedCaseInfoDAO medCaseInfoDAO;
    @Resource
    private MedLeaveRecordDAO medLeaveRecordDAO;
    @Resource
    private MedCaseTurnRecordManager medCaseTurnRecordManager;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;

    /**
     * 调解案件留案
     *
     * @param medCaseInfo       调解案件
     * @param medCaseTurnRecord 流水
     * @param medLeaveDate      留案日期
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void caseLeave(MedCaseInfo medCaseInfo,
                          MedCaseTurnRecord medCaseTurnRecord,
                          Date medLeaveDate) {
        // 案件更新条件
        MedCaseInfoExample updateMedCaseInfoExample = new MedCaseInfoExample();
        updateMedCaseInfoExample.createCriteria().andIdEqualTo(medCaseInfo.getId());
        // 更新案件
        MedCaseInfo updateMedCaseInfo = new MedCaseInfo();
        updateMedCaseInfo.setMedExpiryDate(medLeaveDate);
        int row = medCaseInfoDAO.updateByExampleSelective(updateMedCaseInfo, updateMedCaseInfoExample);
        // 是否更新成功
        if (row == 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件不存在！");
        }
        // 插入流水
        medCaseTurnRecordManager.insertCaseTurnRecord(medCaseTurnRecord);
        // 同步更新到作业系统
        String medNo = medCaseInfo.getMedNo();
        MedCaseLeaveUpdateReq medCaseLeaveUpdateReq = new MedCaseLeaveUpdateReq();
        medCaseLeaveUpdateReq.setMedNoList(Collections.singletonList(medNo));
        medCaseLeaveUpdateReq.setMedLeaveDate(medLeaveDate);
        caseInfoFeignClient.medCaseLeaveUpdate(medCaseLeaveUpdateReq);
        log.info("leave case pass,row:{}", row);
    }

    /**
     * 调解案件留案审批通过后
     *
     * @param leaveRecordIdList     留案记录id
     * @param medNoList             调解案号
     * @param medSerialList         调解流水号
     * @param medCaseTurnRecordList 流水
     * @param medLeaveDate          留案日期
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void caseLeaveWhenApprovalPass(List<Long> leaveRecordIdList,
                                          List<String> medNoList,
                                          List<String> medSerialList,
                                          List<MedCaseTurnRecord> medCaseTurnRecordList,
                                          Date medLeaveDate) {
        // 案件更新条件
        MedCaseInfoExample updateMedCaseInfoExample = new MedCaseInfoExample();
        updateMedCaseInfoExample.createCriteria().andMedSerialIn(medSerialList);
        // 更新案件
        MedCaseInfo updateMedCaseInfo = new MedCaseInfo();
        updateMedCaseInfo.setMedExpiryDate(medLeaveDate);
        int row = medCaseInfoDAO.updateByExampleSelective(updateMedCaseInfo, updateMedCaseInfoExample);
        // 是否更新成功
        if (row != medSerialList.size()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件不存在！");
        }
        // 更新留案记录
        row = this.updateMedLeaveRecord(leaveRecordIdList, ApplyStatus.PROCESSING.getCode(), ApplyStatus.PASS.getCode());
        // 是否更新成功
        if (row != leaveRecordIdList.size()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "留案记录状态非审批中！");
        }
        // 批量插入流水
        medCaseTurnRecordManager.batchInsertCaseTurnRecord(medCaseTurnRecordList);
        // 同步更新到作业系统
        MedCaseLeaveUpdateReq medCaseLeaveUpdateReq = new MedCaseLeaveUpdateReq();
        medCaseLeaveUpdateReq.setMedNoList(medNoList);
        medCaseLeaveUpdateReq.setMedLeaveDate(medLeaveDate);
        caseInfoFeignClient.medCaseLeaveUpdate(medCaseLeaveUpdateReq);
    }

    /**
     * 调解案件留案审批拒绝
     *
     * @param approvalNo 审批号
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void caseLeaveWhenApprovalReject(String approvalNo, MedCaseLeaveApprovalBO medCaseLeaveApprovalBO) {
        // 更新
        int row = this.updateMedLeaveRecord(approvalNo, ApplyStatus.PROCESSING.getCode(), ApplyStatus.REJECT.getCode());
        // 审批中的案件数量是否等于留案审批更新成功记录
        int caseCount = medCaseLeaveApprovalBO.getCaseCount();
        if (row != caseCount) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "留案记录状态非审批中！");
        }
        log.info("leave case reject,approvalNo:{},before:{},after:{}", approvalNo, caseCount, row);
    }

    /**
     * 插入案件留案记录
     *
     * @param medLeaveRecordList 调解案件留案记录
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void addCaseLeaveRecord(List<MedLeaveRecord> medLeaveRecordList) {
        medLeaveRecordDAO.batchInsertSelective(medLeaveRecordList);
    }

    /**
     * 更新案件留案记录状态
     *
     * @param leaveRecordIdList 留案记录Id
     * @param sourceStatus      源状态
     * @param targetStatus      目标状态
     * @param updatedBy         更新人
     * @return int
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public int updateMedLeaveRecord(List<Long> leaveRecordIdList, String sourceStatus, String targetStatus, String updatedBy) {
        // 更新案件
        MedLeaveRecord updateMedLeaveRecord = new MedLeaveRecord();
        updateMedLeaveRecord.setStatus(targetStatus);
        updateMedLeaveRecord.setUpdatedBy(updatedBy);
        // 条件
        MedLeaveRecordExample updateMedLeaveRecordExample = new MedLeaveRecordExample();
        updateMedLeaveRecordExample.createCriteria()
                .andIdIn(leaveRecordIdList)
                .andStatusEqualTo(sourceStatus);
        int row = medLeaveRecordDAO.updateByExampleSelective(updateMedLeaveRecord, updateMedLeaveRecordExample);
        if (row != leaveRecordIdList.size()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "留案记录更新失败！");
        }
        return row;
    }

    /**
     * 更新案件留案记录状态
     *
     * @param leaveRecordIdList 留案记录Id
     * @param sourceStatus      源状态
     * @param targetStatus      目标状态
     * @return int
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public int updateMedLeaveRecord(List<Long> leaveRecordIdList, String sourceStatus, String targetStatus) {
        // 更新案件
        MedLeaveRecord updateMedLeaveRecord = new MedLeaveRecord();
        updateMedLeaveRecord.setStatus(targetStatus);
        // 条件
        MedLeaveRecordExample updateMedLeaveRecordExample = new MedLeaveRecordExample();
        updateMedLeaveRecordExample.createCriteria()
                .andIdIn(leaveRecordIdList)
                .andStatusEqualTo(sourceStatus);
        int row = medLeaveRecordDAO.updateByExampleSelective(updateMedLeaveRecord, updateMedLeaveRecordExample);
        if (row != leaveRecordIdList.size()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "留案记录更新失败！");
        }
        return row;
    }

    /**
     * 更新案件留案记录状态
     *
     * @param approvalNo   审批号
     * @param sourceStatus 源状态
     * @param targetStatus 目标状态
     * @return int
     */
    private int updateMedLeaveRecord(String approvalNo, String sourceStatus, String targetStatus) {
        // 更新案件
        MedLeaveRecord updateMedLeaveRecord = new MedLeaveRecord();
        updateMedLeaveRecord.setStatus(targetStatus);
        // 条件
        MedLeaveRecordExample updateMedLeaveRecordExample = new MedLeaveRecordExample();
        updateMedLeaveRecordExample.createCriteria()
                .andApprovalNoEqualTo(approvalNo)
                .andStatusEqualTo(sourceStatus);
        return medLeaveRecordDAO.updateByExampleSelective(updateMedLeaveRecord, updateMedLeaveRecordExample);
    }

}