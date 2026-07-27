package cn.caijiajia.themis.application.manager.law;

import cn.caijiajia.accountingoperation.common.constants.TagBatchDetailStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.accountingoperation.common.resp.tag.TagQueryResultResponse;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.job.context.BatchGenerationContext;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.LawBatchCountBO;
import cn.caijiajia.themis.domain.law.approval.LawBatchApprovalBO;
import cn.caijiajia.themis.domain.law.approval.LawCaseLeaveApprovalBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.LawCaseDistributeReq;
import cn.caijiajia.themis.dto.req.law.LawCaseRecycleReq;
import cn.caijiajia.themis.dto.resp.law.LawManualDistributeCountResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.LawBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * LawCaseInfoManager
 *
 * @author shijianpeng
 */
@Service
@Slf4j
public class LawCaseInfoManager {
    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    @Resource
    private LawCaseTurnManager lawCaseTurnManager;
    @Resource
    private Configs configs;

    /**
     * 合并新案件进入批次
     *
     * @param req              req
     * @param lawBatchInfo     批次
     * @param companyShortName 公司简称
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void mergeNewCaseInfoBatch(LawCaseDistributeReq req, LawBatchInfo lawBatchInfo, String companyShortName) {
        // 获取案件
        List<String> orderNos = req.getOrderNos();
        // 获取公司
        String companyCode = req.getCompanyCode();
        // 获取操作人
        SysUserBO sysUserBO = UserContext.get();
        // 获取操作人
        String realName = sysUserBO.getRealName();
        // 获取批次
        String batchNo = lawBatchInfo.getBatchNo();
        // 先更新案件
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setBatchNo(batchNo);
        updateLawCaseInfo.setCompanyCode(companyCode);
        updateLawCaseInfo.setCompanyShortName(companyShortName);
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.TO_BE_ENTRUST.getCode());
        updateLawCaseInfo.setUpdatedBy(realName);
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andOrderNoIn(orderNos)
                .andCaseStatusIn(LawCaseAuthManager.WAIT_LIST_CASE_STATUS);
        // 更新案件
        lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
        // 重新统计批次信息
        LawBatchCountBO lawBatchCountBO = lawCaseInfoDAO.countBatchByBatchNo(batchNo);
        // 在更新批次
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchInfo.getId());
        updateLawBatchInfo.setCustomerCount(lawBatchCountBO.getUidCount());
        updateLawBatchInfo.setCaseCount(lawBatchCountBO.getCaseCount());
        updateLawBatchInfo.setTotalUnpaidPrincipal(lawBatchCountBO.getLftRepPrcSum());
        updateLawBatchInfo.setUpdatedBy(realName);
        // 更新批次
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
    }

    /**
     * 生成批次
     *
     * @param req              req
     * @param resp             resp
     * @param batchNo          批次号
     * @param companyShortName 公司简称
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void generateBatch(LawCaseDistributeReq req, LawManualDistributeCountResp resp, String batchNo, String companyShortName) {
        // 获取案件
        List<String> orderNos = req.getOrderNos();
        // 获取公司
        String companyCode = req.getCompanyCode();
        // 获取操作人
        SysUserBO sysUserBO = UserContext.get();
        // 获取操作人
        String realName = sysUserBO.getRealName();
        // 获取批次
        String transferSubject = resp.getTransferSubject();
        // 获取案件笔数
        Long caseCount = Long.valueOf(resp.getCaseCount());
        // 获取客户数
        Long uidCount = Long.valueOf(resp.getUidCount());
        // 获取案件总额
        BigDecimal lftRepPrcSum = BigDecimal.valueOf(resp.getLftRepPrcSum());
        // 生成批次
        LawBatchInfo lawBatchInfo = new LawBatchInfo();
        lawBatchInfo.setBatchNo(batchNo);
        lawBatchInfo.setCompanyCode(companyCode);
        lawBatchInfo.setCompanyShortName(companyShortName);
        lawBatchInfo.setTransferSubject(transferSubject);
        lawBatchInfo.setCustomerCount(uidCount);
        lawBatchInfo.setCaseCount(caseCount);
        lawBatchInfo.setTotalUnpaidPrincipal(lftRepPrcSum);
        lawBatchInfo.setBatchStatus(LawBatchStatus.TO_BE_ENTRUST.getCode());
        lawBatchInfo.setCreatedBy(realName);
        lawBatchInfoDAO.insertSelective(lawBatchInfo);
        // 更新案件
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setBatchNo(batchNo);
        updateLawCaseInfo.setCompanyCode(companyCode);
        updateLawCaseInfo.setCompanyShortName(companyShortName);
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.TO_BE_ENTRUST.getCode());
        updateLawCaseInfo.setUpdatedBy(realName);
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andOrderNoIn(orderNos)
                .andCaseStatusIn(LawCaseAuthManager.WAIT_LIST_CASE_STATUS);
        lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
    }

    /**
     * 委外生成批次
     *
     * @param batchNo          批次号
     * @param companyCode      公司Code
     * @param companyShortName 公司简称
     * @param subMai           债权主体
     */
    public void generateBatch(String batchNo, String companyCode, String companyShortName, String subMai, BatchGenerationContext.BatchCustomInfo batchCustomInfo) {
        //判断是否为历史数据模式
        String dpBatchNo = Objects.nonNull(batchCustomInfo) ? batchCustomInfo.getDpBatchNo() : null;
        // 重新统计批次信息
        LawBatchCountBO lawBatchCountBO = lawCaseInfoDAO.countBatchByCompanyCodeAndSubMai(companyCode, subMai, LawCaseStatus.INIT.getCode(), dpBatchNo);
        // 生成批次
        LawBatchInfo lawBatchInfo = new LawBatchInfo();
        lawBatchInfo.setBatchNo(batchNo);
        lawBatchInfo.setCompanyCode(companyCode);
        lawBatchInfo.setCompanyShortName(companyShortName);
        lawBatchInfo.setTransferSubject(subMai);
        lawBatchInfo.setCustomerCount(lawBatchCountBO.getUidCount());
        lawBatchInfo.setCaseCount(lawBatchCountBO.getCaseCount());
        lawBatchInfo.setTotalUnpaidPrincipal(lawBatchCountBO.getLftRepPrcSum());
        lawBatchInfo.setBatchStatus(LawBatchStatus.TO_BE_ENTRUST.getCode());
        lawBatchInfo.setCreatedBy(Constants.SYSTEM);
        if(StringUtils.isNotEmpty(dpBatchNo)){
            lawBatchInfo.setBatchStatus(batchCustomInfo.getStatus());
            lawBatchInfo.setRemark(batchCustomInfo.getRemark());
            lawBatchInfo.setEntrustEndDate(batchCustomInfo.getEntrustEndDate());
            lawBatchInfo.setLawsuitMode(LawMode.DEBT_FOR_DEBT.getCode());
        }
        lawBatchInfoDAO.insertSelective(lawBatchInfo);
        // 更新案件
        List<Long> caseIdList = lawCaseInfoDAO.selectIdByCompanyCodeAndSubMai(companyCode, subMai, LawCaseStatus.INIT.getCode(), dpBatchNo);
        List<LawCaseInfo> lawCaseInfoList = caseIdList.stream()
                .map(caseId -> {
                    LawCaseInfo lawCaseInfo = new LawCaseInfo();
                    lawCaseInfo.setId(caseId);
                    lawCaseInfo.setBatchNo(batchNo);
                    lawCaseInfo.setCompanyShortName(companyShortName);
                    lawCaseInfo.setCaseStatus(LawCaseStatus.TO_BE_ENTRUST.getCode());
                    lawCaseInfo.setUpdatedBy(Constants.SYSTEM);
                    if(StringUtils.isNotEmpty(dpBatchNo)){
                        lawCaseInfo.setCaseStatus(batchCustomInfo.getStatus());
                        lawCaseInfo.setRemark(batchCustomInfo.getRemark());
                        lawCaseInfo.setEntrustEndDate(batchCustomInfo.getEntrustEndDate());
                    }
                    return lawCaseInfo;
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(lawCaseInfoList)) {
            Lists.partition(lawCaseInfoList, configs.getJobConfig().getSpiltSize())
                    .forEach(page -> lawCaseInfoDAO.batchUpdateSelective(page));
        }
    }

    /**
     * 批次委案-审批拒绝或者审批过期
     *
     * @param lawBatchInfo       lawBatchInfo
     * @param approvalDetailResp approvalDetailResp
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void batchEntrustWhenApprovalRejectOrOverdue(LawBatchInfo lawBatchInfo,
                                                        ApprovalDetailResp approvalDetailResp) {
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchInfo.getId());
        updateLawBatchInfo.setBatchStatus(LawBatchStatus.TO_BE_ENTRUST.name());
        updateLawBatchInfo.setUpdatedBy(approvalDetailResp.getApplyRealName());
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
    }

    /**
     * 批次委案-审批通过
     *
     * @param lawBatchInfo       lawBatchInfo
     * @param lawBatchApprovalBO lawBatchApprovalBO
     * @param approvalDetailResp approvalDetailResp
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void batchEntrustWhenApprovalPass(LawBatchInfo lawBatchInfo, LawBatchApprovalBO lawBatchApprovalBO,
                                             ApprovalDetailResp approvalDetailResp) {
        String applyRealName = approvalDetailResp.getApplyRealName();
        // 批次更新信息
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchInfo.getId());
        updateLawBatchInfo.setEntrustTime(lawBatchApprovalBO.getEntrustTime());
        updateLawBatchInfo.setEntrustEndDate(lawBatchApprovalBO.getEntrustEndDate());
        updateLawBatchInfo.setRemark(lawBatchApprovalBO.getRemark());
        updateLawBatchInfo.setLawsuitMode(lawBatchApprovalBO.getLawsuitMode());
        updateLawBatchInfo.setUpdatedBy(applyRealName);
        LawMode lawMode = LawMode.getByCode(lawBatchApprovalBO.getLawsuitMode());
        if (lawMode == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getMsg());
        }
        switch (lawMode) {
            case PROXY_ARB:
            case PROXY: {
                // 代理诉讼直接转为 "委案中"
                updateLawBatchInfo.setBatchStatus(LawBatchStatus.ENTRUSTED.getCode());
                break;
            }
            case DEBT_FOR_ARB:
            case DEBT_FOR_DEBT: {
                // 债转诉讼转为 "待发送债转短信"
                updateLawBatchInfo.setBatchStatus(LawBatchStatus.TO_SEND_TRANSFER_MSG.getCode());
                updateLawBatchInfo.setAssignedSubject(lawBatchApprovalBO.getAssignedSubject());
                break;
            }
            default:
                throw new CjjClientException(ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getCode(), ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getMsg());
        }
        // 更新批次状态
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
    }

    /**
     * 打标结果回调，进行委案
     *
     * @param lawBatchInfo       批次
     * @param tagDetails         打标结果
     * @param approvalDetailResp 审批信息
     * @param lawMode            业务模式
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void batchEntrustWhenCaseTagCallBack(LawBatchInfo lawBatchInfo,
                                                List<TagQueryResultResponse.TagDetail> tagDetails,
                                                ApprovalDetailResp approvalDetailResp,
                                                LawMode lawMode) {
        String batchNo = lawBatchInfo.getBatchNo();
        // 审批数据
        String data = approvalDetailResp.getData();
        LawBatchApprovalBO lawBatchApprovalBO = JsonUtil.readValue(data, new TypeReference<LawBatchApprovalBO>() {
        });
        if (lawBatchApprovalBO == null) {
            log.error("lawBatchApprovalBO is null,batchNo:{},data:{}", batchNo, data);
            return;
        }
        // 业务模式
        String caseStatus;
        switch (lawMode) {
            case PROXY_ARB:
            case PROXY: {
                // 代理诉讼: 委案中
                caseStatus = LawCaseStatus.ENTRUSTED.getCode();
                break;
            }
            case DEBT_FOR_ARB:
            case DEBT_FOR_DEBT: {
                // 债转诉讼: 待发送债转短信
                caseStatus = LawCaseStatus.TO_SEND_TRANSFER_MSG.getCode();
                break;
            }
            default:
                throw new CjjClientException(ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getCode(), ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getMsg());
        }
        String applyRealName = approvalDetailResp.getApplyRealName();
        // 打标成功更新数据
        List<String> orderNoTagSucList = this.updateCaseTagResult(TagTypeEnum.LITIGATION, tagDetails, applyRealName);
        // 打标成功:委案
        if (CollectionUtils.isEmpty(orderNoTagSucList)) {
            log.info("tag all fail after entrust tag,batchNo:{}", batchNo);
            return;
        }
        // 更新案件,案件范围为：批次下案件状态“待委案”
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andOrderNoIn(orderNoTagSucList)
                .andCaseStatusEqualTo(LawCaseStatus.TO_BE_ENTRUST.getCode());
        // 更新案件信息：状态，委案到期日
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setCaseStatus(caseStatus);
        updateLawCaseInfo.setEntrustEndDate(lawBatchApprovalBO.getEntrustEndDate());
        updateLawCaseInfo.setUpdatedBy(applyRealName);
        // 更新案件信息
        int row = lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
        if (row == 0) {
            log.warn("entrust case fail after entrust tag,batchNo:{},orderNoTagSucList:{}", batchNo, orderNoTagSucList);
            return;
        }
        log.info("entrust case suc after entrust tag,batchNo:{},total:{},update suc:{}", batchNo, orderNoTagSucList.size(), row);
        // 在案件的流水中生成一条动作为“打标成功”、“委案”的流水，案件范围为：批次下案件状态“待委案”
        lawCaseTurnManager.batchInsertEntrustAndTagCaseTurnRecordSync(batchNo, orderNoTagSucList, updateLawCaseInfo, applyRealName);
        log.info("insert entrust and tag case turn record suc after entrust tag,batchNo:{},orderNoTagSucList:{}", batchNo, orderNoTagSucList);
    }

    /**
     * 批次手动回收
     *
     * @param batchNo 批次号
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void batchManualRecycle(String batchNo) {
        SysUserBO sysUserBO = UserContext.get();
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 只有"待委案"才能发起回收操作
        if (!LawBatchStatus.TO_BE_ENTRUST.getCode().equals(lawBatchInfo.getBatchStatus())) {
            throw new CjjClientException(ResponseCode.BATCH_RECYCLE_STATUS_ERROR.getCode(), ResponseCode.BATCH_RECYCLE_STATUS_ERROR.getMsg());
        }
        String realName = sysUserBO.getRealName();
        // 更新批次状态为“已回收”
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchInfo.getId());
        updateLawBatchInfo.setUpdatedBy(realName);
        updateLawBatchInfo.setBatchStatus(LawBatchStatus.RECYCLE.getCode());
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
        // 更新批次中案件状态为“初始化”，同时清空案件批次号等信息，案件范围为：批次下案件状态“待委案”
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setBatchNo(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyCode(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyShortName(StringUtils.EMPTY);
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.INIT.getCode());
        updateLawCaseInfo.setCaseProgress(StringUtils.EMPTY);
        updateLawCaseInfo.setUpdatedBy(realName);
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCaseStatusEqualTo(LawCaseStatus.TO_BE_ENTRUST.getCode());
        lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
    }

    /**
     * 批次自动回收-代理诉讼
     *
     * @param lawBatchInfo 批次信息
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void batchAutoRecycleProxy(LawBatchInfo lawBatchInfo) {
        // 幂等
        String batchStatus = lawBatchInfo.getBatchStatus();
        if (LawBatchStatus.RECYCLE.getCode().equals(batchStatus)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批次已操作过回收");
        }
        String batchNo = lawBatchInfo.getBatchNo();
        // 更新批次状态为“已回收”
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchInfo.getId());
        updateLawBatchInfo.setBatchStatus(LawBatchStatus.RECYCLE.getCode());
        updateLawBatchInfo.setUpdatedBy(Constants.SYSTEM);
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
        // 在案件的流水中生成一条动作为“系统回收”的流水，案件范围为：案件状态“委案中”，案件委案到期日 ＜ 当前时间
        lawCaseTurnManager.batchInsertAutoRecycleCaseTurnRecordSync(batchNo);
        // 更新批次中案件状态为“已回收”，同时清空案件批次号等信息，案件范围为：案件状态“委案中”，案件委案到期日 ＜ 当前时间
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setBatchNo(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyCode(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyShortName(StringUtils.EMPTY);
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.RECYCLE.getCode());
        updateLawCaseInfo.setCaseProgress(StringUtils.EMPTY);
        updateLawCaseInfo.setUpdatedBy(Constants.SYSTEM);
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCaseStatusEqualTo(LawCaseStatus.ENTRUSTED.getCode())
                .andEntrustEndDateLessThan(new Date());
        lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
    }

    /**
     * 批次自动回收-债转诉讼
     *
     * @param lawBatchInfo 批次信息
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void batchAutoRecycleDebtForDebt(LawBatchInfo lawBatchInfo) {
        // 幂等
        String batchStatus = lawBatchInfo.getBatchStatus();
        if (LawBatchStatus.TO_SEND_BUY_BACK_MSG.getCode().equals(batchStatus)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批次已操作过回收");
        }
        String batchNo = lawBatchInfo.getBatchNo();
        // 更新批次状态为“待发送回购短信”
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchInfo.getId());
        updateLawBatchInfo.setBatchStatus(LawBatchStatus.TO_SEND_BUY_BACK_MSG.getCode());
        updateLawBatchInfo.setUpdatedBy(Constants.SYSTEM);
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
        // 在案件的流水中生成一条动作为“系统回收”的流水，案件范围为：案件状态“委案中”，案件委案到期日 ＜ 当前时间
        lawCaseTurnManager.batchInsertAutoRecycleCaseTurnRecordSync(batchNo);
        // 更新批次中案件状态为“待发送回购短信”，案件范围为：案件状态“委案中”，案件委案到期日 ＜ 当前时间
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode());
        updateLawCaseInfo.setUpdatedBy(Constants.SYSTEM);
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                .andCaseStatusEqualTo(LawCaseStatus.ENTRUSTED.getCode())
                .andEntrustEndDateLessThan(new Date());
        lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
    }

    /**
     * 打标结果回调，进行回收
     *
     * @param tagRequestLog 请求流水
     * @param tagDetailList 打标结果
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void recycleWhenTagDone(TagRequestLog tagRequestLog, List<TagQueryResultResponse.TagDetail> tagDetailList) {
        String requestSerial = tagRequestLog.getRequestSerial();
        // 更新打标结果信息
        List<String> orderNoTagSucList = this.updateCaseTagResult(TagTypeEnum.LITIGATION_REVERT, tagDetailList, Constants.SYSTEM);
        // 打标成功:回收
        if (CollectionUtils.isEmpty(orderNoTagSucList)) {
            log.info("tag all fail after recycle tag,requestSerial:{}", requestSerial);
            return;
        }
        // 在案件的流水中生成一条动作为“打标成功”的流水
        lawCaseTurnManager.batchInsertRecycleCaseTagTurnRecordSync(orderNoTagSucList);
    }

    /**
     * 留案-审批拒绝或过期
     *
     * @param applyNo                申请号
     * @param lawCaseLeaveApprovalBO 留案信息
     * @param realName               操作人
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void caseLeaveWhenApprovalRejectOrOverdue(String applyNo, LawCaseLeaveApprovalBO lawCaseLeaveApprovalBO, String realName) {
        List<String> orderNoList = lawCaseLeaveApprovalBO.getOrderNos();
        // 更新案件
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.ENTRUSTED.getCode());
        updateLawCaseInfo.setUpdatedBy(realName);
        LawCaseInfoExample updateLawCaseInfoExample = new LawCaseInfoExample();
        updateLawCaseInfoExample.createCriteria()
                .andOrderNoIn(orderNoList)
                .andCaseStatusEqualTo(LawCaseStatus.LEAVE_APPLYING.getCode());
        int row = lawCaseInfoDAO.updateByExampleSelective(updateLawCaseInfo, updateLawCaseInfoExample);
        log.info("leave case reject or overdue,applyNo:{},before:{},after:{}", applyNo, orderNoList.size(), row);
    }

    /**
     * 留案-审批通过
     *
     * @param applyNo                申请号
     * @param lawCaseLeaveApprovalBO 留案信息
     * @param realName               操作人
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void caseLeaveWhenApprovalPass(String applyNo, LawCaseLeaveApprovalBO lawCaseLeaveApprovalBO, String realName) {
        List<String> orderNoList = lawCaseLeaveApprovalBO.getOrderNos();
        LawCaseInfoExample lawCaseInfoExample = new LawCaseInfoExample();
        lawCaseInfoExample.createCriteria()
                .andOrderNoIn(orderNoList)
                .andCaseStatusEqualTo(LawCaseStatus.LEAVE_APPLYING.getCode());
        List<LawCaseInfo> lawCaseInfoList = lawCaseInfoDAO.selectByExample(lawCaseInfoExample);
        int batchInsertSize = configs.getThemisCaseConfig().getBatchInsertSize();
        List<LawCaseInfo> updateLawCaseInfoList = new ArrayList<>(batchInsertSize);
        List<LawCaseTurnRecord> lawCaseTurnRecordList = new ArrayList<>(batchInsertSize);
        int caseCount = 0;
        for (LawCaseInfo lawCaseInfo : lawCaseInfoList) {
            // 更新案件
            LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
            updateLawCaseInfo.setId(lawCaseInfo.getId());
            updateLawCaseInfo.setEntrustEndDate(lawCaseLeaveApprovalBO.getEntrustEndDate());
            updateLawCaseInfo.setCaseStatus(LawCaseStatus.ENTRUSTED.getCode());
            updateLawCaseInfo.setUpdatedBy(realName);
            updateLawCaseInfoList.add(updateLawCaseInfo);
            // 生成流水
            lawCaseInfo.setEntrustEndDate(updateLawCaseInfo.getEntrustEndDate());
            lawCaseInfo.setCaseStatus(updateLawCaseInfo.getCaseStatus());
            lawCaseInfo.setUpdatedBy(updateLawCaseInfo.getUpdatedBy());
            LawCaseTurnRecord lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.CHANGE, LawCaseTurnAction.LEAVE, realName);
            lawCaseTurnRecordList.add(lawCaseTurnRecord);
            if (updateLawCaseInfoList.size() >= configs.getThemisCaseConfig().getBatchInsertSize()) {
                this.batchUpdateCaseInfoSync(updateLawCaseInfoList);
                // 同步保存后，可清空List
                updateLawCaseInfoList.clear();
                lawCaseTurnManager.batchInsertCaseTurnRecordAsync(lawCaseTurnRecordList);
                // 异步保存，同步生成新对象
                lawCaseTurnRecordList = new ArrayList<>(batchInsertSize);
            }
            caseCount++;
        }
        this.batchUpdateCaseInfoSync(updateLawCaseInfoList);
        lawCaseTurnManager.batchInsertCaseTurnRecordAsync(lawCaseTurnRecordList);
        log.info("leave case pass,applyNo:{},before:{},after:{}", applyNo, orderNoList.size(), caseCount);
    }

    /**
     * 案件手动回收-待委案
     *
     * @param req         req
     * @param lawCaseInfo 案件
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void caseWaitEntrustRecycle(LawCaseRecycleReq req, LawCaseInfo lawCaseInfo) {
        // 是否回收&剔除
        boolean recycleEliminate = CommonFlag.YES.getCodeIntValue().equals(req.getRecycleEliminate());
        String batchNo = lawCaseInfo.getBatchNo();
        // 操作人
        SysUserBO sysUserBO = UserContext.get();
        String realName = sysUserBO.getRealName();
        // 更新案件状态为“初始化”，同时清空案件批次号、公司
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setId(lawCaseInfo.getId());
        updateLawCaseInfo.setBatchNo(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyCode(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyShortName(StringUtils.EMPTY);
        updateLawCaseInfo.setCaseStatus(recycleEliminate ? LawCaseStatus.ELIMINATE.getCode() : LawCaseStatus.INIT.getCode());
        updateLawCaseInfo.setCaseProgress(StringUtils.EMPTY);
        updateLawCaseInfo.setRemark(req.getRecycleRemark());
        updateLawCaseInfo.setUpdatedBy(realName);
        lawCaseInfoDAO.updateByPrimaryKeySelective(updateLawCaseInfo);
        // 是否回收&剔除
        if (recycleEliminate) {
            // 生成剔除流水
            LawCaseTurnRecord lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TURN_OUT, LawCaseTurnAction.ELIMINATE, realName);
            lawCaseTurnManager.insertCaseTurnRecordSync(lawCaseTurnRecord);
        }
        // 如果批次状态是待委案
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (LawBatchStatus.TO_BE_ENTRUST.getCode().equals(lawBatchInfo.getBatchStatus())) {
            // 重新计算批次统计信息
            this.updateBatchCountInfo(lawBatchInfo.getId(), batchNo, sysUserBO.getRealName());
        }
    }

    /**
     * 案件代理模式手动/自动回收-委案中
     *
     * @param lawCaseInfo       案件
     * @param lawCaseTurnAction 流转动作
     * @param operatorName      操作人
     * @param req               req
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public void caseProxyEntrustedRecycle(LawCaseInfo lawCaseInfo, LawCaseTurnAction lawCaseTurnAction, String operatorName, LawCaseRecycleReq req) {
        // 在案件的委案流水中生成一条动作为“系统回收”的流水
        LawCaseTurnRecord lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TURN_OUT, lawCaseTurnAction, operatorName);
        lawCaseTurnManager.insertCaseTurnRecordSync(lawCaseTurnRecord);
        // 要更新的目标案件状态
        String targetCaseStatus = LawCaseStatus.RECYCLE.getCode();
        // 是否回收&剔除
        if (req != null) {
            boolean recycleEliminate = CommonFlag.YES.getCodeIntValue().equals(req.getRecycleEliminate());
            if (recycleEliminate) {
                // 生成剔除流水
                lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TURN_OUT, LawCaseTurnAction.ELIMINATE, operatorName);
                lawCaseTurnManager.insertCaseTurnRecordSync(lawCaseTurnRecord);
                // 更新案件状态为“已剔除”
                targetCaseStatus = LawCaseStatus.ELIMINATE.getCode();
            }
        }
        // 更新批次中案件状态为“已回收”，同时清空案件批次号、公司等
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setId(lawCaseInfo.getId());
        updateLawCaseInfo.setBatchNo(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyCode(StringUtils.EMPTY);
        updateLawCaseInfo.setCompanyShortName(StringUtils.EMPTY);
        updateLawCaseInfo.setCaseStatus(targetCaseStatus);
        updateLawCaseInfo.setCaseProgress(StringUtils.EMPTY);
        if (req != null) {
            updateLawCaseInfo.setRemark(req.getRecycleRemark());
        }
        updateLawCaseInfo.setUpdatedBy(operatorName);
        lawCaseInfoDAO.updateByPrimaryKeySelective(updateLawCaseInfo);
    }

    /**
     * 案件债转模式手动/自动回收-委案中
     *
     * @param lawCaseInfo       案件
     * @param lawCaseTurnAction 流转动作
     * @param operatorName      操作人
     * @param req               req
     * @return LawCaseInfo
     */
    @Transactional(transactionManager = "transactionManager0", rollbackFor = Exception.class)
    public LawCaseInfo caseDebtEntrustedRecycle(LawCaseInfo lawCaseInfo, LawCaseTurnAction lawCaseTurnAction, String operatorName, LawCaseRecycleReq req) {
        // 在案件的委案流水中生成一条动作为“系统回收”的流水
        LawCaseTurnRecord lawCaseTurnRecord = LawCaseTurnManager.getLawCaseTurnRecord(lawCaseInfo, LawCaseTurnType.TURN_OUT, lawCaseTurnAction, operatorName);
        lawCaseTurnManager.insertCaseTurnRecordSync(lawCaseTurnRecord);
        // 更新批次中案件状态为“待发送回购短信”
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setId(lawCaseInfo.getId());
        updateLawCaseInfo.setCaseStatus(LawCaseStatus.TO_SEND_BUY_BACK_MSG.getCode());
        if (req != null) {
            updateLawCaseInfo.setRemark(req.getRecycleRemark());
        }
        updateLawCaseInfo.setUpdatedBy(operatorName);
        lawCaseInfoDAO.updateByPrimaryKeySelective(updateLawCaseInfo);
        return updateLawCaseInfo;
    }

    /**
     * 更新批次统计信息
     *
     * @param batchId  批次id
     * @param batchNo  批次号
     * @param realName 操作人
     */
    private void updateBatchCountInfo(Long batchId, String batchNo, String realName) {
        // 重新统计批次信息
        LawBatchCountBO lawBatchCountBO = lawCaseInfoDAO.countBatchByBatchNo(batchNo);
        // 在更新批次
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(batchId);
        updateLawBatchInfo.setCustomerCount(lawBatchCountBO.getUidCount());
        updateLawBatchInfo.setCaseCount(lawBatchCountBO.getCaseCount());
        updateLawBatchInfo.setTotalUnpaidPrincipal(lawBatchCountBO.getLftRepPrcSum());
        updateLawBatchInfo.setUpdatedBy(realName);
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
    }

    /**
     * 批量更新案件-同步
     *
     * @param lawCaseInfoList 案件
     */
    private void batchUpdateCaseInfoSync(List<LawCaseInfo> lawCaseInfoList) {
        if (CollectionUtils.isEmpty(lawCaseInfoList)) {
            return;
        }
        lawCaseInfoDAO.batchUpdateSelective(lawCaseInfoList);
    }

    /**
     * 更新案件打标结果
     *
     * @param tagDetailList 打标结果
     * @param operator      操作人
     * @return List<String> 成功的案件
     */
    private List<String> updateCaseTagResult(TagTypeEnum tagTypeEnum, List<TagQueryResultResponse.TagDetail> tagDetailList, String operator) {
        // 打标成功更新数据
        List<String> orderNoTagSucList = new ArrayList<>(tagDetailList.size());
        // 遍历打标结果
        List<LawCaseInfo> caseTagResultUpdateList = tagDetailList.stream()
                .filter(tagDetail -> StringUtils.isNotBlank(tagDetail.getOrderNo()) && tagDetail.getStatusEnum() != null)
                .map(tagDetail -> {
                    String orderNo = tagDetail.getOrderNo();
                    TagBatchDetailStatusEnum statusEnum = tagDetail.getStatusEnum();
                    String statusDesc = tagDetail.getStatusDesc();
                    // 案件保存打标结果
                    LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
                    updateLawCaseInfo.setOrderNo(orderNo);
                    updateLawCaseInfo.setUpdatedBy(operator);
                    // 打标信息
                    updateLawCaseInfo.setTagStatus(TagStatus.getByAoCode(statusEnum.name()));
                    // 打标成功
                    String fixTagTypeMsg = tagTypeEnum.getDesc() + "标签" + Constants.COLON_EN;
                    if (TagBatchDetailStatusEnum.DONE.equals(statusEnum)) {
                        updateLawCaseInfo.setTagDesc(fixTagTypeMsg + (StringUtils.isBlank(statusDesc) ? "打标成功" : statusDesc));
                        // 添加到打标成功List
                        orderNoTagSucList.add(orderNo);
                        return updateLawCaseInfo;
                    }
                    updateLawCaseInfo.setTagDesc(fixTagTypeMsg + "打标失败，失败原因为" + (StringUtils.isBlank(statusDesc) ? "打标失败！" : statusDesc));
                    return updateLawCaseInfo;
                }).collect(Collectors.toList());
        // 打标结果:更新
        lawCaseInfoDAO.batchUpdateSelectiveByOrderNo(caseTagResultUpdateList);
        // 打标结果数据若有错误，则错误数据丢弃后，打印Error日志
        int row = caseTagResultUpdateList.size();
        if (tagDetailList.size() != row) {
            log.error("update tag result suc after tag,tagTypeEnum:{},source:{},update:{}", tagTypeEnum, tagDetailList.size(), row);
            return orderNoTagSucList;
        }
        log.info("update tag result suc after tag,tagTypeEnum:{},source:{},update:{}", tagTypeEnum, tagDetailList.size(), row);
        return orderNoTagSucList;
    }

}
