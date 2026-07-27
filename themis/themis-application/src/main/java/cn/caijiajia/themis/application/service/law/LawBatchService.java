package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.enums.ApplyStatus;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.converter.law.LawBatchInfoConverter;
import cn.caijiajia.themis.application.manager.law.LawBatchAuthManager;
import cn.caijiajia.themis.application.manager.law.LawCaseInfoManager;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.approval.ApprovalService;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.CompanyService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.themis.application.utils.BigDecimalUtil;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.application.utils.StringConvertUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.LawBatchEntrustBO;
import cn.caijiajia.themis.domain.law.approval.LawBatchApprovalBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.LawBatchEntrustReq;
import cn.caijiajia.themis.dto.req.law.LawBatchInfoQueryReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.LawBatchInfoResp;
import cn.caijiajia.themis.infrastructure.themis.dao.CompanyExtraInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.ContractInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Law batch service.
 *
 * @Author dengyuanshuai
 * @Description 批次管理服务
 * @Date 2023 /9/5
 */
@Slf4j
@Service
public class LawBatchService {
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    @Resource
    private CompanyExtraInfoDAO companyExtraInfoDAO;
    @Resource
    private LawBatchInfoConverter lawBatchInfoConverter;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;
    @Resource
    private SysRoleDataAuthManger userRoleDataAuthManger;
    @Resource
    private LawBatchAuthManager lawBatchAuthManager;
    @Resource
    private LawCaseInfoManager lawCaseInfoManager;
    @Resource
    private TagService tagService;
    @Resource
    private ApprovalService approvalService;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    private LawSmsService lawSmsService;
    @Resource
    private CompanyService companyService;
    @Resource
    private DistributedLock distributedLock;

    @Resource
    private ContractInfoDAO contractInfoDAO;

