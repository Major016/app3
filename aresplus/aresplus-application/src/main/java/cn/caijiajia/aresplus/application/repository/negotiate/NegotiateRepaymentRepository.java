package cn.caijiajia.aresplus.application.repository.negotiate;

import cn.caijiajia.aresplus.dto.enums.FileCategoryEnum;
import cn.caijiajia.aresplus.dto.enums.negotiate.NegotiateRepaymentApprovalStatus;
import cn.caijiajia.aresplus.dto.enums.negotiate.NegotiateRepaymentStatus;
import cn.caijiajia.aresplus.dto.enums.negotiate.UserScene;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCollectionFileInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNegotiateRepaymentAuditMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNegotiateRepaymentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcNegotiateRepaymentPlanMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCollectionFileInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepayment;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepaymentAudit;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepaymentPlan;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * NegotiateRepaymentRepository
 *
 * @author shijianpeng
 */
@Slf4j
@Repository
public class NegotiateRepaymentRepository {
    @Resource
    private PlcNegotiateRepaymentMapper plcNegotiateRepaymentMapper;
    @Resource
    private PlcNegotiateRepaymentPlanMapper plcNegotiateRepaymentPlanMapper;
    @Resource
    private PlcNegotiateRepaymentAuditMapper plcNegotiateRepaymentAuditMapper;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;

