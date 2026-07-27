package cn.caijiajia.themis.application.manager.asset;

import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.domain.asset.approval.AssetBatchPacketBO;
import cn.caijiajia.themis.domain.bpm.BpmCallBackBO;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.AssetBatchStatus;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.domain.enums.FileUploadLinkType;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 资处批次
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class AssetBatchManager {
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private AssetRepayInfoDAO assetRepayInfoDAO;
    @Resource
    private AssetEvidenceInfoDAO assetEvidenceInfoDAO;
    @Resource
    private FileUploadInfoDAO fileUploadInfoDAO;

    /**
     * 资处批次封包审批发起成功后，更新数据
     *
     * @param assetBatchInfo 批次信息
     * @param applyNo        审批号
     * @param sysUserBO      操作人
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchPacketAfterApply(AssetBatchInfo assetBatchInfo, String applyNo, SysUserBO sysUserBO) {
        String batchNo = assetBatchInfo.getBatchNo();
        String realName = sysUserBO.getRealName();
        // 更新批次
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        // 封包审批中
        updateAssetBatchInfo.setBatchStatus(AssetBatchStatus.PACKET_APPLYING.getCode());
        updateAssetBatchInfo.setUpdatedBy(realName);
        updateAssetBatchInfo.setApplyNo(applyNo);
        // 条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria().andIdEqualTo(assetBatchInfo.getId())
                // 待封包
                .andBatchStatusEqualTo(AssetBatchStatus.WAIT_PACKET.getCode());
        int row = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, assetBatchInfoExample);
        if (row == 0) {
            // 更新失败
            throw new CjjClientException(ResponseCode.ASSET_BATCH_PACKET_STATUS_ERROR.getCode(), ResponseCode.ASSET_BATCH_PACKET_STATUS_ERROR.getMsg());
        }
        // 更新案件
        AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
        // 封包审批中
        updateAssetCaseInfo.setCaseStatus(AssetCaseStatus.PACKET_APPLYING.getCode());
        updateAssetCaseInfo.setUpdatedBy(realName);
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 待封包
                .andCaseStatusEqualTo(AssetBatchStatus.WAIT_PACKET.getCode());
        row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
        if (row == 0) {
            // 更新失败
            log.error("batch packet apply update case fail,batchNo:{}", batchNo);
            return;
        }
        // 更新成功
        log.info("batch packet apply suc,batchNo:{},applyNo:{},case size:{}", batchNo, applyNo, row);
    }

    /**
     * 资处批次封包审批回调-成功
     *
     * @param assetBatchInfo     批次
     * @param assetBatchPacketBO 审批内容
     * @param approvalDetailResp 审批详情
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchPacketAfterApplyPass(AssetBatchInfo assetBatchInfo, AssetBatchPacketBO assetBatchPacketBO, ApprovalDetailResp approvalDetailResp) {
        // 批次号
        String batchNo = assetBatchPacketBO.getBatchNo();
        // 操作人
        String operator = approvalDetailResp.getApplyRealName();
        // 审批描述
        String applyDescription = approvalDetailResp.getApplyDescription();
        // 更新批次
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        // 已封包
        updateAssetBatchInfo.setBatchStatus(AssetBatchStatus.PACKET.getCode());
        // 备注
        String remark = assetBatchInfo.getRemark();
        List<String> remarkList = JsonUtil.readValue(remark, new TypeReference<List<String>>() {
        });
        remarkList = remarkList == null ? new ArrayList<>() : remarkList;
        remarkList.add("封包:" + applyDescription);
        remark = JsonUtil.writeValueAsString(remarkList);
        updateAssetBatchInfo.setRemark(StringConvertUtil.cutShort(remark, Constants.REMARK_MAX_LENGTH));
        // 打包时间
        updateAssetBatchInfo.setPacketTime(new Date());
        updateAssetBatchInfo.setUpdatedBy(operator);
        // 条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 封包审批中
                .andBatchStatusEqualTo(AssetBatchStatus.PACKET_APPLYING.getCode());
        int row = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, assetBatchInfoExample);
        if (row == 0) {
            log.error("batch packet pass,update batch fail,batchNo:{}", batchNo);
            return;
        }
        // 更新案件
        AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
        // 已封包
        updateAssetCaseInfo.setCaseStatus(AssetCaseStatus.PACKET.getCode());
        updateAssetCaseInfo.setPacketTime(new Date());
        updateAssetCaseInfo.setUpdatedBy(operator);
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 封包审批中
                .andCaseStatusEqualTo(AssetBatchStatus.PACKET_APPLYING.getCode());
        row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
        if (row == 0) {
            // 更新失败
            log.error("batch packet pass,update case fail,batchNo:{}", batchNo);
            return;
        }
        // 更新成功
        log.info("batch packet pass,batchNo:{},case size:{}", batchNo, row);
    }

    /**
     * 资处批次封包审批回调-拒绝
     *
     * @param batchNo  批次号
     * @param operator 操作人
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchPacketAfterApplyReject(String batchNo, String operator) {
        // 更新批次
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        // 待封包
        updateAssetBatchInfo.setBatchStatus(AssetBatchStatus.WAIT_PACKET.getCode());
        updateAssetBatchInfo.setUpdatedBy(operator);
        // 条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 封包审批中
                .andBatchStatusEqualTo(AssetBatchStatus.PACKET_APPLYING.getCode());
        int row = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, assetBatchInfoExample);
        if (row == 0) {
            // 更新失败
            log.error("batch packet reject,update batch fail,batchNo:{}", batchNo);
            return;
        }
        // 更新案件
        AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
        // 待封包
        updateAssetCaseInfo.setCaseStatus(AssetCaseStatus.WAIT_PACKET.getCode());
        updateAssetCaseInfo.setUpdatedBy(operator);
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 封包审批中
                .andCaseStatusEqualTo(AssetBatchStatus.PACKET_APPLYING.getCode());
        row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
        if (row == 0) {
            // 更新失败
            log.error("batch packet reject,update case fail,batchNo:{}", batchNo);
            return;
        }
        // 更新成功
        log.info("batch packet reject,batchNo:{},case size:{}", batchNo, row);
    }

    /**
     * 资处批次出让Bpm发起成功后，更新数据
     *
     * @param assetBatchInfo 批次信息
     * @param fileId         附件Id
     * @param bpmNo          bpmNo
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchSoldAfterApply(AssetBatchInfo assetBatchInfo, Long fileId, String bpmNo) {
        // 批次id
        Long batchId = assetBatchInfo.getId();
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 获取操作人
        String realName = UserContext.checkAndGet().getRealName();
        // 更新文件
        FileUploadInfo updateFileUploadInfo = new FileUploadInfo();
        updateFileUploadInfo.setLinkId(batchId);
        // 附件类型：批次出让
        updateFileUploadInfo.setLinkType(FileUploadLinkType.ASSET_BATCH_SOLD_APPLY.getCode());
        // 条件
        FileUploadInfoExample fileUploadInfoExample = new FileUploadInfoExample();
        fileUploadInfoExample.createCriteria()
                .andIdEqualTo(fileId);
        int row = fileUploadInfoDAO.updateByExampleSelective(updateFileUploadInfo, fileUploadInfoExample);
        if (row == 0) {
            // 更新失败
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        // 更新批次
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        // 出让审批中
        updateAssetBatchInfo.setBatchStatus(AssetBatchStatus.SOLD_APPLYING.getCode());
        // bpmNo
        updateAssetBatchInfo.setBpmNo(bpmNo);
        // 更新人
        updateAssetBatchInfo.setUpdatedBy(realName);
        // 条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria()
                .andIdEqualTo(batchId)
                .andBatchStatusEqualTo(AssetBatchStatus.PACKET.getCode());
        row = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, assetBatchInfoExample);
        if (row == 0) {
            // 更新失败
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        // 更新案件
        AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
        // 出让审批中
        updateAssetCaseInfo.setCaseStatus(AssetCaseStatus.SOLD_APPLYING.getCode());
        updateAssetCaseInfo.setUpdatedBy(realName);
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCaseStatusEqualTo(AssetBatchStatus.PACKET.getCode());
        row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
        if (row == 0) {
            // 更新失败
            log.error("batch sold apply update case fail,batchNo:{}", batchNo);
            return;
        }
        // 更新成功
        log.info("batch sold apply suc,batchNo:{},fileId:{},bpmNo:{},case size:{}", batchNo, fileId, bpmNo, row);
    }

    /**
     * 资处批次出让Bpm审批回调-成功
     *
     * @param assetBatchInfo 批次
     * @param bpmCallBackBO  bpmCallBackBO
     * @return boolean
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public boolean batchSoldAfterApplyPass(AssetBatchInfo assetBatchInfo, BpmCallBackBO bpmCallBackBO) {
        // 批次号
        String batchNo = assetBatchInfo.getBatchNo();
        // 备注
        String remark = assetBatchInfo.getRemark();
        // bpmNo
        String bpmNo = bpmCallBackBO.getOrderNo();
        // 获取数据
        Map<String, String> dataParseMap = bpmCallBackBO.getDataParseMap();
        // 公司
        String companyCode = dataParseMap.get("companyCode");
        String companyShortName = dataParseMap.get("companyShortName");
        // 受让主体
        String assignedSubject = dataParseMap.get("assignedSubject");
        // 打款金额
        String paymentAmount = dataParseMap.get("paymentAmount");
        // 申请原因
        String applyReason = dataParseMap.get("applyReason");
        applyReason = applyReason == null ? StringUtils.EMPTY : applyReason;
        // 申请人
        String applyUser = dataParseMap.get("applyUser");
        Date now = new Date();
        // 更新批次
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        updateAssetBatchInfo.setCompanyCode(companyCode);
        updateAssetBatchInfo.setCompanyShortName(companyShortName);
        updateAssetBatchInfo.setAssignedSubject(assignedSubject);
        updateAssetBatchInfo.setSoldTime(now);
        updateAssetBatchInfo.setBatchStatus(AssetBatchStatus.TO_SEND_TRANSFER_MSG.getCode());
        // 备注
        List<String> remarkList = JsonUtil.readValue(remark, new TypeReference<List<String>>() {
        });
        remarkList = remarkList == null ? new ArrayList<>() : remarkList;
        remarkList.add("出让:" + applyReason);
        updateAssetBatchInfo.setRemark(JsonUtil.writeValueAsString(remarkList));
        updateAssetBatchInfo.setPaymentAmount(new BigDecimal(paymentAmount));
        updateAssetBatchInfo.setUpdatedBy(applyUser);
        // 条件
        AssetBatchInfoExample assetBatchInfoExample = new AssetBatchInfoExample();
        assetBatchInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andBatchStatusEqualTo(AssetBatchStatus.SOLD_APPLYING.getCode());
        int row = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, assetBatchInfoExample);
        if (row == 0) {
            // 更新失败
            log.error("batch sold pass,update batch error,bpmNo:{},batchNo:{}", bpmNo, batchNo);
            return false;
        }
        // 更新案件
        AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
        updateAssetCaseInfo.setCompanyCode(companyCode);
        updateAssetCaseInfo.setCompanyShortName(companyShortName);
        updateAssetCaseInfo.setCaseStatus(AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode());
        updateAssetCaseInfo.setSoldTime(now);
        updateAssetCaseInfo.setUpdatedBy(applyUser);
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCaseStatusEqualTo(AssetBatchStatus.SOLD_APPLYING.getCode());
        row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
        if (row == 0) {
            // 更新失败: 极端情况下，批次下可无符合条件的案件
            log.error("batch sold pass,update case fail,batchNo:{}", batchNo);
            return false;
        }
        // 更新案件成功
        log.info("batch sold pass,update case suc,batchNo:{},case size:{}", batchNo, row);
        // 更新证据材料
        row = assetEvidenceInfoDAO.updateCompanyCodeByBatchNo(companyCode, applyUser, batchNo, AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode());
        if (row == 0) {
            // 更新证据材料失败
            log.error("batch sold pass,update evidence fail,batchNo:{},case size:{}", batchNo, row);
        } else {
            // 更新证据材料成功
            log.info("batch sold pass,update evidence suc,batchNo:{},evidence size:{}", batchNo, row);
        }
        // 更新还款计划
        row = assetRepayInfoDAO.updateCompanyCodeByBatchNo(companyCode, applyUser, batchNo, AssetCaseStatus.TO_SEND_TRANSFER_MSG.getCode());
        if (row == 0) {
            // 更新还款计划失败
            log.error("batch sold pass,update repay fail,batchNo:{},case size:{}", batchNo, row);
        } else {
            // 更新还款计划成功
            log.info("batch sold pass,update repay suc,batchNo:{},repay size:{}", batchNo, row);
        }
        return true;
    }

    /**
     * 资处批次出让Bpm审批回调-拒绝
     *
     * @param batchNo  批次号
     * @param operator 操作人
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void batchSoldAfterApplyReject(String batchNo, String operator) {
        // 更新批次
        AssetBatchInfo updateAssetBatchInfo = new AssetBatchInfo();
        updateAssetBatchInfo.setBatchStatus(AssetBatchStatus.PACKET.getCode());
        updateAssetBatchInfo.setUpdatedBy(operator);
        // 条件
        AssetBatchInfoExample example = new AssetBatchInfoExample();
        example.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andBatchStatusEqualTo(AssetBatchStatus.SOLD_APPLYING.getCode());
        int row = assetBatchInfoDAO.updateByExampleSelective(updateAssetBatchInfo, example);
        if (row == 0) {
            log.error("batch sold reject,update batch fail,batchNo:{}", batchNo);
            return;
        }
        // 更新案件
        AssetCaseInfo updateAssetCaseInfo = new AssetCaseInfo();
        updateAssetCaseInfo.setCaseStatus(AssetCaseStatus.PACKET.getCode());
        updateAssetCaseInfo.setUpdatedBy(operator);
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCaseStatusEqualTo(AssetBatchStatus.SOLD_APPLYING.getCode());
        row = assetCaseInfoDAO.updateByExampleSelective(updateAssetCaseInfo, assetCaseInfoExample);
        if (row == 0) {
            log.error("batch sold reject,update case fail,batchNo:{}", batchNo);
            return;
        }
        log.info("batch sold reject,batchNo:{},case size:{}", batchNo, row);
    }

}
