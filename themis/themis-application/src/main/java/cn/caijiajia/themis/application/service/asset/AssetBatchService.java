package cn.caijiajia.themis.application.service.asset;

import cn.caijiajia.accountingoperation.common.constants.tag.TagTypeEnum;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.converter.asset.AssetBatchInfoConverter;
import cn.caijiajia.themis.application.manager.asset.AssetBatchManager;
import cn.caijiajia.themis.application.manager.file.OssManager;
import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.approval.ApprovalService;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.CompanyService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.service.tag.TagService;
import cn.caijiajia.themis.application.utils.*;
import cn.caijiajia.themis.domain.asset.approval.AssetBatchPacketBO;
import cn.caijiajia.themis.domain.asset.approval.AssetBatchSoldBO;
import cn.caijiajia.themis.domain.config.AssetBatchSoldBpmConfig;
import cn.caijiajia.themis.domain.config.OssConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.asset.AssetBatchInfoQueryReq;
import cn.caijiajia.themis.dto.req.asset.AssetBatchPacketReq;
import cn.caijiajia.themis.dto.req.asset.AssetBatchSoldReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.asset.AssetBatchInfoResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.*;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 资处批次
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class AssetBatchService {
    @Resource
    private AssetBatchInfoDAO assetBatchInfoDAO;
    @Resource
    private AssetCaseInfoDAO assetCaseInfoDAO;
    @Resource
    private ContractInfoDAO contractInfoDAO;
    @Resource
    private FileUploadInfoDAO fileUploadInfoDAO;
    @Resource
    private SftpPushRecordDAO sftpPushRecordDAO;
    @Resource
    private Configs configs;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private AssetBatchInfoConverter assetBatchInfoConverter;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;
    @Resource
    private EnAndDecryptionManager enAndDecryptionManager;
    @Resource
    private AssetBatchManager assetBatchManager;
    @Resource
    private OssManager ossManager;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    private CompanyService companyService;
    @Resource
    private ApprovalService approvalService;
    @Resource
    private TagService tagService;
    @Resource
    private FlowplusFeignDelegator flowplusFeignDelegator;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 批次信息分页查询
     *
     * @param req req
     * @return PageResp page resp
     */
    public PageResp<AssetBatchInfoResp> getBatchInfoList(AssetBatchInfoQueryReq req) {
        // 构建查询条件
        AssetBatchInfoExample example = this.assembleAssetBatchInfoExample(req);
        if (example == null) {
            return PageResp.empty();
        }
        // 分页查询
        return this.queryAssetBatchInfoPageByExample(example, req.getPageNum(), req.getPageSize());
    }

    /**
     * 构建查询条件
     *
     * @param req req
     * @return AssetBatchInfoExample
     */
    private AssetBatchInfoExample assembleAssetBatchInfoExample(AssetBatchInfoQueryReq req) {
        AssetBatchInfoExample example = new AssetBatchInfoExample();
        AssetBatchInfoExample.Criteria criteria = example.createCriteria();
        // 批次号
        String batchNo = req.getBatchNo();
        if (StringUtils.isNotBlank(batchNo)) {
            criteria.andBatchNoLike(StringConvertUtil.trimAndEscapeAllLike_(batchNo));
        }
        // 公司简称
        String companyShortName = req.getCompanyShortName();
        if (StringUtils.isNotBlank(companyShortName)) {
            criteria.andCompanyShortNameLike(StringConvertUtil.trimAndEscapeAllLike_(companyShortName));
        }
        // 债权主体
        String transferSubject = req.getTransferSubject();
        if (StringUtils.isNotBlank(transferSubject)) {
            criteria.andTransferSubjectEqualTo(transferSubject.trim());
        }
        // 受让主体
        String assignedSubject = req.getAssignedSubject();
        if (StringUtils.isNotBlank(assignedSubject)) {
            criteria.andAssignedSubjectLike(StringConvertUtil.escapeAllLike_(assignedSubject));
        }
        // 状态
        String batchStatus = req.getBatchStatus();
        if (StringUtils.isNotBlank(batchStatus)) {
            criteria.andBatchStatusEqualTo(batchStatus);
        }
        // 操作人
        String updatedBy = req.getUpdatedBy();
        if (StringUtils.isNotBlank(updatedBy)) {
            criteria.andUpdatedByEqualTo(updatedBy.trim());
        }
        // 创建时间
        Date createdStartTime = req.getCreatedStartTime();
        if (Objects.nonNull(createdStartTime)) {
            criteria.andCreatedAtGreaterThanOrEqualTo(createdStartTime);
        }
        Date createdEndTime = req.getCreatedEndTime();
        if (Objects.nonNull(createdEndTime)) {
            criteria.andCreatedAtLessThanOrEqualTo(createdEndTime);
        }
        // 封包时间
        Date packetStartTime = req.getPacketStartTime();
        if (Objects.nonNull(packetStartTime)) {
            criteria.andPacketTimeGreaterThanOrEqualTo(packetStartTime);
        }
        Date packetEndTime = req.getPacketEndTime();
        if (Objects.nonNull(packetEndTime)) {
            criteria.andPacketTimeLessThanOrEqualTo(packetEndTime);
        }
        // 出让时间
        Date soldStartTime = req.getSoldStartTime();
        if (Objects.nonNull(soldStartTime)) {
            criteria.andSoldTimeGreaterThanOrEqualTo(soldStartTime);
        }
        Date soldEndTime = req.getSoldEndTime();
        if (Objects.nonNull(soldEndTime)) {
            criteria.andSoldTimeLessThanOrEqualTo(soldEndTime);
        }
        // 数据权限
        // 用户信息
        SysUserBO sysUserBO = UserContext.get();
        if (sysRoleDataAuthManger.isDataAuthSelf()) {
            return null;
        }
        if (sysRoleDataAuthManger.isDataAuthDepartment()) {
            // 无任何公司
            List<String> dataAuthCompanyCode = sysUserBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                // 返回空
                return null;
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        return example;
    }

    /**
     * 查询批次列表
     *
     * @param example  the example
     * @param pageNum  the page num
     * @param pageSize the page size
     * @return the page resp
     */
    private PageResp<AssetBatchInfoResp> queryAssetBatchInfoPageByExample(AssetBatchInfoExample example, int pageNum, int pageSize) {
        try (Page<AssetBatchInfo> page = PageHelper.startPage(pageNum, pageSize)) {
            // 默认排序
            example.setOrderByClause("id desc");
            // 查询
            List<AssetBatchInfo> list = assetBatchInfoDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(list)) {
                return PageResp.empty();
            }
            // 查询协议
            List<String> batchNoList = list.stream()
                    .map(AssetBatchInfo::getBatchNo)
                    .collect(Collectors.toList());
            // 批量查询协议状态
            ContractInfoExample contractInfoExample = new ContractInfoExample();
            contractInfoExample.createCriteria().andBatchNoIn(batchNoList)
                    // 债转协议
                    .andContractTypeEqualTo(ContractType.DEBT_FOR_DEBT_CONTRACT.getCode())
                    // 已生成
                    .andContractStatusEqualTo(ContractStatus.GENERATED.getCode());
            Set<String> contractGeneratedBatchNoSet = contractInfoDAO.selectByExample(contractInfoExample).stream()
                    .map(ContractInfo::getBatchNo)
                    .collect(Collectors.toSet());
            // 材料推送
            List<String> sftpPushBatchNoList = sftpPushRecordDAO.selectBatchNoByBatchNoAndGenerateWay(batchNoList, GenerateWay.MANUAL.getCode());
            // 组装数据
            List<AssetBatchInfoResp> respList = list.stream()
                    .map(batchInfo -> {
                        AssetBatchInfoResp resp = assetBatchInfoConverter.toBatchInfoResp(batchInfo);
                        // 债转主体
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(resp.getTransferSubject());
                        resp.setTransferSubjectDesc(transferSubjectDesc);
                        // 协议状态
                        boolean isGenerated = contractGeneratedBatchNoSet.contains(batchInfo.getBatchNo());
                        resp.setDebtContractStatus(isGenerated ? CommonFlag.YES.getCode() : CommonFlag.NO.getCode());
                        // 材料是否推送
                        boolean isSftpAutoSend = sftpPushBatchNoList.contains(batchInfo.getBatchNo());
                        resp.setSftpSend(isSftpAutoSend ? CommonFlag.YES.getCode() : CommonFlag.NO.getCode());
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), respList);
        }
    }

    /**
     * 批次封包申请
     *
     * @param req req
     */
    public void tryBatchPacket(AssetBatchPacketReq req) {
        String batchNo = req.getBatchNo();
        // lock
        String key = RedisLockKey.ASSET_BATCH_PACKET_APPLYING.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("batch packet tryLock fail,batchNo:{}", batchNo);
            throw new CjjClientException(ResponseCode.REPEAT_ERROR.getCode(), ResponseCode.REPEAT_ERROR.getMsg());
        }
        try {
            // 封包
            this.batchPacket(req);
        } catch (CjjException e) {
            log.warn("batch packet error,batchNo:{}", batchNo, e);
            throw e;
        } catch (Exception e) {
            log.error("batch packet error,batchNo:{}", batchNo, e);
            String errorMsg = ExceptionUtil.getMessageFromException(e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), StringUtils.isBlank(errorMsg) ? ResponseCode.COMMON_ERROR.getMsg() : errorMsg);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 批次封包申请
     *
     * @param req req
     */
    public void batchPacket(AssetBatchPacketReq req) {
        String batchNo = req.getBatchNo();
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        // 出让校验
        AssetBatchPacketBO assetBatchPacketBO = this.batchPacketCheck(assetBatchInfo);
        // 发起审批
        SysUserBO sysUserBO = UserContext.get();
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        approvalCreateReq.setApplyCategory(ApplyCategory.ASSET_PACKET.name());
        approvalCreateReq.setApplyUserId(sysUserBO.getUserId());
        approvalCreateReq.setData(JsonUtil.writeValueAsString(assetBatchPacketBO));
        approvalCreateReq.setApplyDescription(req.getRemark());
        ApprovalResultResp resp = approvalService.createAndAutoApproval(approvalCreateReq);
        if (resp == null) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_PACKET_APPROVAL_ERROR.getCode(), ResponseCode.ASSET_BATCH_PACKET_APPROVAL_ERROR.getMsg());
        }
        String applyNo = resp.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_PACKET_APPROVAL_ERROR.getCode(), ResponseCode.ASSET_BATCH_PACKET_APPROVAL_ERROR.getMsg());
        }
        // 发起审批后，更新批次信息
        assetBatchManager.batchPacketAfterApply(assetBatchInfo, applyNo, sysUserBO);
        // 审批后
        this.tryBatchPacketAfterApproval(resp);
    }

    /**
     * 批次封包申请校验
     *
     * @param assetBatchInfo 批次
     * @return AssetBatchPacketBO 批次封包审批内容
     */
    private AssetBatchPacketBO batchPacketCheck(AssetBatchInfo assetBatchInfo) {
        // 批次校验
        if (assetBatchInfo == null) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.ASSET_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 批次状态校验
        String batchStatus = assetBatchInfo.getBatchStatus();
        if (!AssetBatchStatus.WAIT_PACKET.getCode().equals(batchStatus)) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_PACKET_STATUS_ERROR.getCode(), ResponseCode.ASSET_BATCH_PACKET_STATUS_ERROR.getMsg());
        }
        // 审批内容
        AssetBatchPacketBO assetBatchPacketBO = assetBatchInfoConverter.toAssetBatchPacketBo(assetBatchInfo);
        // 翻译债权主体
        String transferSubject = assetBatchInfo.getTransferSubject();
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(transferSubject);
        assetBatchPacketBO.setTransferSubjectDesc(transferSubjectDesc);
        assetBatchPacketBO.setRemark("审批通过后自动对接账务平台打【待出让】标签");
        return assetBatchPacketBO;
    }

    /**
     * 批次封包申请审批后
     *
     * @param resp resp
     */
    public void tryBatchPacketAfterApproval(ApprovalResultResp resp) {
        String applyCategory = resp.getApplyCategory();
        // 审批类型校验
        if (!ApplyCategory.ASSET_PACKET.name().equals(applyCategory)) {
            log.error("not asset packet,resp:{}", resp);
            return;
        }
        String applyStatus = resp.getApplyStatus();
        // 审批状态校验
        if (cn.caijiajia.aresplus.dto.enums.ApplyStatus.PENDING.name().equals(applyStatus)) {
            log.info("approval pending,resp:{}", resp);
            return;
        }
        // 获取审批详情
        String applyNo = resp.getApplyNo();
        ApprovalDetailResp approvalDetailResp = approvalService.getApproval(applyNo);
        if (approvalDetailResp == null) {
            log.error("approvalDetailResp is null,resp:{}", resp);
            return;
        }
        // 解析参数
        String data = approvalDetailResp.getData();
        AssetBatchPacketBO assetBatchPacketBO = JsonUtil.readValue(data, new TypeReference<AssetBatchPacketBO>() {
        });
        if (assetBatchPacketBO == null) {
            log.error("assetBatchPacketBO is null,resp:{},data:{}", resp, data);
            return;
        }
        // 加锁
        String batchNo = assetBatchPacketBO.getBatchNo();
        String key = RedisLockKey.ASSET_BATCH_PACKET.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,batchNo:{}", batchNo);
            return;
        }
        // 申请人
        String applyRealName = approvalDetailResp.getApplyRealName();
        try {
            // 查询批次
            AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
            if (assetBatchInfo == null) {
                // 批次为空
                log.error("assetBatchInfo is null,batchNo:{},resp:{}", batchNo, resp);
                return;
            }
            // 校验批次状态,避免重复处理
            if (!AssetBatchStatus.PACKET_APPLYING.getCode().equals(assetBatchInfo.getBatchStatus())) {
                log.info("approval is already done,batchNo:{},resp:{}", batchNo, resp);
                return;
            }
            // 通过
            if (cn.caijiajia.aresplus.dto.enums.ApplyStatus.PASS.name().equals(applyStatus)) {
                // 批次信息更新
                assetBatchManager.batchPacketAfterApplyPass(assetBatchInfo, assetBatchPacketBO, approvalDetailResp);
                // 案件打标
                tagService.tagAssetBatch(batchNo, TagTypeEnum.PRE_SOLD.name(), applyRealName);
                return;
            }
            // 拒绝、过期
            if (cn.caijiajia.aresplus.dto.enums.ApplyStatus.REJECT.name().equals(applyStatus) || cn.caijiajia.aresplus.dto.enums.ApplyStatus.OVERDUE.name().equals(applyStatus)) {
                // 批次信息更新
                assetBatchManager.batchPacketAfterApplyReject(batchNo, applyRealName);
            }
        } catch (Exception e) {
            log.error("error,batchNo:{}", batchNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 批次出让
     *
     * @param req req
     */
    public void tryBatchSold(AssetBatchSoldReq req) {
        String batchNo = req.getBatchNo();
        // lock
        String key = RedisLockKey.ASSET_BATCH_SOLD_APPLYING.getCode() + batchNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("batch sold tryLock fail,batchNo:{}", batchNo);
            throw new CjjClientException(ResponseCode.REPEAT_ERROR.getCode(), ResponseCode.REPEAT_ERROR.getMsg());
        }
        try {
            // 出让
            this.batchSold(req);
        } catch (CjjException e) {
            log.warn("batch sold error,batchNo:{}", batchNo, e);
            throw e;
        } catch (Exception e) {
            log.error("batch sold error,batchNo:{}", batchNo, e);
            String errorMsg = ExceptionUtil.getMessageFromException(e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), StringUtils.isBlank(errorMsg) ? ResponseCode.COMMON_ERROR.getMsg() : errorMsg);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 批次出让
     *
     * @param req req
     */
    public void batchSold(AssetBatchSoldReq req) {
        // 批次校验
        String batchNo = req.getBatchNo();
        AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
        // 出让校验
        AssetBatchSoldBO assetBatchSoldBO = this.batchSoldCheck(req, assetBatchInfo);
        // 出让审批（对接BPM）
        String bpmNo = this.startBpmProcess(assetBatchSoldBO);
        // Bpm发起成功后，更新数据
        assetBatchManager.batchSoldAfterApply(assetBatchInfo, assetBatchSoldBO.getFileId(), bpmNo);
    }

    /**
     * 批次出让-校验
     *
     * @param req            req
     * @param assetBatchInfo 批次信息
     * @return AssetBatchSoldBO
     */
    private AssetBatchSoldBO batchSoldCheck(AssetBatchSoldReq req, AssetBatchInfo assetBatchInfo) {
        // 批次校验
        if (assetBatchInfo == null) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.ASSET_BATCH_NO_NOT_EXIST_ERROR.getMsg());
        }
        // 批次状态校验
        if (!AssetBatchStatus.PACKET.getCode().equals(assetBatchInfo.getBatchStatus())) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SOLD_STATUS_ERROR.getCode(), ResponseCode.ASSET_BATCH_SOLD_STATUS_ERROR.getMsg());
        }
        // 批次下案件校验
        String batchNo = assetBatchInfo.getBatchNo();
        // 条件
        AssetCaseInfoExample assetCaseInfoExample = new AssetCaseInfoExample();
        assetCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(batchNo)
                // 已封包
                .andCaseStatusEqualTo(AssetCaseStatus.PACKET.getCode())
                // 未打标成功的案件
                .andTagStatusNotEqualTo(TagStatus.SUCCESS.getCode());
        int row = assetCaseInfoDAO.countByExample(assetCaseInfoExample);
        if (row > 0) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SOLD_CASE_TAG_STATUS_ERROR.getCode(), ResponseCode.ASSET_BATCH_SOLD_CASE_TAG_STATUS_ERROR.getMsg());
        }
        // 文件Id校验
        long fileId;
        try {
            String fileIdEn = req.getFileIdEn();
            // 解密
            String fileIdStr = enAndDecryptionManager.decrypt(fileIdEn);
            fileId = Long.parseLong(fileIdStr);
        } catch (Exception e) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SOLD_FILE_ERROR.getCode(), ResponseCode.ASSET_BATCH_SOLD_FILE_ERROR.getMsg());
        }
        // 文件查询
        FileUploadInfo fileUploadInfo = fileUploadInfoDAO.selectByPrimaryKey(fileId);
        if (fileUploadInfo == null) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SOLD_FILE_ERROR.getCode(), ResponseCode.ASSET_BATCH_SOLD_FILE_ERROR.getMsg());
        }
        // 校验文件Id是否被别的批次使用
        boolean isUse = fileUploadInfo.getLinkId() != null && fileUploadInfo.getLinkId() != -1L && !fileUploadInfo.getLinkId().equals(assetBatchInfo.getId());
        if (isUse) {
            throw new CjjClientException(ResponseCode.ASSET_BATCH_SOLD_FILE_ERROR.getCode(), ResponseCode.ASSET_BATCH_SOLD_FILE_ERROR.getMsg());
        }
        // 受让主体校验
        Long assignedSubjectId = req.getAssignedSubjectId();
        // 查询公司信息
        CompanyAssignedSubjectInfo companyAssignedSubjectInfo = companyService.selectByAssignedSubjectId(assignedSubjectId);
        if (companyAssignedSubjectInfo == null) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getMsg());
        }
        // 校验公司一致性
        String companyCode = req.getCompanyCode();
        if (!companyCode.equals(companyAssignedSubjectInfo.getCompanyCode())) {
            throw new CjjClientException(ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_ASSIGNED_SUBJECT_NOT_EXIST_ERROR.getMsg());
        }
        // 获取公司
        OutSourceCompanyRequest request = new OutSourceCompanyRequest();
        request.setCompanyCode(companyCode);
        OutSourceCompanyResponse outSourceCompanyResponse = aresPlusFeignClient.getCompany(request);
        if (outSourceCompanyResponse == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
        // 组装
        AssetBatchSoldBO assetBatchSoldBO = assetBatchInfoConverter.toAssetBatchSoldBo(req);
        // 公司简称
        assetBatchSoldBO.setCompanyShortName(outSourceCompanyResponse.getCompanyName());
        // 债转主体
        assetBatchSoldBO.setTransferSubject(assetBatchInfo.getTransferSubject());
        // 受让主体
        assetBatchSoldBO.setAssignedSubject(companyAssignedSubjectInfo.getFullName());
        // 客户统计
        assetBatchSoldBO.setCustomerCount(assetBatchInfo.getCustomerCount());
        // 案件统计
        assetBatchSoldBO.setCaseCount(assetBatchInfo.getCaseCount());
        // 债转本金总额
        assetBatchSoldBO.setTotalUnpaidPrincipal(assetBatchInfo.getTotalUnpaidPrincipal());
        // 债权总额
        assetBatchSoldBO.setTotalUnpaidAmt(assetBatchInfo.getTotalUnpaidAmt());
        // 附件Id
        assetBatchSoldBO.setFileId(fileId);
        return assetBatchSoldBO;
    }

    /**
     * 开始Bpm流程
     *
     * @param assetBatchSoldBO assetBatchSoldBO
     * @return String bpm号
     */
    private String startBpmProcess(AssetBatchSoldBO assetBatchSoldBO) {
        // 参数
        Map<String, Object> dataMap = new HashMap<>(13);
        // 资产包批次号
        String batchNo = assetBatchSoldBO.getBatchNo();
        dataMap.put("batchNo", batchNo);
        // 债权主体
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(assetBatchSoldBO.getTransferSubject());
        if (StringUtils.isNotBlank(transferSubjectDesc)) {
            dataMap.put("transferSubject", transferSubjectDesc);
        }
        // 客户数
        dataMap.put("customerCount", assetBatchSoldBO.getCustomerCount());
        // 资产笔数
        dataMap.put("caseCount", assetBatchSoldBO.getCaseCount());
        // 资产总额
        BigDecimal totalUnpaidAmt = assetBatchSoldBO.getTotalUnpaidAmt();
        dataMap.put("totalUnpaidAmt", BigDecimalUtil.getString(totalUnpaidAmt));
        // 债转本金总额
        BigDecimal totalUnpaidPrincipal = assetBatchSoldBO.getTotalUnpaidPrincipal();
        dataMap.put("totalUnpaidPrincipal", BigDecimalUtil.getString(totalUnpaidPrincipal));
        // 公司
        dataMap.put("companyCode", assetBatchSoldBO.getCompanyCode());
        dataMap.put("companyShortName", assetBatchSoldBO.getCompanyShortName());
        // 受让主体
        dataMap.put("assignedSubject", assetBatchSoldBO.getAssignedSubject());
        // 打款金额
        BigDecimal paymentAmount = assetBatchSoldBO.getPaymentAmount();
        dataMap.put("paymentAmount", BigDecimalUtil.getString(paymentAmount));
        // 申请原因
        dataMap.put("applyReason", assetBatchSoldBO.getRemark());
        // 申请人
        SysUserBO sysUserBO = UserContext.get();
        dataMap.put("applyUser", sysUserBO.getRealName());
        // 注
        dataMap.put("remark", "注：审批通过后自动对接账务平台打【出让】标签");
        // 参数
        Map<String, Object> variables = new HashMap<>(1);
        variables.put("dataMap", dataMap);
        log.debug("start batch sold bpm,batchNo:{},dataMap:{}", batchNo, dataMap);
        // 文件ID
        Long fileId = assetBatchSoldBO.getFileId();
        // Bpm配置
        AssetBatchSoldBpmConfig config = configs.getAssetBatchSoldBpmConfig();
        // 今日
        String todayStr = NewDateUtil.UUUUMMDD_FORMATTER_STRICT.format(LocalDate.now());
        // 发起Bpm的参数
        ProcessInstanceReq processInstanceReq = ProcessInstanceReq.builder()
                // 流程唯一标识，必填
                .processKey(config.getBpmProcessKey())
                // 任务标题组合格式：发起人姓名+日期+发起的【工单名称】
                .issue(sysUserBO.getRealName() + todayStr + "发起的【" + config.getIssue() + "】流程")
                // 任务描述
                .description(config.getDescription())
                // 任务简要说明（用于移动端显示）
                .summary(config.getSummary())
                // 流程变量
                .variables(variables)
                // 附件
                .attachments(this.getBatchSoldFile(fileId))
                .build();
        // 获取发起人Uid
        ProcessInstanceResp processInstanceResp;
        try {
            // 使用发起人Uid发起
            processInstanceResp = ThreadLocalUtil.wrapperUid(() -> flowplusFeignDelegator.startProcess(processInstanceReq), sysUserBO);
        } catch (Exception e) {
            log.error("start bpm process error,batchNo:{}", batchNo, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "Bpm工单发起失败，请稍后重试！");
        }
        // 校验
        if (processInstanceResp == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "Bpm工单发起失败，请稍后重试！");
        }
        // 获取bpmNo
        String orderNo = processInstanceResp.getOrderNo();
        if (StringUtils.isBlank(orderNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "Bpm工单发起失败，请稍后重试！");
        }
        log.info("start batch sold bpm success,batchNo:{},bpmNo:{}", batchNo, orderNo);
        return orderNo;
    }

    /**
     * 获取Bpm审批文件
     *
     * @param fileId 文件Id
     * @return List<String>
     */
    private List<String> getBatchSoldFile(Long fileId) {
        // 获取文件信息
        FileUploadInfo fileUploadInfo = fileUploadInfoDAO.selectByPrimaryKey(fileId);
        if (fileUploadInfo == null) {
            return null;
        }
        // 获取文件
        OssConfig ossConfig = configs.getOssConfig();
        // 下载
        try (InputStream inputStream = ossManager.tryDownloadFile(Constants.HUAN_BEI, ossConfig.getHuanbeiBucketName(), fileUploadInfo.getFilePath())) {
            // 替换逗号
            String fileName = fileUploadInfo.getFileName();
            // 格式化文件名称
            fileName = StringConvertUtil.formatFileName(fileName);
            // 转byte
            byte[] bytes = IOUtils.toByteArray(inputStream);
            // 格式：文件名,文件内容
            String fileItem = fileName + Constants.COMMA_EN + Base64.getEncoder().encodeToString(bytes);
            return Collections.singletonList(fileItem);
        } catch (IOException e) {
            log.error("download file Error,fileId:{}", fileId, e);
            return null;
        }
    }

    /**
     * 查询待封包列表
     *
     * @param transferSubject 转让主体
     * @return List<Map<String, String>>
     */
    public Map<String, String> selectListByWaitPacket(String transferSubject) {
        Map<String, String> result = Maps.newHashMap();
        //判断是否是本人
        if (sysRoleDataAuthManger.isDataAuthSelf()) {
            return result;
        }
        //构建查询条件
        AssetBatchInfoExample example = new AssetBatchInfoExample();
        AssetBatchInfoExample.Criteria criteria = example.createCriteria();
        //只取待封包状态的
        criteria.andBatchStatusEqualTo(AssetBatchStatus.WAIT_PACKET.getCode());
        criteria.andTransferSubjectEqualTo(transferSubject);
        SysUserBO sysUserBO = UserContext.get();
        //获取数据权限
        if (sysRoleDataAuthManger.isDataAuthDepartment()) {
            // 无任何公司
            List<String> dataAuthCompanyCode = sysUserBO.getDataAuthCompanyCode();
            if (CollectionUtils.isEmpty(dataAuthCompanyCode)) {
                // 返回空
                return null;
            }
            criteria.andCompanyCodeIn(dataAuthCompanyCode);
        }
        example.setOrderByClause("id desc");
        // 查询数据
        List<AssetBatchInfo> assetBatchInfos = assetBatchInfoDAO.selectByExample(example);
        if(CollectionUtils.isEmpty(assetBatchInfos)){
            // 无数据
            return result;
        }
        result = assetBatchInfos.stream().collect(Collectors.toMap(AssetBatchInfo::getBatchNo, AssetBatchInfo::getBatchNo));
        return result;
    }

    /**
     * 更新资产包APP还款支持状态
     *
     * @param batchNo 批次号
     * @param supportAppRepay 是否支持APP还款 (1-支持, 0-不支持)
     */
    public void updateSupportAppRepay(String batchNo, Integer supportAppRepay) {
        log.info("更新资产包APP还款支持状态 - 批次号: {}, 支持APP还款: {}", batchNo, supportAppRepay);

        try {
            // 1. 查询资产包是否存在
            AssetBatchInfo assetBatchInfo = assetBatchInfoDAO.selectByBatchNo(batchNo);
            if (assetBatchInfo == null) {
                throw new CjjClientException(ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getCode(), ResponseCode.BATCH_MGM_BATCH_NO_NOT_EXIST_ERROR.getMsg());
            }

            // 2. 更新supportAppRepay字段
            assetBatchInfo.setSupportAppRepay(supportAppRepay);
            assetBatchInfo.setUpdatedAt(new Date());
            assetBatchInfo.setUpdatedBy(UserContext.checkAndGet().getUserName());
            assetBatchInfoDAO.updateByPrimaryKeySelective(assetBatchInfo);

            log.info("资产包APP还款支持状态更新成功 - 批次号: {}, 支持APP还款: {}", batchNo, supportAppRepay);
        } catch (CjjClientException e) {
            throw e;
        } catch (Exception e) {
            log.warn("更新资产包APP还款支持状态异常 - 批次号: {}", batchNo, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), ResponseCode.COMMON_ERROR.getMsg());
        }
    }

}