    /**
     * 批次信息分页查询
     *
     * @param req req
     * @return PageResp page resp
     */
    public PageResp<LawBatchInfoResp> queryLawBatchInfoPage(LawBatchInfoQueryReq req) {
        SysUserBO sysUserBO = UserContext.get();
        LawBatchInfoExample lawBatchInfoExample = new LawBatchInfoExample();
        LawBatchInfoExample.Criteria criteria = lawBatchInfoExample.createCriteria();
        if (StringUtils.isNotBlank(req.getBatchNo())) {
            criteria.andBatchNoEqualTo(req.getBatchNo().trim());
        }
        if (StringUtils.isNotBlank(req.getCompanyShortName())) {
            criteria.andCompanyShortNameLike(StringConvertUtil.escapeAllLike_(req.getCompanyShortName()));
        }
        if (StringUtils.isNotBlank(req.getTransferSubject())) {
            criteria.andTransferSubjectEqualTo(req.getTransferSubject().trim());
        }
        if (StringUtils.isNotBlank(req.getAssignedSubject())) {
            criteria.andAssignedSubjectLike(StringConvertUtil.escapeAllLike_(req.getAssignedSubject()));
        }
        if (StringUtils.isNotBlank(req.getBatchStatus())) {
            criteria.andBatchStatusEqualTo(req.getBatchStatus());
        }
        if (StringUtils.isNotBlank(req.getUpdatedBy())) {
            criteria.andUpdatedByEqualTo(req.getUpdatedBy().trim());
        }
        if (Objects.nonNull(req.getStartTime())) {
            criteria.andCreatedAtGreaterThanOrEqualTo(req.getStartTime());
        }
        if (Objects.nonNull(req.getEndTime())) {
            criteria.andCreatedAtLessThanOrEqualTo(req.getEndTime());
        }
        //数据权限
        if (userRoleDataAuthManger.isDataAuthSelf()) {
            return PageResp.empty();
        }
        if (userRoleDataAuthManger.isDataAuthDepartment()) {
            List<String> dataAuthCompanyCode = sysUserBO.getDataAuthCompanyCode();
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        return queryLawBatchInfoPageByExample(lawBatchInfoExample, req.getPageNum(), req.getPageSize());
    }

    /**
     * Query law batch info page by example page resp.
     *
     * @param example  the example
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the page resp
     */
    public PageResp<LawBatchInfoResp> queryLawBatchInfoPageByExample(LawBatchInfoExample example, int pageNum, int pageSize) {
        try (Page<LawBatchInfo> page = PageHelper.startPage(pageNum, pageSize)) {
            example.setOrderByClause("id desc");
            List<LawBatchInfo> lawBatchInfos = lawBatchInfoDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(lawBatchInfos)) {
                return PageResp.empty();
            }

            List<String> batchNoList = lawBatchInfos.stream()
                    .map(LawBatchInfo::getBatchNo)
                    .collect(Collectors.toList());

            ContractInfoExample contractInfoExample = new ContractInfoExample();
            contractInfoExample.createCriteria().andBatchNoIn(batchNoList).andContractTypeEqualTo(ContractType.DEBT_FOR_DEBT_CONTRACT.name());
            Map<String, String> contractStatusList = contractInfoDAO.selectByExample(contractInfoExample).stream()
                    .collect(Collectors.toMap(ContractInfo::getBatchNo, ContractInfo::getContractStatus));

            List<LawBatchInfoResp> lawBatchInfoRespList = lawBatchInfos.stream()
                    .map(lawBatchInfo -> {
                        LawBatchInfoResp lawBatchInfoResp = lawBatchInfoConverter.toBatchInfoResp(lawBatchInfo);
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawBatchInfoResp.getTransferSubject());
                        lawBatchInfoResp.setTransferSubject(transferSubjectDesc);
                        lawBatchInfoResp.setDebtContractStatus(contractStatusList.get(lawBatchInfo.getBatchNo()));
                        return lawBatchInfoResp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), lawBatchInfoRespList);
        }
    }

    /**
     * 委案操作
     *
     * @param req    req
     * @param userBO userBO
     */
    public void batchEntrust(LawBatchEntrustReq req, SysUserBO userBO) {
        // 校验
        LawBatchEntrustBO lawBatchEntrustBO = this.checkBeforeBatchEntrust(req);
        // 审批内容
        LawBatchApprovalBO data = this.assembleLawBatchApprovalBo(req, lawBatchEntrustBO);
        // 发起审批
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        approvalCreateReq.setApplyCategory(ApplyCategory.LAW_ENTRUST.name());
        approvalCreateReq.setApplyUserId(userBO.getUserId());
        approvalCreateReq.setData(JsonUtil.writeValueAsString(data));
        ApprovalResultResp resp = approvalService.createAndAutoApproval(approvalCreateReq);
        if (resp == null) {
            throw new CjjClientException(ResponseCode.BATCH_CREATE_APPROVAL_ERROR.getCode(), ResponseCode.BATCH_CREATE_APPROVAL_ERROR.getMsg());
        }
        String applyNo = resp.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjClientException(ResponseCode.BATCH_CREATE_APPROVAL_ERROR.getCode(), ResponseCode.BATCH_CREATE_APPROVAL_ERROR.getMsg());
        }
        // 更新批次
        LawBatchInfo updateLawBatchInfo = new LawBatchInfo();
        updateLawBatchInfo.setId(lawBatchEntrustBO.getBatchId());
        updateLawBatchInfo.setBatchStatus(LawBatchStatus.ENTRUSTED_APPLYING.name());
        updateLawBatchInfo.setUpdatedBy(userBO.getRealName());
        updateLawBatchInfo.setApplyNo(applyNo);
        lawBatchInfoDAO.updateByPrimaryKeySelective(updateLawBatchInfo);
        // 审批后
        this.tryBatchEntrustAfterApproval(resp);
    }

    /**
     * 委案操作校验
     *
     * @param req req
     * @return LawBatchEntrustBO
     */
    private LawBatchEntrustBO checkBeforeBatchEntrust(LawBatchEntrustReq req) {
        // 备注校验
        String remark = req.getRemark();
        final int maxLength = 500;
        if (StringUtils.isNotBlank(remark) && remark.length() > maxLength) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_REMARK_LENGTH_OVER_ERROR.getCode(), ResponseCode.BATCH_MGM_REMARK_LENGTH_OVER_ERROR.getMsg());
        }
        // 业务模式校验
        LawMode lawMode = LawMode.getByCode(req.getLawsuitMode());
        if (Objects.isNull(lawMode)) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getMsg());
        }
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(req.getBatchNo());
        if (lawBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        LawBatchEntrustBO lawBatchEntrustBO = new LawBatchEntrustBO();
        CompanyAssignedSubjectInfo companyAssignedSubjectInfo;
        if (LawMode.DEBT_FOR_DEBT.equals(lawMode)||LawMode.DEBT_FOR_ARB.equals(lawMode)) {
            String assignedSubject = req.getAssignedSubject();
            if (StringUtils.isBlank(assignedSubject)) {
                throw new CjjClientException(ResponseCode.BATCH_ENTRUST_ASSIGNED_SUBJECT_EMPTY_ERROR.getCode(), ResponseCode.BATCH_ENTRUST_ASSIGNED_SUBJECT_EMPTY_ERROR.getMsg());
            }
            companyAssignedSubjectInfo = companyService.selectBySocialCreditCode(assignedSubject);
            if (companyAssignedSubjectInfo == null) {
                throw new CjjClientException(ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getMsg());
            }
            lawBatchEntrustBO.setCompanyFullName(companyAssignedSubjectInfo.getFullName());
            // 短信模板配置校验
            lawSmsService.checkSmsTemplateByTransferSubject(lawBatchInfo.getTransferSubject());
        }
        // 只有"待委案"才能发起委案操作
        if (!LawBatchStatus.TO_BE_ENTRUST.name().equals(lawBatchInfo.getBatchStatus())) {
            throw new CjjClientException(ResponseCode.BATCH_ENTRUST_STATUS_ERROR.getCode(), ResponseCode.BATCH_ENTRUST_STATUS_ERROR.getMsg());
        }
        CompanyExtraInfo companyExtraInfo = companyExtraInfoDAO.selectByCompanyCode(lawBatchInfo.getCompanyCode());
        if (companyExtraInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_LAW_MODE_NOT_CONFIG_ERROR.getCode(), ResponseCode.BATCH_LAW_MODE_NOT_CONFIG_ERROR.getMsg());
        }
        String lawsuitMode = companyExtraInfo.getLawsuitMode();
        if (StringUtils.isBlank(lawsuitMode)) {
            throw new CjjClientException(ResponseCode.BATCH_LAW_MODE_NOT_CONFIG_ERROR.getCode(), ResponseCode.BATCH_LAW_MODE_NOT_CONFIG_ERROR.getMsg());
        }
        if (!Arrays.asList(lawsuitMode.split(Constants.COMMA_EN)).contains(lawMode.getCode())) {
            throw new CjjClientException(ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getCode(), ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getMsg());
        }
        // 批次数据权限校验
        lawBatchAuthManager.checkBatchAuth(lawBatchInfo.getCompanyCode());
        // 组装
        lawBatchEntrustBO.setBatchId(lawBatchInfo.getId());
        lawBatchEntrustBO.setTransferSubject(lawBatchInfo.getTransferSubject());
        lawBatchEntrustBO.setCustomerCount(lawBatchInfo.getCustomerCount());
        lawBatchEntrustBO.setCaseCount(lawBatchInfo.getCaseCount());
        lawBatchEntrustBO.setTotalUnpaidPrincipal(lawBatchInfo.getTotalUnpaidPrincipal());
        lawBatchEntrustBO.setCompanyShortName(lawBatchInfo.getCompanyShortName());
        return lawBatchEntrustBO;
    }

    /**
     * 审批后-批次委案
     *
     * @param resp resp
     */
    public void tryBatchEntrustAfterApproval(ApprovalResultResp resp) {
        String applyCategory = resp.getApplyCategory();
        if (!ApplyCategory.LAW_ENTRUST.name().equals(applyCategory)) {
            log.error("not law entrust,resp:{}", resp);
            return;
        }
        String applyStatus = resp.getApplyStatus();
        if (ApplyStatus.PENDING.name().equals(applyStatus)) {
            log.info("approval pending,resp:{}", resp);
            return;
        }
        String applyNo = resp.getApplyNo();
        ApprovalDetailResp approvalDetailResp = approvalService.getApproval(applyNo);
        if (approvalDetailResp == null) {
            log.error("approvalDetailResp is null,resp:{}", resp);
            return;
        }
        String data = approvalDetailResp.getData();
        LawBatchApprovalBO lawBatchApprovalBO = JsonUtil.readValue(data, new TypeReference<LawBatchApprovalBO>() {
        });
        if (lawBatchApprovalBO == null) {
            log.error("lawBatchApprovalBO is null,resp:{},data:{}", resp, data);
            return;
        }
        String batchNo = lawBatchApprovalBO.getBatchNo();
        String key = RedisLockKey.LAW_BATCH_ENTRUST.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,batchNo:{}", batchNo);
            return;
        }
        String applyRealName = approvalDetailResp.getApplyRealName();
        try {
            LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
            if (lawBatchInfo == null) {
                log.error("lawBatchInfo is null,batchNo:{},resp:{}", batchNo, resp);
                return;
            }
            // 只有"委案审批中"才能继续
            if (!LawBatchStatus.ENTRUSTED_APPLYING.name().equals(lawBatchInfo.getBatchStatus())) {
                log.info("approval is already done,batchNo:{},resp:{}", batchNo, resp);
                return;
            }
            if (ApplyStatus.PASS.name().equals(applyStatus)) {
                // 批次信息更新
                lawCaseInfoManager.batchEntrustWhenApprovalPass(lawBatchInfo, lawBatchApprovalBO, approvalDetailResp);
                // 案件打标
                tagService.tagLawBatch(batchNo, TagTypeEnum.LITIGATION.name(), applyRealName);
                return;
            }
            if (ApplyStatus.REJECT.name().equals(applyStatus) || ApplyStatus.OVERDUE.name().equals(applyStatus)) {
                // 批次信息更新
                lawCaseInfoManager.batchEntrustWhenApprovalRejectOrOverdue(lawBatchInfo, approvalDetailResp);
            }
        } catch (Exception e) {
            log.error("error,batchNo:{}", batchNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 批次手动回收
     *
     * @param batchNo 批次号
     */
    public void tryBatchManualRecycle(String batchNo) {
        String key = RedisLockKey.LAW_BATCH_RECYCLE.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,batchNo:{}", batchNo);
            return;
        }
        try {
            lawCaseInfoManager.batchManualRecycle(batchNo);
        } catch (CjjClientException e) {
            log.warn("warn,batchNo:{}", batchNo, e);
        } catch (Exception e) {
            log.error("error,batchNo:{}", batchNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 批次自动回收
     *
     * @param batchNo 批次号
     */
    public void tryBatchAutoRecycle(String batchNo) {
        String key = RedisLockKey.LAW_BATCH_RECYCLE.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,batchNo:{}", batchNo);
            return;
        }
        try {
            this.batchAutoRecycle(batchNo);
        } catch (CjjClientException e) {
            log.warn("warn,batchNo:{}", batchNo, e);
        } catch (Exception e) {
            log.error("error,batchNo:{}", batchNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 批次自动回收
     *
     * @param batchNo 批次号
     */
    private void batchAutoRecycle(String batchNo) {
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        LawMode lawMode = LawMode.getByCode(lawBatchInfo.getLawsuitMode());
        if (lawMode == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_LAW_MODE_NOT_EXIST_ERROR.getMsg());
        }
        switch (lawMode) {
            // 代理诉讼
            case PROXY_ARB:
            case PROXY: {
                // 1、先撤销标
                tagService.tagLawBatch(batchNo, TagTypeEnum.LITIGATION_REVERT.name(), Constants.SYSTEM);
                // 2、在回收
                lawCaseInfoManager.batchAutoRecycleProxy(lawBatchInfo);
                break;
            }
            // 债转诉讼
            case DEBT_FOR_ARB:
            case DEBT_FOR_DEBT: {
                // 1、先撤销标
                tagService.tagLawBatch(batchNo, TagTypeEnum.LITIGATION_REVERT.name(), Constants.SYSTEM);
                // 2、在回收
                lawCaseInfoManager.batchAutoRecycleDebtForDebt(lawBatchInfo);
                break;
            }
            default:
                throw new CjjClientException(ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getCode(), ResponseCode.BATCH_LAW_MODE_NOT_SUPPORT_ERROR.getMsg());
        }
    }

    /**
     * 查询需要做回收的批次
     *
     * @param shardingTotal 分片总数
     * @param shardingItem  当前分片
     * @return List<String> need recycle batch no
     */
    public List<String> getNeedRecycleBatchNo(Integer shardingTotal, Integer shardingItem) {
        return lawBatchInfoDAO.selectNeedRecycleBatchNo(LawBatchStatus.ENTRUSTED.getCode(), shardingTotal, shardingItem);
    }

    /**
     * 获取当前用户下的批次
     *
     * @param batchNo 批次号
     * @return List<LawBatchInfoResp> batch list
     */
    public List<LawBatchInfoResp> getBatchList(String batchNo) {
        if (StringUtils.isBlank(batchNo)) {
            return Collections.emptyList();
        }
        List<String> dataAuthCompanyCodeList;
        try {
            dataAuthCompanyCodeList = sysRoleDataAuthManger.getCompanyCodeList();
        } catch (CjjClientException e) {
            log.warn("no data auth,sysUserBO:{}", UserContext.get(), e);
            return Collections.emptyList();
        }
        LawBatchInfoExample lawBatchInfoExample = new LawBatchInfoExample();
        LawBatchInfoExample.Criteria criteria = lawBatchInfoExample.createCriteria();
        if (CollectionUtils.isNotEmpty(dataAuthCompanyCodeList)) {
            criteria.andCompanyCodeIn(dataAuthCompanyCodeList);
        }
        criteria.andBatchNoLike("%" + batchNo + "%");
        List<LawBatchInfo> lawBatchInfoList = lawBatchInfoDAO.selectByExample(lawBatchInfoExample);
        if (CollectionUtils.isEmpty(lawBatchInfoList)) {
            return Collections.emptyList();
        }


        return lawBatchInfoList.stream()
                .map(lawBatchInfo -> {
                    LawBatchInfoResp lawBatchInfoResp = new LawBatchInfoResp();
                    lawBatchInfoResp.setBatchNo(lawBatchInfo.getBatchNo());
                    lawBatchInfoResp.setCompanyShortName(lawBatchInfo.getCompanyShortName());
                    lawBatchInfoResp.setTransferSubject(lawBatchInfo.getTransferSubject());
                    return lawBatchInfoResp;
                })
                .collect(Collectors.toList());
    }

    /**
     * 组装
     *
     * @param req               req
     * @param lawBatchEntrustBO lawBatchEntrustBO
     * @return LawBatchApprovalBO
     */
    private LawBatchApprovalBO assembleLawBatchApprovalBo(LawBatchEntrustReq req, LawBatchEntrustBO lawBatchEntrustBO) {
        LawBatchApprovalBO data = new LawBatchApprovalBO();
        data.setBatchNo(req.getBatchNo());
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawBatchEntrustBO.getTransferSubject());
        data.setTransferSubjectDesc(transferSubjectDesc);
        data.setTransferSubject(lawBatchEntrustBO.getTransferSubject());
        data.setCompanyShortName(lawBatchEntrustBO.getCompanyShortName());
        data.setCustomerCount(lawBatchEntrustBO.getCustomerCount());
        data.setCaseCount(lawBatchEntrustBO.getCaseCount());
        data.setTotalUnpaidPrincipal(BigDecimalUtil.getString(lawBatchEntrustBO.getTotalUnpaidPrincipal()));
        data.setLawsuitModeDesc(LawMode.getDescByCode(req.getLawsuitMode()));
        data.setLawsuitMode(req.getLawsuitMode());
        data.setAssignedSubject(lawBatchEntrustBO.getCompanyFullName());
        Date entrustDate = req.getEntrustDate();
        data.setEntrustTimeDesc(OldDateUtil.format(entrustDate, OldDateUtil.YMD2));
        data.setEntrustTime(new Date());
        data.setRemark(req.getRemark());
        data.setEntrustEndDate(entrustDate);
        return data;
    }
}