    /**
     * 保存协商还款申请
     *
     * @param plcNegotiateRepayment         协商还款申请
     * @param plcNegotiateRepaymentPlanList 协商还款分期
     * @param fileIdList                    文件Id
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveNegotiateRepayment(PlcNegotiateRepayment plcNegotiateRepayment,
                                       List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList,
                                       List<Long> fileIdList) {
        String negotiateNo = plcNegotiateRepayment.getNegotiateNo();
        plcNegotiateRepaymentMapper.save(plcNegotiateRepayment);
        Long negotiateRepaymentId = plcNegotiateRepayment.getId();
        log.info("negotiateNo:{},negotiateRepaymentId:{}", negotiateNo, negotiateRepaymentId);
        plcNegotiateRepaymentPlanMapper.saveAllByHints(plcNegotiateRepaymentPlanList, new Hints<>().ignoreNullValue(true));
        if (CollectionUtils.isEmpty(fileIdList)) {
            return;
        }
        int row = this.linkFile2NegotiateRepayment(fileIdList, negotiateRepaymentId);
        log.info("negotiateNo:{},link file row:{}", negotiateNo, row);
    }

    /**
     * 保存协商还款申请
     *
     * @param plcNegotiateRepayment         协商还款申请
     * @param plcNegotiateRepaymentPlanList 协商还款分期
     * @param plcNegotiateRepaymentAudit    协商还款审批
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveNegotiateRepayment(PlcNegotiateRepayment plcNegotiateRepayment,
                                       List<PlcNegotiateRepaymentPlan> plcNegotiateRepaymentPlanList,
                                       PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit) {
        plcNegotiateRepaymentMapper.saveByHints(plcNegotiateRepayment, new Hints<>().ignoreNullValue(true));
        plcNegotiateRepaymentPlanMapper.saveAllByHints(plcNegotiateRepaymentPlanList, new Hints<>().ignoreNullValue(true));
        plcNegotiateRepaymentAuditMapper.saveByHints(plcNegotiateRepaymentAudit, new Hints<>().ignoreNullValue(true));
        log.debug("save suc,negotiateNo:{}", plcNegotiateRepayment.getNegotiateNo());
    }

    /**
     * 保存协商还款申请-审批
     *
     * @param negotiateNo    协商还款编号
     * @param userScene      场景
     * @param approvalNo     审批号
     * @param approvalStatus 审批状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveWhenAresApprovalAudit(String negotiateNo, UserScene userScene, String approvalNo, String approvalStatus) {
        // 更新协商还款状态
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.INIT.getCode());
        PlcNegotiateRepayment plcNegotiateRepayment = new PlcNegotiateRepayment();
        plcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.ARES_APPLY.getCode());
        int row = plcNegotiateRepaymentMapper.updateByHints(plcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},plcNegotiateRepayment row:{}", negotiateNo, row);
        // 保存协商还款审批信息
        PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = new PlcNegotiateRepaymentAudit();
        plcNegotiateRepaymentAudit.setNegotiateNo(negotiateNo);
        plcNegotiateRepaymentAudit.setUserScene(userScene.getCode());
        plcNegotiateRepaymentAudit.setApprovalNo(approvalNo);
        if (StringUtils.isNotBlank(approvalStatus)) {
            plcNegotiateRepaymentAudit.setApprovalStatus(approvalStatus);
        }
        row = plcNegotiateRepaymentAuditMapper.saveByHints(plcNegotiateRepaymentAudit, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},audit row:{}", negotiateNo, row);
    }

    /**
     * 保存协商还款申请-Bpm审批
     *
     * @param negotiateNo 协商还款编号
     * @param userScene   场景
     * @param bpmNo       bpmNo
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveWhenBpmAudit(String negotiateNo, UserScene userScene, String bpmNo) {
        // 更新协商还款状态
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.INIT.getCode());
        PlcNegotiateRepayment plcNegotiateRepayment = new PlcNegotiateRepayment();
        plcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.BPM.getCode());
        int row = plcNegotiateRepaymentMapper.updateByHints(plcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},plcNegotiateRepayment row:{}", negotiateNo, row);
        // 保存协商还款审批信息
        PlcNegotiateRepaymentAudit negotiateRepaymentAudit = new PlcNegotiateRepaymentAudit();
        negotiateRepaymentAudit.setNegotiateNo(negotiateNo);
        negotiateRepaymentAudit.setUserScene(userScene.getCode());
        negotiateRepaymentAudit.setBpmNo(bpmNo);
        row = plcNegotiateRepaymentAuditMapper.saveByHints(negotiateRepaymentAudit, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},audit row:{}", negotiateNo, row);
    }

    /**
     * 更新审批状态
     *
     * @param negotiateNo             协商还款编号
     * @param negotiateStatus         协商还款状态
     * @param negotiateApprovalStatus 协商还款审批状态
     * @param failReason              失败原因
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateApprovalStatus(String negotiateNo, String negotiateStatus, String negotiateApprovalStatus, String failReason) {
        // 更新协商还款状态
        Condition<PlcNegotiateRepayment> plcNegotiateRepaymentCondition = new Condition<>(PlcNegotiateRepayment.class);
        plcNegotiateRepaymentCondition.and()
                .andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.ARES_APPLY.getCode());
        PlcNegotiateRepayment plcNegotiateRepayment = new PlcNegotiateRepayment();
        plcNegotiateRepayment.setStatus(negotiateStatus);
        if (StringUtils.isNotBlank(failReason)) {
            plcNegotiateRepayment.setFailReason(failReason);
        }
        int row = plcNegotiateRepaymentMapper.updateByHints(plcNegotiateRepayment, plcNegotiateRepaymentCondition, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},plcNegotiateRepayment row:{}", negotiateNo, row);
        // 更新协商还款审批状态
        Condition<PlcNegotiateRepaymentAudit> plcNegotiateRepaymentAuditCondition = new Condition<>(PlcNegotiateRepaymentAudit.class);
        plcNegotiateRepaymentAuditCondition.and()
                .andEqual(PlcNegotiateRepaymentAudit::getNegotiateNo, negotiateNo);
        PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = new PlcNegotiateRepaymentAudit();
        plcNegotiateRepaymentAudit.setApprovalStatus(negotiateApprovalStatus);
        row = plcNegotiateRepaymentAuditMapper.updateByHints(plcNegotiateRepaymentAudit, plcNegotiateRepaymentAuditCondition, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},audit row:{}", negotiateNo, row);
    }

    /**
     * 更新Bpm审批状态
     *
     * @param negotiateNo             协商还款编号
     * @param negotiateStatus         协商还款状态
     * @param negotiateApprovalStatus 协商还款审批状态
     * @param failReason              失败原因
     * @return int row
     */
    @Transactional(rollbackFor = Exception.class)
    public int updateBpmStatus(String negotiateNo, String negotiateStatus, String negotiateApprovalStatus, String failReason) {
        // 更新协商还款状态
        Condition<PlcNegotiateRepayment> plcNegotiateRepaymentCondition = new Condition<>(PlcNegotiateRepayment.class);
        plcNegotiateRepaymentCondition.and()
                .andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.BPM.getCode());
        PlcNegotiateRepayment plcNegotiateRepayment = new PlcNegotiateRepayment();
        plcNegotiateRepayment.setStatus(negotiateStatus);
        if (StringUtils.isNotBlank(failReason)) {
            plcNegotiateRepayment.setFailReason(failReason);
        }
        int row = plcNegotiateRepaymentMapper.updateByHints(plcNegotiateRepayment, plcNegotiateRepaymentCondition, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},plcNegotiateRepayment row:{}", negotiateNo, row);
        // 更新协商还款审批状态
        Condition<PlcNegotiateRepaymentAudit> plcNegotiateRepaymentAuditCondition = new Condition<>(PlcNegotiateRepaymentAudit.class);
        plcNegotiateRepaymentAuditCondition.and()
                .andEqual(PlcNegotiateRepaymentAudit::getNegotiateNo, negotiateNo);
        PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = new PlcNegotiateRepaymentAudit();
        plcNegotiateRepaymentAudit.setBpmStatus(negotiateApprovalStatus);
        int auditRow = plcNegotiateRepaymentAuditMapper.updateByHints(plcNegotiateRepaymentAudit, plcNegotiateRepaymentAuditCondition, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},audit row:{}", negotiateNo, auditRow);
        return row;
    }

    /**
     * 更新Bpm信息
     *
     * @param negotiateNo 协商还款编号
     * @param bpmNo       BpmNo
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateBpmNoWhenApprovalSuccess(String negotiateNo, String bpmNo) {
        // 更新协商还款状态
        Condition<PlcNegotiateRepayment> plcNegotiateRepaymentCondition = new Condition<>(PlcNegotiateRepayment.class);
        plcNegotiateRepaymentCondition.and()
                .andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepayment::getStatus, NegotiateRepaymentStatus.ARES_APPLY.getCode());
        PlcNegotiateRepayment plcNegotiateRepayment = new PlcNegotiateRepayment();
        plcNegotiateRepayment.setStatus(NegotiateRepaymentStatus.BPM.getCode());
        int row = plcNegotiateRepaymentMapper.updateByHints(plcNegotiateRepayment, plcNegotiateRepaymentCondition, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},plcNegotiateRepayment row:{}", negotiateNo, row);
        // 更新协商还款审批状态
        Condition<PlcNegotiateRepaymentAudit> plcNegotiateRepaymentAuditCondition = new Condition<>(PlcNegotiateRepaymentAudit.class);
        plcNegotiateRepaymentAuditCondition.and()
                .andEqual(PlcNegotiateRepaymentAudit::getNegotiateNo, negotiateNo);
        PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = new PlcNegotiateRepaymentAudit();
        plcNegotiateRepaymentAudit.setApprovalStatus(NegotiateRepaymentApprovalStatus.SUCCESS.getCode());
        plcNegotiateRepaymentAudit.setBpmNo(bpmNo);
        row = plcNegotiateRepaymentAuditMapper.updateByHints(plcNegotiateRepaymentAudit, plcNegotiateRepaymentAuditCondition, new Hints<>().ignoreNullValue(true));
        log.info("negotiateNo:{},audit row:{}", negotiateNo, row);
    }

    /**
     * updateNegotiateRepaymentStatus
     *
     * @param id           id
     * @param sourceStatus sourceStatus
     * @param targetStatus targetStatus
     * @return int
     */
    public int updateNegotiateRepaymentStatus(Long id, String sourceStatus, String targetStatus) {
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getId, id)
                .andEqual(PlcNegotiateRepayment::getStatus, sourceStatus);
        PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
        updatePlcNegotiateRepayment.setStatus(targetStatus);
        return plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 更新协商还款状态
     *
     * @param negotiateNo  协商还款编号
     * @param sourceStatus 源状态
     * @param targetStatus 目标状态
     * @return int
     */
    public int updateNegotiateRepaymentStatus(String negotiateNo, String sourceStatus, String targetStatus) {
        // 条件
        Condition<PlcNegotiateRepayment> condition = new Condition<>(PlcNegotiateRepayment.class);
        condition.and().andEqual(PlcNegotiateRepayment::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepayment::getStatus, sourceStatus);
        // 更新
        PlcNegotiateRepayment updatePlcNegotiateRepayment = new PlcNegotiateRepayment();
        updatePlcNegotiateRepayment.setStatus(targetStatus);
        return plcNegotiateRepaymentMapper.updateByHints(updatePlcNegotiateRepayment, condition, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 更新协商还款明细状态
     *
     * @param negotiateNo  协商还款编号
     * @param sourceStatus 源状态
     * @param targetStatus 目标状态
     * @return int
     */
    public int updateNegotiateRepaymentPlanStatus(String negotiateNo, String sourceStatus, String targetStatus) {
        // 条件
        Condition<PlcNegotiateRepaymentPlan> condition = new Condition<>(PlcNegotiateRepaymentPlan.class);
        condition.and().andEqual(PlcNegotiateRepaymentPlan::getNegotiateNo, negotiateNo)
                .andEqual(PlcNegotiateRepaymentPlan::getStatus, sourceStatus);
        // 更新
        PlcNegotiateRepaymentPlan updatePlcNegotiateRepaymentPlan = new PlcNegotiateRepaymentPlan();
        updatePlcNegotiateRepaymentPlan.setStatus(targetStatus);
        return plcNegotiateRepaymentPlanMapper.updateByHints(updatePlcNegotiateRepaymentPlan, condition, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 更新协商还款状态
     *
     * @param negotiateNo    协商还款编号
     * @param approvalStatus 审批状态
     * @return int
     */
    public int updateNegotiateRepaymentAuditStatus(String negotiateNo, String approvalStatus) {
        // 条件
        Condition<PlcNegotiateRepaymentAudit> plcNegotiateRepaymentAuditCondition = new Condition<>(PlcNegotiateRepaymentAudit.class);
        plcNegotiateRepaymentAuditCondition.and()
                .andEqual(PlcNegotiateRepaymentAudit::getNegotiateNo, negotiateNo);
        // 更新
        PlcNegotiateRepaymentAudit plcNegotiateRepaymentAudit = new PlcNegotiateRepaymentAudit();
        plcNegotiateRepaymentAudit.setApprovalStatus(approvalStatus);
        return plcNegotiateRepaymentAuditMapper.updateByHints(plcNegotiateRepaymentAudit, plcNegotiateRepaymentAuditCondition, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 关联附件
     *
     * @param fileIdList           文件Id
     * @param negotiateRepaymentId 协商还款Id
     * @return int
     */
    private int linkFile2NegotiateRepayment(List<Long> fileIdList, Long negotiateRepaymentId) {
        Condition<PlcCollectionFileInfo> condition = new Condition<>(PlcCollectionFileInfo.class);
        condition.and().andIn(PlcCollectionFileInfo::getId, fileIdList)
                .andEqual(PlcCollectionFileInfo::getCategory, FileCategoryEnum.NEGOTIATE_REPAYMENT.getCode())
                .andIsNull(PlcCollectionFileInfo::getUnionId);
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        plcCollectionFileInfo.setUnionId(negotiateRepaymentId);
        return plcCollectionFileInfoMapper.updateByHints(plcCollectionFileInfo, condition, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 根据客户号和状态查询
     *
     * @param caseNumber 客户号
     * @return PlcNegotiateRepayment
     */
    public PlcNegotiateRepayment getByCaseNumberAndStatus(String caseNumber, List<String> statusList) {
        return plcNegotiateRepaymentMapper.selectByCaseNumberAndStatus(caseNumber, statusList);
    }

    /**
     * 从源状态更新为目标状态
     *
     * @param negotiateNo    协商还款编号
     * @param sourceStatus   源状态
     * @param targetStatus   目标状态
     * @param approvalStatus 审批状态
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateStatusByNegotiateNo(String negotiateNo, String sourceStatus, String targetStatus, String approvalStatus) {
        // 协商还款
        int row = this.updateNegotiateRepaymentStatus(negotiateNo, sourceStatus, targetStatus);
        if (row == 0) {
            log.info("status change,negotiateNo:{},sourceStatus:{},targetStatus:{}", negotiateNo, sourceStatus, targetStatus);
            return;
        }
        // 协商还款明细
        row = this.updateNegotiateRepaymentPlanStatus(negotiateNo, sourceStatus, targetStatus);
        log.debug("status change,negotiateNo:{},sourceStatus:{},targetStatus:{},row:{}", negotiateNo, sourceStatus, targetStatus, row);
        // 协商还款审批
        row = this.updateNegotiateRepaymentAuditStatus(negotiateNo, approvalStatus);
        log.debug("approval status change,negotiateNo:{},approvalStatus:{},row:{}", negotiateNo, approvalStatus, row);
    }

}
