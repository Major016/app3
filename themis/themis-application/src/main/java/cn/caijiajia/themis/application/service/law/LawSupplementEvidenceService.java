package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.themis.application.converter.law.LawSupplementEvidenceConverter;
import cn.caijiajia.themis.application.manager.law.LawSupplementEvidenceManager;
import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.approval.ApprovalService;
import cn.caijiajia.themis.application.service.file.FileService;
import cn.caijiajia.themis.application.service.general.TransferSubjectService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.application.utils.NewDateUtil;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.law.approval.LawSupplementEvidenceApprovalBO;
import cn.caijiajia.themis.domain.system.FileInfoBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.LawSupplementEvidenceDownLoadListReq;
import cn.caijiajia.themis.dto.req.law.LawSupplementEvidenceListReq;
import cn.caijiajia.themis.dto.req.law.LawSupplementEvidenceUploadReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.LawSupplementEvidenceDownLoadListResp;
import cn.caijiajia.themis.dto.resp.law.LawSupplementEvidenceListResp;
import cn.caijiajia.themis.infrastructure.themis.dao.FileUploadInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawSupplementEvidenceInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.FileUploadInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawSupplementEvidenceInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawSupplementEvidenceInfoExample;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.owasp.encoder.Encode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


/**
 * LawSupplementEvidenceService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class LawSupplementEvidenceService {
    @Resource
    private FileService fileService;
    @Resource
    private TransferSubjectService transferSubjectService;
    @Resource
    private ApprovalService approvalService;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;
    @Resource
    private OperationLogManger operationLogManger;
    @Resource
    private LawSupplementEvidenceManager lawSupplementEvidenceManager;
    @Resource
    private LawSupplementEvidenceInfoDAO lawSupplementEvidenceInfoDAO;
    @Resource
    private FileUploadInfoDAO fileUploadInfoDAO;
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private LawSupplementEvidenceConverter lawSupplementEvidenceConverter;
    @Resource
    private EnAndDecryptionManager enAndDecryptionManager;

    /**
     * 上传补充证据
     *
     * @param req req
     */
    public void uploadSupplementEvidence(LawSupplementEvidenceUploadReq req) {
        String batchNo = req.getBatchNo();
        String fileIdEn = req.getFileIdEn();
        // 文件
        Long fileId = Long.parseLong(enAndDecryptionManager.decrypt(fileIdEn));
        FileUploadInfo fileUploadInfo = fileUploadInfoDAO.selectByPrimaryKey(fileId);
        if (fileUploadInfo == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "文件不存在！");
        }
        if (fileUploadInfo.getLinkId() != -1 || StringUtils.isNotBlank(fileUploadInfo.getLinkType())) {
            throw new CjjClientException(ResponseCode.REPEAT_ERROR.getCode(), ResponseCode.REPEAT_ERROR.getMsg());
        }
        SysUserBO sysUserBO = UserContext.get();
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(batchNo);
        if (lawBatchInfo == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批次不存在！");
        }
        // 保存
        LawSupplementEvidenceInfo lawSupplementEvidenceInfo = lawSupplementEvidenceConverter.uploadReq2Info(req);
        lawSupplementEvidenceInfo.setCompanyCode(lawBatchInfo.getCompanyCode());
        lawSupplementEvidenceInfo.setCompanyShortName(lawBatchInfo.getCompanyShortName());
        lawSupplementEvidenceInfo.setTransferSubject(lawBatchInfo.getTransferSubject());
        Optional.ofNullable(lawSupplementEvidenceInfo.getRemark())
                .ifPresent(remark -> lawSupplementEvidenceInfo.setRemark(Encode.forHtml(remark)));
        lawSupplementEvidenceInfo.setStatus(ApplyStatus.PROCESSING.getCode());
        lawSupplementEvidenceInfo.setCreatedBy(sysUserBO.getRealName());
        // 发起审批
        ApprovalResultResp resp = this.startEvidenceApproval(lawSupplementEvidenceInfo, fileUploadInfo);
        if (resp == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "审批发起失败，请稍后重试！");
        }
        String applyNo = resp.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "审批发起失败，请稍后重试！");
        }
        // 保存数据
        lawSupplementEvidenceInfo.setBpmNo(applyNo);
        lawSupplementEvidenceManager.saveSupplementEvidence(lawSupplementEvidenceInfo, fileUploadInfo, sysUserBO);
        // 审批后
        this.trySupplementEvidenceAfterApproval(resp);
    }

    /**
     * 补充证据材料上传后
     *
     * @param resp resp
     */
    public void trySupplementEvidenceAfterApproval(ApprovalResultResp resp) {
        String applyCategory = resp.getApplyCategory();
        if (!ApplyCategory.LAW_SUPPLEMENT_EVIDENCE_UPLOAD.name().equals(applyCategory)) {
            log.error("not law leave case,resp:{}", resp);
            return;
        }
        String applyStatus = resp.getApplyStatus();
        if (cn.caijiajia.aresplus.dto.enums.ApplyStatus.PENDING.name().equals(applyStatus)) {
            log.info("approval pending,resp:{}", resp);
            return;
        }
        ApplyStatus status = ApplyStatus.getByApprovalStatus(applyStatus);
        if (status == null) {
            log.error("status is null,resp:{}", resp);
            return;
        }
        String applyNo = resp.getApplyNo();
        ApprovalDetailResp approvalDetailResp = approvalService.getApproval(applyNo);
        if (approvalDetailResp == null) {
            log.error("approvalDetailResp is null,resp:{}", resp);
            return;
        }
        String applyRealName = approvalDetailResp.getApplyRealName();
        String key = RedisLockKey.LAW_SUPPLEMENT_EVIDENCE_UPLOAD.getCode() + applyNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,applyNo:{}", applyNo);
            return;
        }
        try {
            LawSupplementEvidenceInfoExample example = new LawSupplementEvidenceInfoExample();
            example.createCriteria().andBpmNoEqualTo(applyNo).andStatusEqualTo(ApplyStatus.PROCESSING.getCode());
            List<LawSupplementEvidenceInfo> lawSupplementEvidenceInfoList = lawSupplementEvidenceInfoDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(lawSupplementEvidenceInfoList)) {
                log.warn("lawSupplementEvidenceInfoList is empty,applyNo:{},status:{}", applyNo, applyStatus);
                return;
            }
            lawSupplementEvidenceInfoList.forEach(lawSupplementEvidenceInfo -> {
                lawSupplementEvidenceInfo.setStatus(status.getCode());
                lawSupplementEvidenceInfo.setBpmUpdatedAt(new Date());
                lawSupplementEvidenceInfo.setUpdatedBy(applyRealName);
                lawSupplementEvidenceInfoDAO.updateByPrimaryKeySelective(lawSupplementEvidenceInfo);
                log.info("update status,batchNo:{}", lawSupplementEvidenceInfo.getBatchNo());
            });
        } catch (Exception e) {
            log.error("error,applyNo:{}", applyNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 补充证据列表
     *
     * @param req req
     * @return PageResp<LawSupplementEvidenceListResp>
     */
    public PageResp<LawSupplementEvidenceListResp> getSupplementEvidenceList(LawSupplementEvidenceListReq req) {
        List<String> dataAuthCompanyCodeList;
        try {
            dataAuthCompanyCodeList = sysRoleDataAuthManger.getCompanyCodeList();
        } catch (CjjClientException e) {
            log.warn("no data auth,sysUserBO:{}", UserContext.get(), e);
            return PageResp.empty();
        }
        String batchNo = req.getBatchNo();
        String companyShortName = req.getCompanyShortName();
        String transferSubject = req.getTransferSubject();
        String type = req.getType();
        String bpmNo = req.getBpmNo();
        String status = req.getStatus();
        Date createdAtStart = req.getCreatedAtStart();
        Date createdAtEnd = req.getCreatedAtEnd();
        int pageNum = req.getPageNum();
        int pageSize = req.getPageSize();
        try (Page<LawSupplementEvidenceInfo> page = PageHelper.startPage(pageNum, pageSize)) {
            LawSupplementEvidenceInfoExample example = new LawSupplementEvidenceInfoExample();
            LawSupplementEvidenceInfoExample.Criteria criteria = example.createCriteria();
            if (CollectionUtils.isNotEmpty(dataAuthCompanyCodeList)) {
                criteria.andCompanyCodeIn(dataAuthCompanyCodeList);
            }
            if (StringUtils.isNotBlank(batchNo)) {
                criteria.andBatchNoEqualTo(batchNo);
            }
            if (StringUtils.isNotBlank(companyShortName)) {
                criteria.andCompanyShortNameEqualTo(companyShortName);
            }
            if (StringUtils.isNotBlank(transferSubject)) {
                criteria.andTransferSubjectEqualTo(transferSubject);
            }
            if (StringUtils.isNotBlank(type)) {
                criteria.andTypeEqualTo(type);
            }
            if (StringUtils.isNotBlank(bpmNo)) {
                criteria.andBpmNoEqualTo(bpmNo);
            }
            if (StringUtils.isNotBlank(status)) {
                criteria.andStatusEqualTo(status);
            }
            if (createdAtStart != null) {
                criteria.andCreatedAtGreaterThanOrEqualTo(createdAtStart);
            }
            if (createdAtEnd != null) {
                criteria.andCreatedAtLessThanOrEqualTo(createdAtEnd);
            }
            example.setOrderByClause("id desc");
            List<LawSupplementEvidenceInfo> lawSupplementEvidenceInfoList = lawSupplementEvidenceInfoDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(lawSupplementEvidenceInfoList)) {
                return PageResp.empty();
            }
            List<LawSupplementEvidenceListResp> respList = lawSupplementEvidenceInfoList.stream()
                    .map(lawSupplementEvidenceInfo -> {
                        LawSupplementEvidenceListResp resp = lawSupplementEvidenceConverter.info2ListResp(lawSupplementEvidenceInfo);
                        resp.setIdEn(enAndDecryptionManager.encrypt(String.valueOf(lawSupplementEvidenceInfo.getId())));
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawSupplementEvidenceInfo.getTransferSubject());
                        resp.setTransferSubject(transferSubjectDesc);
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPageNum(), respList);
        }
    }

    /**
     * 补充证据下载列表
     *
     * @param req req
     * @return PageResp<LawSupplementEvidenceDownLoadListResp>
     */
    public PageResp<LawSupplementEvidenceDownLoadListResp> getSupplementEvidenceDownloadList(LawSupplementEvidenceDownLoadListReq req) {
        List<String> dataAuthCompanyCodeList;
        try {
            dataAuthCompanyCodeList = sysRoleDataAuthManger.getCompanyCodeList();
        } catch (CjjClientException e) {
            log.warn("no data auth,sysUserBO:{}", UserContext.get(), e);
            return PageResp.empty();
        }
        String batchNo = req.getBatchNo();
        String transferSubject = req.getTransferSubject();
        String type = req.getType();
        Date createdAtStart = req.getCreatedAtStart();
        Date createdAtEnd = req.getCreatedAtEnd();
        int pageNum = req.getPageNum();
        int pageSize = req.getPageSize();
        try (Page<LawSupplementEvidenceInfo> page = PageHelper.startPage(pageNum, pageSize)) {
            LawSupplementEvidenceInfoExample example = new LawSupplementEvidenceInfoExample();
            LawSupplementEvidenceInfoExample.Criteria criteria = example.createCriteria();
            if (CollectionUtils.isNotEmpty(dataAuthCompanyCodeList)) {
                criteria.andCompanyCodeIn(dataAuthCompanyCodeList);
            }
            criteria.andStatusEqualTo(ApplyStatus.PASS.getCode());
            if (StringUtils.isNotBlank(batchNo)) {
                criteria.andBatchNoEqualTo(batchNo);
            }
            if (StringUtils.isNotBlank(transferSubject)) {
                criteria.andTransferSubjectEqualTo(transferSubject);
            }
            if (StringUtils.isNotBlank(type)) {
                criteria.andTypeEqualTo(type);
            }
            if (createdAtStart != null) {
                criteria.andCreatedAtGreaterThanOrEqualTo(createdAtStart);
            }
            if (createdAtEnd != null) {
                criteria.andCreatedAtLessThanOrEqualTo(createdAtEnd);
            }
            Date lastMonth = NewDateUtil.localDateTime2Date(LocalDateTime.now().minusMonths(1));
            criteria.andBpmUpdatedAtGreaterThanOrEqualTo(lastMonth);
            example.setOrderByClause("id desc");
            List<LawSupplementEvidenceInfo> lawSupplementEvidenceInfoList = lawSupplementEvidenceInfoDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(lawSupplementEvidenceInfoList)) {
                return PageResp.empty();
            }
            List<LawSupplementEvidenceDownLoadListResp> respList = lawSupplementEvidenceInfoList.stream()
                    .map(lawSupplementEvidenceInfo -> {
                        LawSupplementEvidenceDownLoadListResp resp = lawSupplementEvidenceConverter.info2DownLoadListResp(lawSupplementEvidenceInfo);
                        resp.setIdEn(enAndDecryptionManager.encrypt(String.valueOf(lawSupplementEvidenceInfo.getId())));
                        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawSupplementEvidenceInfo.getTransferSubject());
                        resp.setTransferSubject(transferSubjectDesc);
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPageNum(), respList);
        }
    }

    /**
     * 发起审批
     *
     * @param lawSupplementEvidenceInfo 补充证据材料
     * @param fileUploadInfo 文件
     * @return ApprovalResultResp
     */
    public ApprovalResultResp startEvidenceApproval(LawSupplementEvidenceInfo lawSupplementEvidenceInfo,
                                        FileUploadInfo fileUploadInfo) {
        // 审批内容
        LawSupplementEvidenceApprovalBO data = new LawSupplementEvidenceApprovalBO();
        data.setBatchNo(lawSupplementEvidenceInfo.getBatchNo());
        data.setCompanyName(lawSupplementEvidenceInfo.getCompanyShortName());
        String transferSubjectDesc = transferSubjectService.getTransferSubjectDesc(lawSupplementEvidenceInfo.getTransferSubject());
        if (StringUtils.isNotBlank(transferSubjectDesc)) {
            data.setTransferSubjectDesc(transferSubjectDesc);
        }
        LawSupplementEvidenceFileType lawSupplementEvidenceFileType = LawSupplementEvidenceFileType.getByCode(lawSupplementEvidenceInfo.getType());
        if (lawSupplementEvidenceFileType != null) {
            data.setEvidenceTypeDesc(lawSupplementEvidenceFileType.getDesc());
        }
        data.setRemark(lawSupplementEvidenceInfo.getRemark());
        // 文件
        FileInfoBO file = new FileInfoBO();
        file.setFileName(fileUploadInfo.getFileName());
        file.setFileBase64(fileService.getOssFileBodyBase64(fileUploadInfo.getFilePath()));
        data.setFile(file);
        // 发起审批
        SysUserBO sysUserBO = UserContext.get();
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        approvalCreateReq.setApplyCategory(ApplyCategory.LAW_SUPPLEMENT_EVIDENCE_UPLOAD.name());
        approvalCreateReq.setApplyUserId(sysUserBO.getUserId());
        approvalCreateReq.setData(JsonUtil.writeValueAsString(data));
        return approvalService.createAndAutoApproval(approvalCreateReq);
    }

    /**
     * 下载补充证据信息文件
     *
     * @param idEn         idEn
     * @param logOperation logOperation
     * @return ResponseEntity<byte [ ]>
     * @throws IOException e
     */
    public ResponseEntity<byte[]> downloadSupplementEvidenceFile(String idEn, LogOperation logOperation) throws IOException {
        String idStr = enAndDecryptionManager.decrypt(idEn);
        if (StringUtils.isBlank(idStr)) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        Long id = Long.parseLong(idStr);
        Long fileId = this.getFileIdById(id);
        if (fileId == null) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        ResponseEntity<byte[]> responseEntity = fileService.downloadFileByFileId(fileId);
        Map<String, String> param = new HashMap<>(1);
        param.put("fileId", String.valueOf(fileId));
        operationLogManger.addOperationLog(logOperation, param);
        return responseEntity;
    }

    /**
     * 根据补充证据Id查询文件Id
     *
     * @param id id
     * @return Long
     */
    private Long getFileIdById(Long id) {
        List<Long> fileIdList = fileUploadInfoDAO.selectFileIdByLinkIdAndLinkType(id, FileUploadLinkType.SUPPLEMENT_LAWSUIT_INFO.getCode());
        if (CollectionUtils.isEmpty(fileIdList)) {
            return null;
        }
        return fileIdList.get(0);
    }
}
