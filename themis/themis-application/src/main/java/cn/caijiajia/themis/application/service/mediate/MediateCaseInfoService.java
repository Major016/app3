package cn.caijiajia.themis.application.service.mediate;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalRejectReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalUpdateReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalUploadFileReq;
import cn.caijiajia.aresplus.dto.req.med.MedCaseUpdateStatusReq;
import cn.caijiajia.aresplus.dto.req.user.manage.UserManageListReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalResultResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalUploadFileResp;
import cn.caijiajia.aresplus.dto.resp.userManage.MedUserManageListResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.aresplus.feignclient.CaseInfoFeignClient;
import cn.caijiajia.aresplus.feignclient.SystemBasisFeignClient;
import cn.caijiajia.collectionbase.algorithm.model.RuleCodeModel;
import cn.caijiajia.collectionbase.enums.AlgorithmAmountTypeEnum;
import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.contract.common.req.ContractInfoQueryReqV2;
import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.contract.feignclient.ContractFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.IRedisClient;
import cn.caijiajia.themis.application.converter.mediate.MedCaseTurnRecordConverter;
import cn.caijiajia.themis.application.converter.mediate.MediateCaseInfoConverter;
import cn.caijiajia.themis.application.manager.general.MedCenterOperatingTenantManager;
import cn.caijiajia.themis.application.manager.med.MedCaseInfoManager;
import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.approval.ApprovalService;
import cn.caijiajia.themis.application.service.file.FileService;
import cn.caijiajia.themis.application.service.mediate.distribute.AllocatingCaseService;
import cn.caijiajia.themis.application.service.system.SysDepartmentService;
import cn.caijiajia.themis.application.service.system.SysUserService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.service.vcode.VcodeService;
import cn.caijiajia.themis.application.utils.*;
import cn.caijiajia.themis.domain.config.ThemisCaseConfig;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.constant.RedisCacheKey;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.med.approval.MedCaseLeaveApprovalBO;
import cn.caijiajia.themis.domain.med.approval.MedCaseLeaveBO;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.bo.mediate.MedCaseInfoApprovalBo;
import cn.caijiajia.themis.dto.bo.mediate.MedCaseInfoDataBo;
import cn.caijiajia.themis.dto.bo.mediate.MedCaseSearchBo;
import cn.caijiajia.themis.dto.req.mediate.*;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.FileUploadInfoResp;
import cn.caijiajia.themis.dto.resp.mediate.*;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.FileUploadInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCaseTurnRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedCustInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.MedLeaveRecordDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.*;
import cn.hutool.core.date.DateUtil;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.fasterxml.jackson.core.type.TypeReference;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;


/**
 * 调解案例
 */
@Slf4j
@Service
public class MediateCaseInfoService {
    @Resource
    private MedCaseInfoDAO medCaseInfoDAO;
    @Resource
    private MedCaseTurnRecordDAO medCaseTurnRecordDAO;
    @Resource
    private FileUploadInfoDAO fileUploadInfoDAO;
    @Resource
    private MedLeaveRecordDAO medLeaveRecordDAO;
    @Resource
    private MedCaseInfoManager medCaseInfoManager;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;
    @Resource
    private MedCenterOperatingTenantManager medCenterOperatingTenantManager;
    @Resource
    private OperationLogManger operationLogManger;
    @Resource
    private EnAndDecryptionManager enAndDecryptionManager;
    @Resource
    private SysDepartmentService sysDepartmentService;
    @Resource
    private MedContractInfoService medContractInfoService;
    @Resource
    private ApprovalService approvalService;
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;
    @Resource
    private FileService fileService;
    @Resource
    private TransactionalMedService transactionalMedService;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private AllocatingCaseService allocatingCaseService;
    @Resource
    private VcodeService vcodeService;
    @Resource
    private ContractFeignClient contractFeignClient;
    @Resource
    private CaseInfoFeignClient caseInfoFeignClient;
    @Resource
    private SystemBasisFeignClient systemBasisFeignClient;
    @Resource
    private Configs configs;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource(name = "stringStringRedis")
    private IRedisClient<String, String> stringStringRedisClient;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private MediateCaseInfoConverter medicationInfoConverter;
    @Resource
    private MedCaseTurnRecordConverter medCaseTurnRecordConverter;
    /** 调解客户信息 DAO，用于按调解流水号查询证件地址等补充字段 */
    @Resource
    private MedCustInfoDAO medCustInfoDAO;
    /**
     * 最大留案案件数
     */
    private static final int MAX_LEAVE_CASE = 100;

    /**
     * 查询调解案件列表
     *
     * @param req MediateCaseInfoQueryReq
     * @return PageResp<MediateCaseInfoPageResp>
     */
    public PageResp<MediateCaseInfoPageResp> queryCaseInfoPage(MediateCaseInfoQueryReq req) {
        log.info("MediateCaseInfoService.queryCaseInfoPage start. param:{}", req);
        //新增逻辑，如果req中的medcode为空，直接返回空列表
        if (StringUtils.isBlank(req.getMedCenterCode())) {
            return PageResp.empty();
        }

        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
        buildMedCaseInfoCriteria(req, criteria);
        try (Page<MedCaseInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            medCaseInfoExample.setOrderByClause("updated_at desc, id desc");
            List<MedCaseInfo> medCaseInfos = medCaseInfoDAO.selectByExample(medCaseInfoExample);
            if (CollectionUtils.isEmpty(medCaseInfos)) {
                return PageResp.empty();
            }
            List<MediateCaseInfoPageResp> medCaseRespList = medCaseInfos.stream()
                    .map(medCaseInfo -> {
                        MediateCaseInfoPageResp resp = medicationInfoConverter.medCaseInfo2MedCaseInfoResp(medCaseInfo);
                        MedContractInfo medContractInfo =  medContractInfoService.getOneByMedSerial(resp.getMedSerial());
                        if(Objects.nonNull(medContractInfo) && checkContractStatus(medContractInfo.getContractStatus())){
                            resp.setMedContract(true);
                        }
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResp.of(page.getTotal(), page.getPages(), medCaseRespList);
        }
    }

    /**
     * 验证合同状态
     * @param status    状态
     * @return boolean
     */
    private boolean checkContractStatus(String status){
       return ContractStatus.SIGN.getCode().equals(status);
    }

    /**
     * 导出
     *
     * @param response       HttpServletResponse
     * @param req           MediateCaseInfoQueryReq
     * @param logOperation  LogOperation
     */
    public void exportCsv(HttpServletResponse response, MediateCaseInfoQueryReq req, LogOperation logOperation) {
        log.info("MediateCaseInfoService.exportCsv start. param:{}", req);
        //添加导出操作日志
        operationLogManger.addOperationLog(logOperation);

        //设置导出上线
        ThemisCaseConfig themisCaseConfig = configs.getThemisCaseConfig();
        req.setPageSize(themisCaseConfig.getExportLimit());
        req.setPageNum(1);

        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
        buildMedCaseInfoCriteria(req, criteria);
        Page<MedCaseInfo> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        medCaseInfoExample.setOrderByClause("updated_at desc, id desc");
        List<MedCaseInfo> medCaseInfos = medCaseInfoDAO.selectByExample(medCaseInfoExample);
        if (CollectionUtils.isEmpty(medCaseInfos)) {
            log.info("medCaseInfo exportCsv is null. param:{}", req);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(),  ResponseCode.COMMON_ERROR.getMsg());
        }
        List<MediateCaseInfoPageResp> assetCaseRespList = medCaseInfos.stream()
                .map(medCaseInfo -> {
                    MediateCaseInfoPageResp resp = medicationInfoConverter.medCaseInfo2MedCaseInfoResp(medCaseInfo);
                    //因为导出resp没有转成json
                    BigDecimal medMoney = resp.getMedMoney();
                    if(medMoney != null){
                        resp.setMedMoney(medMoney.divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
                    }
                    return resp;
                })
                .collect(Collectors.toList());

        //文件名构建
        StringBuilder fileNameStringBuilder = new StringBuilder();
        fileNameStringBuilder.append("调解案件导出-")
                .append(OldDateUtil.format(new Date(), OldDateUtil.YMDHMS))
                .append("-")
                .append(RandomStringUtils.randomNumeric(4))
                .append(ExcelTypeEnum.CSV.getValue());

        EasyExcelUtil.exportCsv(response, fileNameStringBuilder.toString(), MediateCaseInfoPageResp.class, assetCaseRespList);
    }

    /**
     * 获取调解合同
     *
     * @param medSerial    调解流水号
     * @param logOperation LogOperation
     * @param medCode      调解中心Code
     * @return ResponseEntity<byte [ ]>
     * @throws IOException e
     */
    public ResponseEntity<byte[]> getFile(String medSerial, LogOperation logOperation, String medCode) throws IOException {
        log.info("MediateCaseInfoService.getFile start. param:{}", medSerial);
        //添加导出操作日志
        operationLogManger.addOperationLog(logOperation);
        //根据传入的调解案流水号查询案件信息
        MedContractInfo medContractInfo = medContractInfoService.getOneByMedSerial(medSerial);
        if(Objects.isNull(medContractInfo) || StringUtils.isEmpty(medContractInfo.getContractSerial()) || !checkContractStatus(medContractInfo.getContractStatus())){
            throw new CjjClientException(ResponseCode.MED_CONTRACT_INFO_IS_NULL.getCode(),  ResponseCode.MED_CONTRACT_INFO_IS_NULL.getMsg());
        }
        String contractSerial = medContractInfo.getContractSerial();
        //根据medSerial获取案件中的用户唯一标识
        MedCaseInfo medCaseInfo = getOneByMedSerial(medSerial);
        if(Objects.isNull(medCaseInfo)){
            throw new CjjClientException(ResponseCode.MED_CONTRACT_INFO_IS_NULL.getCode(),  ResponseCode.MED_CONTRACT_INFO_IS_NULL.getMsg());
        }
        ContractInfoQueryReqV2 reqV2 = new ContractInfoQueryReqV2();
        reqV2.setReqSerial(contractSerial);
        reqV2.setUid(medCaseInfo.getChannelCustNo());
        ContractCreatedRespV2 resp;
        try {
            resp = contractFeignClient.querySnapshotsInfo(reqV2);
            if(Objects.isNull(resp) || CollectionUtils.isEmpty(resp.getSnapshotRespList())){
                log.error("contractFeignClient.querySnapshotsInfo fail. param:{}", reqV2);
                throw new CjjClientException(ResponseCode.MED_CONTRACT_INFO_IS_NULL.getCode(),  ResponseCode.MED_CONTRACT_INFO_IS_NULL.getMsg());
            }
        } catch (Exception e) {
            log.error("contractFeignClient.querySnapshotsInfo fail. param:{}", reqV2, e);
            throw new CjjClientException(ResponseCode.MED_CONTRACT_INFO_IS_NULL.getCode(),  ResponseCode.MED_CONTRACT_INFO_IS_NULL.getMsg());
        }
        ContractCreatedRespV2.SnapshotResp snapshotResp = resp.getSnapshotRespList().get(0);
        String bucketName = snapshotResp.getBucketName();
        String filePath = snapshotResp.getContractPath();
        String fileName = Constants.FILE_NAME;
        if(StringUtils.isAllEmpty(bucketName, filePath)){
            log.error("oss file path is null. medSerial:{}", medSerial);
            throw new CjjClientException(ResponseCode.MED_CONTRACT_INFO_IS_NULL.getCode(),  ResponseCode.MED_CONTRACT_INFO_IS_NULL.getMsg());
        }
        byte[] ossFileBody = fileService.getOssFileBody(filePath, bucketName);
        if (ossFileBody == null || ossFileBody.length == 0) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment;filename=" + URLEncoder.encode(FilenameUtils.getName(fileName), "utf-8"));
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentLength(ossFileBody.length);
        return ResponseEntity.ok()
                .headers(headers)
                .body(ossFileBody);
    }

    /**
     * 调解结案
     * @param req           MedCloseReq
     */
    public void close(MedCloseReq req) {
        log.info("MediateCaseInfoService.close start. param:{}", req);
        //先判断medStatus是否在范围之内
        String medStatus = req.getMedStatus();
        MediateStatus mediateStatus = MediateStatus.getByCode(medStatus);
        if (Objects.isNull(mediateStatus)) {
            throw new CjjClientException(ResponseCode.MED_STATUS_IS_ERROR.getCode(), ResponseCode.MED_STATUS_IS_ERROR.getMsg());
        }
        if(req.getCaseCount() == 0 || req.getSumAmount().compareTo(BigDecimal.ZERO) == 0){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "发起结案时，案件总数和金额不能为0");
        }
        List<MedCaseInfoDataBo> dataBoList;
        String medSerial = req.getMedSerial();
        if(StringUtils.isNotEmpty(medSerial)){
            MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
            MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
            criteria.andMedSerialEqualTo(medSerial).andCaseStatusEqualTo(MedCaseStatus.FILING.getCode());
            dataBoList = medCaseInfoDAO.getCaseBoByParam(medCaseInfoExample);
            if(CollectionUtils.isEmpty(dataBoList)){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "【案件信息有变化，请重新确认后，再发起操作！】");
            }
        } else {
            //再次检查所有案件必须都是已立案
            MedSumDataResp medSumDataResp = checkCaseAndGetSum(req.getQuery(), 0);
            //再对比金额和总数跟前端传入的金额和总数是否一致
            if(!(medSumDataResp.getSumAmount().compareTo(req.getSumAmount()) == 0) || !(medSumDataResp.getCaseCount().compareTo(req.getCaseCount()) == 0)){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "【案件信息有变化，请重新确认后，再发起操作！】");
            }
            MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
            MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
            buildMedCaseInfoCriteria(req.getQuery(), criteria);
            criteria.andCaseStatusEqualTo(MedCaseStatus.FILING.getCode());
            dataBoList = medCaseInfoDAO.getCaseBoByParam(medCaseInfoExample);
            if(CollectionUtils.isEmpty(dataBoList) || dataBoList.size() != req.getCaseCount()){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "【案件信息有变化，请重新确认后，再发起操作！】");
            }
        }
        //格式化数据
        dataBoList.forEach(dataBo -> {
            dataBo.setMedMoney(BigDecimalUtil.toYuan(dataBo.getDBMedMoney()).toString());
            Date medFilingDate = dataBo.getMedFilingDate();
            if(Objects.nonNull(medFilingDate)){
                dataBo.setMedFilingDateFormat(DateUtil.format(medFilingDate, "yyyy-MM-dd"));
            }
        });

        //开始提交审批
        //1.根据文件id获取文件
        Long aresPlusFileId = null;
        FileUploadInfo fileUploadInfo;
        String fileIdEn = req.getFileIdEn();
        if(StringUtils.isNotEmpty(fileIdEn)){
            String fileIdStr = enAndDecryptionManager.decrypt(fileIdEn);
            if (org.apache.commons.lang3.StringUtils.isBlank(fileIdStr)) {
                log.warn("uploadFileToAresPlus:文件id解密失败！fileIdEn：{}", fileIdEn);
                throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), "文件上传到aresplus失败！");
            }
            fileUploadInfo = fileUploadInfoDAO.selectByPrimaryKey(Long.valueOf(fileIdStr));
            if (fileUploadInfo == null) {
                log.warn("uploadFileToAresPlus:文件id获取不到对应文件数据！fileIdEn：{}", fileIdEn);
                throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), "文件上传到aresplus失败！");
            }
            aresPlusFileId = uploadFileToAresPlus(fileIdEn, fileUploadInfo);
        } else {
            fileUploadInfo = null;
        }
        //2.提交审批
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        if(Objects.nonNull(aresPlusFileId)){
            approvalCreateReq.setFileIdList(Collections.singletonList(aresPlusFileId));
        }
        approvalCreateReq.setApplyCategory(ApplyCategory.MEDIATION_CLOSE.name());
        approvalCreateReq.setApplyUserId(UserContext.get().getUserId());
        approvalCreateReq.setApplyDescription(req.getRemark());
        MedCaseInfoApprovalBo medCaseInfoApprovalBo = medicationInfoConverter.medCloseReq2MedCaseApprovalBo(req);
        medCaseInfoApprovalBo.setCases(dataBoList);
        medCaseInfoApprovalBo.setSumAmount(BigDecimalUtil.toYuan(req.getSumAmount()).toString());
        approvalCreateReq.setData(JsonUtil.writeValueAsString(medCaseInfoApprovalBo));
        ApprovalResultResp andAutoApproval;

        //3.提交审批前，先修改案件的状态
        List<Long> idList = dataBoList.stream().map(MedCaseInfoDataBo::getId).collect(Collectors.toList());
        andAutoApproval = transactionalMedService.getApprovalResultResp(idList, approvalCreateReq);
        //把案件id关联到上传文件表中
        updateAndInsertUploadInfo(fileUploadInfo, idList);
        //异步处理审批结果
        log.info("MediateCaseInfoService.close extracted. req:{}, medIds:{}", andAutoApproval, idList);
        Pair <String, Long> pair = Pair.of( UserContext.get().getRealName(),  UserContext.get().getUserId());
        CompletableFuture.runAsync(() -> {
            try {
                transactionalMedService.extracted(andAutoApproval, idList, medStatus, pair);
                // 案件结案后，拒绝审批中的留案申请
                this.rejectCaseLeaveApprovalByMedCaseId(idList);
            } catch (Exception e) {
                log.warn("transactionalMedService.extracted is fail andAutoApproval:{}, idList:{}, status:{}, realName:{} ",andAutoApproval, idList, medStatus, pair.getLeft(), e);
            }
        });
    }

    /**
     * 修改新增上传文件表
     * @param fileUploadInfo        FileUploadInfo
     * @param idList                List<Long>
     */
    private void updateAndInsertUploadInfo(FileUploadInfo fileUploadInfo, List<Long> idList) {
        if(Objects.nonNull(fileUploadInfo)){
            try {
                //先把第一个案件id关联到文件表中
                fileUploadInfo.setLinkId(idList.get(0));
                fileUploadInfo.setLinkType(FileUploadLinkType.MED_CASE_INFO_APPLY_RESOLVED.getCode());
                fileUploadInfoDAO.updateByPrimaryKey(fileUploadInfo);
                //然后删除第一个id
                idList.remove(0);
                List<FileUploadInfo> infoList = new ArrayList<>(idList.size());
                idList.forEach(id -> {
                    FileUploadInfo newInfo = JsonUtil.convertValue(fileUploadInfo, FileUploadInfo.class);
                    newInfo.setId(null);
                    newInfo.setLinkId(id);
                    infoList.add(newInfo);
                });
                List<List<FileUploadInfo>> partition = Lists.partition(infoList, configs.getBatchSaveDataLimit());
                partition.forEach(pList -> {
                    fileUploadInfoDAO.batchInsert(pList);
                });
            } catch (Exception e) {
                //记录异常，但是不影响主流程
                log.warn("MediateCaseInfoService.close updateAndInsertUploadInfo fail. fileUploadInfo:{}, idList:{}", fileUploadInfo, idList, e);
            }
        }
    }

    /**
     * 审批后触发修改结案(MQ)
     *
     * @param approvalResultResp approvalResultResp
     */
    public void medCloseAfterApproval(ApprovalResultResp approvalResultResp) {
        if (approvalResultResp == null || StringUtils.isEmpty(approvalResultResp.getApplyNo())) {
            log.warn("MediateCaseInfoService.medCloseAfterApproval approvalResultResp is null or applyNo is empty. approvalResultResp:{}", approvalResultResp);
            return;
        }
        //然后根据applyNo查询申请详情获取详情中的json
        String applyNo = approvalResultResp.getApplyNo();
        ApprovalDetailResp approval = aresPlusFeignClient.getApproval(applyNo);
        if(Objects.isNull(approval) || StringUtils.isEmpty(approval.getData())){
            log.warn("MediateCaseInfoService.medCloseAfterApproval.getApproval approval is null or data is empty. applyNo:{}", applyNo);
            return;
        }
        MedCaseInfoApprovalBo medCaseInfoApprovalBo = JsonUtil.readValue(approval.getData(), MedCaseInfoApprovalBo.class);
        if(Objects.isNull(medCaseInfoApprovalBo)){
            log.warn("MediateCaseInfoService.medCloseAfterApproval json fail. applyNo:{}", applyNo);
            return;
        }
        //因为案件可能从ares过来，那样id就不准确，为了统一性，用medNo获取对应themis中的案件id
        List<String> medNos = medCaseInfoApprovalBo.getCases().stream().map(MedCaseInfoDataBo::getMedNo).collect(Collectors.toList());
        //获取所有案件的id
        List<Long> idList = medCaseInfoDAO.selectIdsByMedNoList(medNos);
        log.info("MediateCaseInfoService.medCloseAfterApproval extracted. resp:{}, medIds:{}", approvalResultResp, idList);
        Pair <String, Long> pair = Pair.of(approval.getApplyRealName(), approval.getApplyUserId());
        transactionalMedService.extracted(approvalResultResp, idList, medCaseInfoApprovalBo.getMedStatusCode(), pair, medCaseInfoApprovalBo.getRemark());
        // 案件结案后，拒绝审批中的留案申请
        this.rejectCaseLeaveApprovalByMedCaseId(idList);
    }

    /**
     * 分发案件
     *
     * @param req This field was generated by MyBatis Generator.
     * @param req This field corresponds to the database column tag_request_log.req
     * @param req req
     */
    public void manualDistribute(MedDistributeReq req) {
        if(req.getCaseCount() == 0 || req.getSumAmount().compareTo(BigDecimal.ZERO) == 0){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "发起手工分案时，案件总数和金额不能为0");
        }
        //再次检查所有案件必须都是已立案
        MedSumDataResp medSumDataResp = checkCaseAndGetSum(req.getQuery(), 1);
        //再对比金额和总数跟前端传入的金额和总数是否一致
        if(!(medSumDataResp.getSumAmount().compareTo(req.getSumAmount()) == 0) || !(medSumDataResp.getCaseCount().compareTo(req.getCaseCount()) == 0)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "【案件信息有变化，请重新确认后，再发起操作！】");
        }
        //获取所以符合条件的案件
        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
        buildMedCaseInfoCriteria(req.getQuery(), criteria);
        criteria.andCaseStatusEqualTo(MedCaseStatus.FILING.getCode());
        List<String> medSerials = medCaseInfoDAO.getMedSerialsByParam(medCaseInfoExample);
        if(CollectionUtils.isEmpty(medSerials)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "【案件信息有变化，请重新确认后，再发起操作！】");
        }
        req.setMedSerials(medSerials);

        //再查一下调解员，剔除系数为0
        UserManageListReq userManageListReq = new UserManageListReq();
        userManageListReq.setUserIds(req.getUserIds());
        userManageListReq.setPage(1);
        userManageListReq.setSize(req.getUserIds().size());
        PageResponse<MedUserManageListResp> medUserList = sysUserService.getMediationUserList(userManageListReq);
        if(medUserList == null || medUserList.getContent().isEmpty()){
            log.info("MediateCaseInfoService.manualDistribute.getMediationUserList is null. userManageListReq:{}", userManageListReq);
            return;
        } else {
            List<Long> idList = medUserList.getContent().stream().map(MedUserManageListResp::getId).collect(Collectors.toList());
            req.setUserIds(idList);
            //再次判断一次，人员是否和案件一致
            MedCaseInfo oneCase = medCaseInfoDAO.getMedCaseInfoByMedSerial(req.getMedSerials().get(0));
            String operatingTenant = medCenterOperatingTenantManager.getOperatingTenantByMedCenter(oneCase.getMedCenterCode());
            userManageListReq.setTenantCode(operatingTenant);
            PageResponse<MedUserManageListResp> againMedUserList = sysUserService.getMediationUserList(userManageListReq);
            if(againMedUserList == null || againMedUserList.getContent().isEmpty()){
                log.info("again MediateCaseInfoService.manualDistribute.getMediationUserList is null. userManageListReq:{}", userManageListReq);
                return;
            } else {
                List<Long> againIdList = againMedUserList.getContent().stream().map(MedUserManageListResp::getId).collect(Collectors.toList());
                if(againIdList.size() != idList.size()){
                    log.info("选择的调解员中有和案件不一致的调解中心 req:{}, idList：{}， againIdList：{}", userManageListReq, idList, againIdList);
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "【选择的调解员中的调解中心有和案件的调解中心不一致，请重新选择！】");
                }
            }
        }
        // 封装规则码实体(虚拟-算法内部通用打印使用)
        RuleCodeModel ruleCode = new RuleCodeModel();
        ruleCode.setRuleCode("MANUAL01");
        // 默认为调解金额类型=逾期类型
        ruleCode.setAmountType(AlgorithmAmountTypeEnum.MEDIATION_APPLY_AMOUNT.getType());
        // 获取当前用户并执行手动分案
        allocatingCaseService.manualDistribute(req, UserContext.get(), ruleCode);
    }

    /**
     * 上传文件到aresPlus
     *
     * @param fileIdEn String
     * @param fileUploadInfo fileUploadInfo
     */
    private Long uploadFileToAresPlus(String fileIdEn, FileUploadInfo fileUploadInfo) {
        byte[] fileBytes = fileService.getOssFileBody(fileUploadInfo.getFilePath());
        if (fileBytes == null || fileBytes.length == 0) {
            log.warn("uploadFileToAresPlus:文件获取不到对应oss文件数据！fileIdEn：{}", fileIdEn);
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), "文件上传到aresplus失败！");
        }
        ApprovalUploadFileReq approvalUploadFileReq = new ApprovalUploadFileReq();
        approvalUploadFileReq.setFile(fileBytes);
        approvalUploadFileReq.setFileName(fileUploadInfo.getFileName());
        ApprovalUploadFileResp approvalUploadFileResp = null;
        try {
            approvalUploadFileResp = aresPlusFeignClient.uploadFile(approvalUploadFileReq);
        } catch (Exception e) {
            log.warn("uploadFileToAresPlus:文件上传到aresplus失败！fileIdEn：{}", fileIdEn, e);
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), "文件上传到aresplus失败！");
        }
        if(Objects.isNull(approvalUploadFileResp)){
            log.warn("uploadFileToAresPlus:文件获取不到对应oss文件数据！fileIdEn：{}", fileIdEn);
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), "文件上传到aresplus失败！");
        }
        return approvalUploadFileResp.getFileId();
    }

    /**
     * 构建查询条件
     *
     * @param req MediateCaseInfoQueryReq
     * @param criteria Criteria
     */
    private void buildMedCaseInfoCriteria(MediateCaseInfoQueryReq req, MedCaseInfoExample.Criteria criteria) {
        if(CollectionUtils.isNotEmpty(req.getCaseStatus())){
            criteria.andCaseStatusIn(req.getCaseStatus());
        }
        if(StringUtils.isNotEmpty(req.getMedNo())){
            criteria.andMedNoEqualTo(req.getMedNo());
        }
        if(StringUtils.isNotEmpty(req.getApplyName())){
            criteria.andApplyNameLike(Constants.LIKE + req.getApplyName() + Constants.LIKE);
        }
        if(StringUtils.isNotEmpty((req.getRespondentName()))){
            criteria.andRespondentNameEqualTo(req.getRespondentName());
        }
        List<String> channelCustNs = req.getChannelCustNs();
        if(CollectionUtils.isNotEmpty(channelCustNs)){
            if(channelCustNs.size() > 100){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "查询条件中客户唯一标识不能超过100个！");
            }
            criteria.andChannelCustNoIn(channelCustNs);
        }
        if(CollectionUtils.isNotEmpty(req.getMedStatus())){
            criteria.andMedStatusIn(req.getMedStatus());
        }
        if(StringUtils.isNotEmpty(req.getMedOperatorName())){
            criteria.andMedOperatorNameEqualTo(req.getMedOperatorName());
        }
        if(CollectionUtils.isNotEmpty(req.getAllotStatus())){
            criteria.andAllotStatusIn(req.getAllotStatus());
        }
        if(req.getMedMoneyMin() != null){
            criteria.andMedMoneyGreaterThanOrEqualTo(req.getMedMoneyMin());
        }
        if(req.getMedMoneyMax() != null){
            criteria.andMedMoneyLessThanOrEqualTo(req.getMedMoneyMax());
        }
        if(req.getMedAcceptDateStart() != null){
            criteria.andMedAcceptDateGreaterThanOrEqualTo(req.getMedAcceptDateStart());
        }
        if(req.getMedAcceptDateEnd() != null){
            criteria.andMedAcceptDateLessThanOrEqualTo(req.getMedAcceptDateEnd());
        }
        if(req.getMedFilingDateStart() != null){
            criteria.andMedFilingDateGreaterThanOrEqualTo(req.getMedFilingDateStart());
        }
        if(req.getMedFilingDateEnd() != null){
            criteria.andMedFilingDateLessThanOrEqualTo(req.getMedFilingDateEnd());
        }
        if(req.getMedExpiryDateStart() != null){
            criteria.andMedExpiryDateGreaterThanOrEqualTo(req.getMedExpiryDateStart());
        }
        if(req.getMedExpiryDateEnd() != null){
            criteria.andMedExpiryDateLessThanOrEqualTo(req.getMedExpiryDateEnd());
        }
        if (StringUtils.isNotEmpty(req.getMedCenterCode())) {
            criteria.andMedCenterCodeEqualTo(req.getMedCenterCode());
        }
        //数据权限
        List<Long> dataAuthUserId = sysRoleDataAuthManger.getDataAuthUserId();
        if(CollectionUtils.isNotEmpty(dataAuthUserId)){
            criteria.andMedOperatorIdIn(sysRoleDataAuthManger.getDataAuthUserId());
        }
    }

    /**
     * 批量更新已分配案件记录信息
     * @param caseInfos 案件记录信息
     */
    public void batchUpdateAllocatedInfo(List<MedCaseInfo> caseInfos) {
        if (caseInfos == null || caseInfos.size() == 0) {
            //没有数据就跳出
            return;
        }
        int batchSize = 300;
        int start = 0;
        int size = batchSize;
        do {
            if (caseInfos.size() - start < size) {
                //不足300数量，重新计算size
                size = caseInfos.size() - start;
            }
            List<MedCaseInfo> subList = caseInfos.subList(start, start + size);
            try {
                medCaseInfoDAO.batchUpdateAllocatedInfo(subList);
            } catch (Exception e) {
                log.error("批量更新案件信息失败，开始单个更新");
                subList.stream().forEach(caseInfo -> {
                    List<MedCaseInfo> temp = new ArrayList<MedCaseInfo>();
                    temp.add(caseInfo);
                    medCaseInfoDAO.batchUpdateAllocatedInfo(temp);
                });
            }
            start += size;
        } while (start < caseInfos.size());
    }

    /**
     * 获取案件总金额和案件数量
     *
     * @param req MedSumDataReq
     * @param type 类型
     * @return MedSumDataResp
     */
    public MedSumDataResp checkCaseAndGetSum(MediateCaseInfoQueryReq req, Integer type) {
        //结案的话，需要状态为以立案
        MedCaseInfoExample checkExample = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria checkcriteria = checkExample.createCriteria();
        buildMedCaseInfoCriteria(req, checkcriteria);
        List<MedCaseInfo> medCaseInfos = medCaseInfoDAO.selectByExample(checkExample);
        if(CollectionUtils.isEmpty(medCaseInfos)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "此查询条件下没有案件！");
        }
        int allCount = medCaseInfos.size();
        //0是结案，1是手工分案
        if(0 == type){
            List<MedCaseInfo> filterList = medCaseInfos.stream().filter(medCaseInfo -> MedCaseStatus.FILING.getCode().equals(medCaseInfo.getCaseStatus())).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(filterList) || allCount != filterList.size()){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件状态校验不通过，存在非“已立案”状态案件！");
            }
        } else {
            List<MedCaseInfo> filterList = medCaseInfos.stream().filter(medCaseInfo -> {
                String caseStatus = medCaseInfo.getCaseStatus();
                if(MedCaseStatus.FILING.getCode().equals(caseStatus)){
                    return true;
                }
                return false;
            }).collect(Collectors.toList());
            if(CollectionUtils.isEmpty(filterList) || allCount != filterList.size()){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件状态校验不通过，存在非“已立案”状态案件！");
            }
            //如果查询条件中没有medCode，还需要判断medCode是否为同一个
            if(StringUtils.isNotEmpty(req.getMedCenterCode())){
                String medCenterCode = medCaseInfos.get(0).getMedCenterCode();
                boolean allMatch = medCaseInfos.stream()
                        .allMatch(info -> medCenterCode.equals(info.getMedCenterCode()));
                if (!allMatch) {
                    //说明案件的调解中心不一样
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件所属校验不通过，存在不同调解中心的案件！");
                }
            }
        }

        BigDecimal sumAmount =  medCaseInfos.stream().map(MedCaseInfo::getMedMoney).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        String applyName = medCaseInfos.stream().map(MedCaseInfo::getApplyName).distinct().collect(Collectors.joining(","));
        long count = medCaseInfos.stream().filter(medCaseInfo -> MedAllotStatusEnum.ALLOT.getCode().equals(medCaseInfo.getAllotStatus())).count();

        return MedSumDataResp.builder().sumAmount(sumAmount).caseCount(allCount).applyName(applyName).caseAllotCount(count).build();
    }

    /**
     * 调解案件池-留案统计
     *
     * @param req req
     * @return MedLeaveCountResp
     */
    public MedLeaveCountResp caseLeaveCount(MedCaseLeaveCountReq req) {
        // 构建案件池查询条件
        MedCaseInfoExample medCaseInfoExample = this.buildCasePoolQuery(req);
        // 查询案件池
        List<MedCaseInfo> medCaseInfoList;
        int pageSize = MAX_LEAVE_CASE + 1;
        try (Page<MedCaseInfo> ignored = PageHelper.startPage(1, pageSize)) {
            medCaseInfoList = medCaseInfoDAO.selectByExample(medCaseInfoExample);
        }
        // 校验并统计
        return this.caseLeaveCheckAndCount(medCaseInfoList);
    }

    /**
     * 调解案件池-留案
     *
     * @param req req
     */
    public void tryCaseLeaveSubmit(MedCaseLeaveReq req) {
        // 当前用户
        SysUserBO sysUserBO = UserContext.get();
        Long userId = sysUserBO.getUserId();
        // lock
        String key = RedisLockKey.MED_CASE_INFO_LEAVE.getCode() + userId;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            throw new CjjClientException(ResponseCode.REPEAT_ERROR.getCode(), ResponseCode.REPEAT_ERROR.getMsg());
        }
        try {
            this.caseLeaveSubmit(req);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 调解案件池-留案
     *
     * @param req req
     */
    public void caseLeaveSubmit(MedCaseLeaveReq req) {
        // 构建案件池查询条件
        MedCaseInfoExample medCaseInfoExample = this.buildCasePoolQuery(req);
        // 查询案件池
        List<MedCaseInfo> medCaseInfoList;
        int pageSize = MAX_LEAVE_CASE + 1;
        try (Page<MedCaseInfo> ignored = PageHelper.startPage(1, pageSize)) {
            medCaseInfoList = medCaseInfoDAO.selectByExample(medCaseInfoExample);
        }
        // 提交校验
        MedLeaveCountResp medLeaveCountResp = this.caseLeaveSubmitCheck(req, medCaseInfoList);
        // 审批内容
        MedCaseLeaveApprovalBO data = this.assembleMedCaseLeaveApprovalBo(req, medLeaveCountResp, medCaseInfoList);
        // 发起审批
        SysUserBO sysUserBO = UserContext.get();
        Long userId = sysUserBO.getUserId();
        ApprovalCreateReq approvalCreateReq = new ApprovalCreateReq();
        approvalCreateReq.setApplyCategory(ApplyCategory.MEDIATION_LEAVE.name());
        approvalCreateReq.setApplyUserId(userId);
        approvalCreateReq.setData(JsonUtil.writeValueAsString(data));
        ApprovalResultResp resp = approvalService.createAndAutoApproval(approvalCreateReq);
        if (resp == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "发起留案审批失败");
        }
        String applyNo = resp.getApplyNo();
        if (StringUtils.isBlank(applyNo)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "发起留案审批失败");
        }
        // 插入留案记录
        List<MedLeaveRecord> medLeaveRecordList = this.assembleMedLeaveRecordBO(req, applyNo, medCaseInfoList);
        medCaseInfoManager.addCaseLeaveRecord(medLeaveRecordList);
        // 审批后
        this.tryCaseLeaveAfterApproval(resp);
    }

    /**
     * 拒绝审批中留案申请
     *
     * @param medCaseIdList 调解案件Id
     */
    public void rejectCaseLeaveApprovalByMedCaseId(List<Long> medCaseIdList) {
        // 查询已结案、已过期的案件
        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        medCaseInfoExample.createCriteria()
                .andIdIn(medCaseIdList)
                .andCaseStatusIn(Arrays.asList(MedCaseStatus.RESOLVED.getCode(), MedCaseStatus.EXPIRED.getCode()));
        List<String> medSerialNotFilingList = medCaseInfoDAO.getMedSerialsByParam(medCaseInfoExample);
        if (CollectionUtils.isEmpty(medSerialNotFilingList)) {
            return;
        }
        // 拒绝审批中留案申请
        this.rejectCaseLeaveApproval(medSerialNotFilingList);
    }

    /**
     * 拒绝审批中留案申请
     *
     * @param medSerialList 调解流水号
     */
    public void rejectCaseLeaveApprovalByMedSerial(List<String> medSerialList) {
        // 查询已结案、已过期的案件
        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        medCaseInfoExample.createCriteria()
                .andMedSerialIn(medSerialList)
                .andCaseStatusIn(Arrays.asList(MedCaseStatus.RESOLVED.getCode(), MedCaseStatus.EXPIRED.getCode()));
        List<String> medSerialNotFilingList = medCaseInfoDAO.getMedSerialsByParam(medCaseInfoExample);
        if (CollectionUtils.isEmpty(medSerialNotFilingList)) {
            return;
        }
        // 拒绝审批中留案申请
        this.rejectCaseLeaveApproval(medSerialNotFilingList);
    }

    /**
     * 拒绝审批中留案申请
     *
     * @param medSerialList 调解流水号
     */
    public void rejectCaseLeaveApproval(List<String> medSerialList) {
        // 查询对应案件的留案申请(审批中)
        List<MedLeaveRecord> allMedLeaveRecordList = medLeaveRecordDAO.selectByMedSerialAndStatus(medSerialList, ApplyStatus.PROCESSING.getCode());
        if (CollectionUtils.isEmpty(allMedLeaveRecordList)) {
            // 无需处理
            return;
        }
        // 案件流水号
        Set<String> medSerialNotFilingSet = new HashSet<>(medSerialList);
        // by 审批号汇总
        Map<String, List<MedLeaveRecord>> medLeaveRecordMap = allMedLeaveRecordList.stream().collect(Collectors.groupingBy(MedLeaveRecord::getApprovalNo));
        medLeaveRecordMap.forEach((approvalNo, medLeaveRecordList) -> {
            // 拒绝对应留案审批(审批中)下的调解案件留案申请
            // 加锁
            String key = RedisLockKey.LAW_CASE_LEAVE.getCode() + approvalNo;
            boolean isLock = distributedLock.tryLock(key);
            if (!isLock) {
                log.info("tryLock fail,approvalNo:{}", approvalNo);
                return;
            }
            try {
                // 不需要拒绝的留案申请（审批中）调解流水号
                List<String> medSerialNeedLeaveList = new ArrayList<>();
                // 需要拒绝的留案申请记录Id
                List<Long> medLeaveRecordIdNeedRejectList = new ArrayList<>();
                medLeaveRecordList.forEach(medLeaveRecord -> {
                    // 是否需要拒绝留案申请
                    Long id = medLeaveRecord.getId();
                    String medSerial = medLeaveRecord.getMedSerial();
                    if (medSerialNotFilingSet.contains(medSerial)) {
                        medLeaveRecordIdNeedRejectList.add(id);
                    } else {
                        medSerialNeedLeaveList.add(medSerial);
                    }
                });
                // 留案记录更新
                medCaseInfoManager.updateMedLeaveRecord(medLeaveRecordIdNeedRejectList, ApplyStatus.PROCESSING.getCode(),
                        ApplyStatus.REJECT.getCode(), Constants.SYSTEM);
                // 留案日期
                Date medLeaveDate = medLeaveRecordList.get(0).getMedLeaveDate();
                // 留案说明
                String reason = medLeaveRecordList.get(0).getReason();
                // 查询该审批下，需要留案的调解案件
                List<MedCaseInfo> medCaseInfoList = CollectionUtils.isEmpty(medSerialNeedLeaveList) ? Collections.emptyList()
                        : medCaseInfoDAO.selectSimpleByMedSerial(medSerialNeedLeaveList);
                // 更新审批
                ApprovalUpdateReq approvalUpdateReq = new ApprovalUpdateReq();
                approvalUpdateReq.setApplyNo(approvalNo);
                // 审批内容
                MedCaseLeaveApprovalBO data = this.assembleMedCaseLeaveApprovalBo(medLeaveDate, reason, medCaseInfoList);
                approvalUpdateReq.setData(JsonUtil.writeValueAsString(data));
                approvalService.updateApprove(approvalUpdateReq);
                // 是否该申请下，所有案件都不是已立案
                boolean isAllReject = CollectionUtils.isEmpty(medSerialNeedLeaveList);
                if (isAllReject) {
                    // 拒绝该审批申请
                    ApprovalRejectReq rejectReq = new ApprovalRejectReq();
                    rejectReq.setApplyNo(approvalNo);
                    approvalService.rejectApproval(rejectReq);
                }
            } catch (Exception e) {
                log.error("error,approvalNo:{}", approvalNo, e);
            } finally {
                distributedLock.unlock(key);
            }
        });
    }

    /**
     * 留案-审批后
     *
     * @param resp resp
     */
    public void tryCaseLeaveAfterApproval(ApprovalResultResp resp) {
        String applyCategory = resp.getApplyCategory();
        if (!ApplyCategory.MEDIATION_LEAVE.name().equals(applyCategory)) {
            log.error("not med leave case,resp:{}", resp);
            return;
        }
        // 是否审批中
        ApplyStatus applyStatus = ApplyStatus.getByApprovalStatus(resp.getApplyStatus());
        if (ApplyStatus.PROCESSING.equals(applyStatus)) {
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
        MedCaseLeaveApprovalBO medCaseLeaveApprovalBO = JsonUtil.readValue(data, new TypeReference<MedCaseLeaveApprovalBO>() {
        });
        if (medCaseLeaveApprovalBO == null) {
            log.error("medCaseLeaveApprovalBO is null,resp:{},data:{}", resp, data);
            return;
        }
        String applyRealName = approvalDetailResp.getApplyRealName();
        String key = RedisLockKey.LAW_CASE_LEAVE.getCode() + applyNo;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("tryLock fail,applyNo:{}", applyNo);
            return;
        }
        try {
            // 拒绝
            if (ApplyStatus.REJECT.equals(applyStatus)) {
                medCaseInfoManager.caseLeaveWhenApprovalReject(applyNo, medCaseLeaveApprovalBO);
                return;
            }
            // 通过
            if (ApplyStatus.PASS.equals(applyStatus)) {
                this.caseLeaveWhenApprovalPass(applyNo, applyRealName);
            }
        } catch (Exception e) {
            log.error("error,applyNo:{}", applyNo, e);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 调解案件留案
     *
     * @param medNo         调解案号
     * @param medLeaveDate  留案日期
     * @param applyRealName 申请人
     */
    public void caseLeave(String medNo, Date medLeaveDate, String applyRealName) {
        // 查询案件
        MedCaseInfo medCaseInfo = medCaseInfoDAO.selectByMedNoAndStatus(medNo, MedCaseStatus.FILING.getCode());
        if (medCaseInfo == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "案件不存在！");
        }
        // 流水
        MedCaseTurnRecord medCaseTurnRecord = this.assembleMedLeaveCaseTurnRecord(medCaseInfo, applyRealName, medLeaveDate);
        medCaseInfoManager.caseLeave(medCaseInfo, medCaseTurnRecord, medLeaveDate);
    }

    /**
     * 调解案件留案审批通过后
     *
     * @param approvalNo    审批号
     * @param applyRealName 申请人
     */
    private void caseLeaveWhenApprovalPass(String approvalNo, String applyRealName) {
        // 查询留案记录
        List<MedLeaveRecord> medLeaveRecordList = medLeaveRecordDAO.selectByApprovalNoAndStatus(approvalNo, ApplyStatus.PROCESSING.getCode());
        if (org.springframework.util.CollectionUtils.isEmpty(medLeaveRecordList)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "留案记录缺失！");
        }
        // 留案记录Id
        List<Long> leaveRecordIdList = new ArrayList<>(medLeaveRecordList.size());
        // 调解案件流水号
        List<String> medSerialList = new ArrayList<>(medLeaveRecordList.size());
        // 调解案件号
        List<String> medNoList = new ArrayList<>(medLeaveRecordList.size());
        // 留案时间
        Date medLeaveDate = medLeaveRecordList.get(0).getMedLeaveDate();
        medLeaveRecordList.forEach(medLeaveRecord -> {
            leaveRecordIdList.add(medLeaveRecord.getId());
            medSerialList.add(medLeaveRecord.getMedSerial());
            medNoList.add(medLeaveRecord.getMedNo());
        });
        // 案件更新条件
        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        medCaseInfoExample.createCriteria().andMedSerialIn(medSerialList);
        List<MedCaseInfo> medCaseInfoList = medCaseInfoDAO.selectByExample(medCaseInfoExample);
        // 流水
        List<MedCaseTurnRecord> medCaseTurnRecordList = medCaseInfoList.stream().map(medCaseInfo ->
                this.assembleMedLeaveCaseTurnRecord(medCaseInfo, approvalNo, applyRealName, medLeaveDate)
        ).collect(Collectors.toList());
        medCaseInfoManager.caseLeaveWhenApprovalPass(leaveRecordIdList, medNoList, medSerialList, medCaseTurnRecordList, medLeaveDate);
        log.info("leave case pass,approvalNo:{}", approvalNo);
    }

    /**
     * 根据身份证号获取列表
     * @param req ListByIdCardReq
     * @return CommonResp<List < SelectMedCaseInfoResp>>
     */
    public List<SelectMedCaseInfoResp> listByIdCard(ListByIdCardReq req) {
        //先验证验证码
        vcodeService.verifyVCode(req.getVcodeReq());
        //增加身份证号查询接口的校验
        List<MedCaseInfo> medCaseInfos = checkListByIdCardParam(req);
        return getSelectMedCaseInfoResps(medCaseInfos);
    }

    /**
     * 校验身份证号获取列表的参数
     * @param req ListByIdCardReq
     * @return List<MedCaseInfo>
     */
    private List<MedCaseInfo> checkListByIdCardParam(ListByIdCardReq req) {
        //验证身份证号和姓名是否匹配
        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
        criteria.andRespondentIdCardEqualTo(req.getRespondentIdCard())
                .andMedCenterCodeEqualTo(req.getMedCenterCode())
                .andRespondentNameEqualTo(req.getRespondentName())
                .andCaseStatusNotEqualTo(MedCaseStatus.AUDIT.getCode());
        List<MedCaseInfo> medCaseInfos = medCaseInfoDAO.selectByExample(medCaseInfoExample);
        if(CollectionUtils.isEmpty(medCaseInfos)){
            throw new CjjClientException(ResponseCode.ID_CARD_AND_PHONE_MATCH_ERROR.getCode(), ResponseCode.ID_CARD_AND_PHONE_MATCH_ERROR.getMsg());
        }
        //检查这批案件中的手机号是否匹配
        List<MedCaseInfo> list = medCaseInfos.stream()
                .filter(medCaseInfo -> {
                    // 调解案件号
                    String medNo = medCaseInfo.getMedNo();
                    // 调解案件状态
                    String caseStatus = medCaseInfo.getCaseStatus();
                    // 尝试发送调解案件查询消息
                    this.trySendCaseSearchMsg(medNo, caseStatus);
                    // 是否匹配
                    return medCaseInfo.getRespondentPhone().equals(req.getRespondentPhone());
                })
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(list)){
            throw new CjjClientException(ResponseCode.PHONE_MATCH_ERROR.getCode(), ResponseCode.PHONE_MATCH_ERROR.getMsg());
        }
        return list;
    }

    /**
     * 根据案件号获取列表
     * @param req ListByIdCardReq
     * @return CommonResp<List < SelectMedCaseInfoResp>>
     */
    public List<SelectMedCaseInfoResp> listByMedNo(ListByCaseNoReq req) {
        //先验证验证码
        vcodeService.verifyVCode(req.getVcodeReq());
        //验证案件号是否匹配
        List<MedCaseInfo> medCaseInfos = checkListByMedNoParam(req);
        return getSelectMedCaseInfoResps(medCaseInfos);
    }

    /**
     * 校验案件号获取列表的参数
     * @param req ListByIdCardReq
     */
    private List<MedCaseInfo> checkListByMedNoParam(ListByCaseNoReq req) {
        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
        criteria.andMedNoEqualTo(req.getMedNo())
                .andMedCenterCodeEqualTo(req.getMedCenterCode())
                .andCaseStatusNotEqualTo(MedCaseStatus.AUDIT.getCode());
        List<MedCaseInfo> medCaseInfos = medCaseInfoDAO.selectByExample(medCaseInfoExample);
        if(CollectionUtils.isEmpty(medCaseInfos)){
            throw new CjjClientException(ResponseCode.MED_NO_MATCH_ERROR.getCode(), ResponseCode.MED_NO_MATCH_ERROR.getMsg());
        }

        //检查这批案件中的手机号是否匹配
        List<MedCaseInfo> list = medCaseInfos.stream()
                .filter(medCaseInfo -> {
                    // 调解案件号
                    String medNo = medCaseInfo.getMedNo();
                    // 调解案件状态
                    String caseStatus = medCaseInfo.getCaseStatus();
                    // 尝试发送调解案件查询消息
                    this.trySendCaseSearchMsg(medNo, caseStatus);
                    // 是否匹配
                    return medCaseInfo.getRespondentPhone().equals(req.getRespondentPhone());
                })
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(list)){
            throw new CjjClientException(ResponseCode.PHONE_MATCH_ERROR.getCode(), ResponseCode.PHONE_MATCH_ERROR.getMsg());
        }
        return list;
    }

    /**
     * 根据medCaseInfos转换SelectMedCaseInfoResp
     * @param medCaseInfos 调解案件列表
     * @return List<SelectMedCaseInfoResp> 转换后的列表
     */
    private List<SelectMedCaseInfoResp> getSelectMedCaseInfoResps(List<MedCaseInfo> medCaseInfos) {
        if(CollectionUtils.isEmpty(medCaseInfos)){
            return new ArrayList<>();
        }
        return medCaseInfos.stream().map(medCaseInfo -> {
            SelectMedCaseInfoResp resp = medicationInfoConverter.medCaseInfo2SelectMedCaseInfoResp(medCaseInfo);
            // 证件地址存储在客户信息表，需单独查询后回填到响应对象
            MedCustInfo medCustInfo = medCustInfoDAO.getMedCustInfoByMedSerial(medCaseInfo.getMedSerial());
            if (Objects.nonNull(medCustInfo)) {
                resp.setRespondentIdAddress(medCustInfo.getRespondentIdAddress());
            }
            MedContractInfo medContractInfo = medContractInfoService.getOneByMedSerial(medCaseInfo.getMedSerial());
            if (Objects.nonNull(medContractInfo) && checkContractStatus(medContractInfo.getContractStatus())) {
                resp.setMedContract(true);

                //获取随机数当做随机码
                String uuid = StringConvertUtil.getUUID();
                //添加到redis中，当做请求的验证码
                String key = RedisCacheKey.THEMIS_VCODE_SEND_TIME_LIMIT.concat(uuid);
                stringStringRedisClient.getRedisOps().opsForValue().set(key, medCaseInfo.getMedSerial(), RedisCacheConfig.THEMIS_GET_MED_CONTRACT_KEY.getExpire(), RedisCacheConfig.THEMIS_GET_MED_CONTRACT_KEY.getTimeUnit());
                resp.setAuthCode(uuid);
            }
            return resp;
        }).collect(Collectors.toList());
    }

    /**
     * 根据medSerial获取MedCaseInfo
     * @param medSerial  medSerial
     * @return MedCaseInfo
     */
    private MedCaseInfo getOneByMedSerial(String medSerial) {
        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
        criteria.andMedSerialEqualTo(medSerial);
        List<MedCaseInfo> medCaseInfos = medCaseInfoDAO.selectByExample(medCaseInfoExample);
        return CollectionUtils.isEmpty(medCaseInfos) ? null : medCaseInfos.get(0);
    }

    /**
     * 官网获取文件
     *
     * @param medSerial    调解案件流水号
     * @param authCode     authCode
     * @param logOperation 日志
     * @param medCode      调解中心Code
     * @return ResponseEntity<?>
     * @throws IOException e
     */
    public ResponseEntity<?> officialWebGetFile(String medSerial, String authCode, LogOperation logOperation, String medCode) throws IOException {
        //根据authCode获取redis中的数据是不是medSerial
        String key = RedisCacheKey.THEMIS_VCODE_SEND_TIME_LIMIT.concat(authCode);
        String redisMedSerial = stringStringRedisClient.getRedisOps().opsForValue().get(key);
        if(StringUtils.isEmpty(redisMedSerial) || !redisMedSerial.equals(medSerial)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "查询失败！");
        }
        return getFile(medSerial, logOperation, medCode);
    }

    /**
     * 根据medSerial获取案件详情
     * @param medSerial medSerial
     * @return MedCaseCloseDetailResp
     */
    public MedCaseCloseDetailResp getCaseCloseDetail(String medSerial) {
        MedCaseInfo medCaseInfo = this.getOneByMedSerial(medSerial);
        if(Objects.isNull(medCaseInfo)){
            throw new CjjClientException(ResponseCode.MED_CASE_INFO_IS_NULL.getCode(), ResponseCode.MED_CASE_INFO_IS_NULL.getMsg());
        }
        MedCaseStatus medCaseStatus = MedCaseStatus.getByCode(medCaseInfo.getCaseStatus());
        if(Objects.isNull(medCaseStatus) || !medCaseStatus.getCode().equals(MedCaseStatus.RESOLVED.getCode())){
            throw new CjjClientException(ResponseCode.MED_CASE_INFO_IS_NOT_FILING.getCode(), ResponseCode.MED_CASE_INFO_IS_NOT_FILING.getMsg());
        }
        MedCaseCloseDetailResp medCaseCloseDetailResp = medicationInfoConverter.medCaseInfo2MedCaseCloseDetailResp(medCaseInfo);
        String resolvedWay = medCaseCloseDetailResp.getResolvedWay();
        if(ResolvedWayEnum.MANUAL_CLOSING.getCode().equals(resolvedWay)){
            FileUploadInfo fileUploadInfo = fileService.getOneByLinkTypeAndLinkId(FileUploadLinkType.MED_CASE_INFO_APPLY_RESOLVED.getCode(), medCaseInfo.getId());
            if(Objects.nonNull(fileUploadInfo)){
                Long uploadInfoId = fileUploadInfo.getId();
                String idEn = enAndDecryptionManager.encryptFileId(uploadInfoId);
                FileUploadInfoResp build = FileUploadInfoResp.builder()
                        .fileName(fileUploadInfo.getFileName())
                        .filePath(fileUploadInfo.getFilePath())
                        .fileId(uploadInfoId)
                        .fileIdEn(idEn)
                        .bizType(fileUploadInfo.getBizType())
                        .createdBy(fileUploadInfo.getCreatedBy())
                        .createdAt(fileUploadInfo.getCreatedAt())
                        .build();
                medCaseCloseDetailResp.setFile(build);
            }
        }
        return medCaseCloseDetailResp;
    }

    /**
     * 根据策略结果，按需对案件结案
     *
     * @param medCaseStrategyResolvedResultList 策略结案结果的列表
     */
    public void resolveCaseByStrategyResult(List<MedCaseStrategyResolvedResult> medCaseStrategyResolvedResultList) {
        // 需要结案的案件条件
        Predicate<MedCaseStrategyResolvedResult> isNeedSolvedPredicate = medCaseStrategyResolvedResult -> ResolvedResult.SUCCESS.getCode().equals(medCaseStrategyResolvedResult.getResolvedResult())
                || ResolvedResult.FAIL.getCode().equals(medCaseStrategyResolvedResult.getResolvedResult());
        // 需要结案的案件流水号
        List<String> medSerialList = medCaseStrategyResolvedResultList.stream()
                .filter(isNeedSolvedPredicate)
                .map(MedCaseStrategyResolvedResult::getMedSerial)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(medSerialList)) {
            // 无需结案
            log.info("no data need to resolve case,size:{}", medCaseStrategyResolvedResultList.size());
            return;
        }
        // 查询Db案件信息
        List<MedCaseInfo> dbMedCaseInfoSimpleList = medCaseInfoDAO.selectSimpleByMedSerial(medSerialList);
        if (CollectionUtils.isEmpty(dbMedCaseInfoSimpleList)) {
            // 查无数据
            log.error("select no data by medSerial,medSerialList:{}", medSerialList);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "数据异常，请检查案件是否存在！");
        }
        Map<String, MedCaseInfo> medSerialAndCaseInfoDbMap = dbMedCaseInfoSimpleList.stream()
                .collect(Collectors.toMap(MedCaseInfo::getMedSerial, medCaseInfo -> medCaseInfo, (k1, k2) -> k2));
        // 分组数据：需要结案的案件，按照结案结果+说明进行分组，批量处理
        Map<String, Map<String, List<MedCaseStrategyResolvedResult>>> resolvedResultAndMsgAndListMap = medCaseStrategyResolvedResultList.stream()
                .filter(isNeedSolvedPredicate)
                .collect(Collectors.groupingBy(MedCaseStrategyResolvedResult::getResolvedResult, Collectors.groupingBy(MedCaseStrategyResolvedResult::getResolvedMsg)));
        // 处理失败的调解案件
        List<Long> failMedCaseStrategyResolvedResultIdList = new ArrayList<>();
        // 遍历处理
        resolvedResultAndMsgAndListMap.forEach((resolvedResult, resolvedMsgMap) -> {
            resolvedMsgMap.forEach((resolvedMsg, list) -> {
                try {
                    // 小批量结案
                    this.resolveCaseByStrategyResult(resolvedResult, resolvedMsg, list, medSerialAndCaseInfoDbMap);
                } catch (Exception e) {
                    // 加入的失败队列
                    failMedCaseStrategyResolvedResultIdList.addAll(list.stream().map(MedCaseStrategyResolvedResult::getId).collect(Collectors.toList()));
                    // 处理失败的，不在更新策略结案结果，等待下一轮次调度
                    log.error("error,resolvedResult:{},resolvedMsg:{}", resolvedResult, resolvedMsg, e);
                }
            });
        });
        // 移除失败的案件
        medCaseStrategyResolvedResultList.removeIf(medCaseStrategyResolvedResult -> failMedCaseStrategyResolvedResultIdList.contains(medCaseStrategyResolvedResult.getId()));
        // 案件结案后，拒绝审批中的留案申请
        this.rejectCaseLeaveApprovalByMedSerial(medSerialList);
    }

    /**
     * 根据策略结果，对案件结案
     *
     * @param resolvedResult            策略结果结果
     * @param resolvedMsg               策略结案说明
     * @param list                      策略结果结果list
     * @param medSerialAndCaseInfoDbMap 调解案件db数据
     */
    public void resolveCaseByStrategyResult(String resolvedResult, String resolvedMsg,
                                            List<MedCaseStrategyResolvedResult> list, Map<String, MedCaseInfo> medSerialAndCaseInfoDbMap) {
        // 获取调解状态
        MediateStatus mediateStatus = ResolvedResult.getMediateStatusByCode(resolvedResult);
        if (mediateStatus == null) {
            log.info("resolvedResult unknown,resolvedResult:{}", resolvedResult);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "数据异常，请检查策略输出结案状态是否正常！");
        }
        String medStatus = mediateStatus.getCode();
        // 更新调解案件号
        List<String> medNoList = new ArrayList<>(list.size());
        // 更新案件列表
        List<MedCaseInfo> medCaseInfoUpdateList = new ArrayList<>(list.size());
        // 新增案件流水列表
        List<MedCaseTurnRecord> medCaseTurnRecordInsertList = new ArrayList<>(list.size());
        Date now = new Date();
        // 当前小批量处理
        list.forEach(medCaseStrategyResolvedResult -> {
            // 获取db对应调解案件
            String medSerial = medCaseStrategyResolvedResult.getMedSerial();
            MedCaseInfo medCaseInfoDb = medSerialAndCaseInfoDbMap.get(medSerial);
            if (medCaseInfoDb == null) {
                // 查无数据
                log.error("select no data by medSerial,medSerial:{}", medSerial);
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "数据异常，请检查案件是否存在！");
            }
            Long id = medCaseInfoDb.getId();
            medNoList.add(medCaseInfoDb.getMedNo());
            // 更新案件数据
            MedCaseInfo updateMedCaseInfo = new MedCaseInfo();
            updateMedCaseInfo.setId(id);
            // 操作人
            updateMedCaseInfo.setResolvedOperatorId(0L);
            updateMedCaseInfo.setResolvedOperatorName(Constants.SYSTEM);
            // 结案信息
            updateMedCaseInfo.setResolvedDate(now);
            updateMedCaseInfo.setResolvedMsg(resolvedMsg);
            updateMedCaseInfo.setResolvedWay(ResolvedWayEnum.AUTO_CLOSING.getCode());
            updateMedCaseInfo.setCaseStatus(MedCaseStatus.RESOLVED.getCode());
            updateMedCaseInfo.setMedStatus(medStatus);
            medCaseInfoUpdateList.add(updateMedCaseInfo);
            // 新增结案流水
            MedCaseTurnRecord medCaseTurnRecord = medCaseTurnRecordConverter.MedCaseInfo2MedCaseTurnRecord(medCaseInfoDb);
            medCaseTurnRecord.setTurnType(MedCaseTurnRecordTurnTypeE.TURN_OUT.getCode());
            medCaseTurnRecord.setAction(MedCaseTurnRecordActionE.MEDIATION_CLOSE.getCode());
            medCaseTurnRecord.setOperatorName(Constants.SYSTEM);
            // 新增流水表
            Long medOperatorId = medCaseInfoDb.getMedOperatorId();
            if (Objects.nonNull(medOperatorId)) {
                String deptName = systemBasisFeignClient.selectDeptNameByUserId(medOperatorId).getBody();
                medCaseTurnRecord.setDeptName(deptName);
            }
            medCaseTurnRecordInsertList.add(medCaseTurnRecord);
        });
        // 更新作业系统案件信息
        MedCaseUpdateStatusReq req = new MedCaseUpdateStatusReq();
        req.setMedStatus(medStatus);
        req.setCaseStatus(MedCaseStatus.RESOLVED.getCode());
        req.setMedNos(medNoList);
        req.setApplyResult(resolvedMsg);
        // 操作人信息
        req.setOperatorId(0L);
        req.setOperatorRealName(Constants.SYSTEM);
        // 调用feign
        Boolean result = caseInfoFeignClient.medCaseUpDateStatus(req);
        // 判断是否成功
        if (null == result || !result) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "作业系统调解案件结案更新失败，请检查后重试！");
        }
        // 更新Themis系统案件信息
        // 更新案件信息
        medCaseInfoDAO.batchUpdateSelectiveByIdAndStatus(medCaseInfoUpdateList, MedCaseStatus.FILING.getCode());
        // 新增流水
        medCaseTurnRecordDAO.batchInsertSelective(medCaseTurnRecordInsertList);
        log.info("update themis medCaseInfo,case size:{},turn record size:{}", medCaseInfoUpdateList.size(), medCaseTurnRecordInsertList.size());
    }

    /**
     * 尝试发送调解案件查询消息
     *
     * @param medNo      调解案件号
     * @param caseStatus 调解案件状态
     */
    private void trySendCaseSearchMsg(String medNo, String caseStatus) {
        try {
            // 校验状态
            if (!MedCaseStatus.FILING.getCode().equals(caseStatus)) {
                return;
            }
            MedCaseSearchBo medCaseSearchBo = new MedCaseSearchBo();
            medCaseSearchBo.setMedNo(medNo);
            rabbitTemplate.convertAndSend(Constants.MED_CASE_SEARCH_EXCHANGE, null, medCaseSearchBo);
            log.info("send med case search-end,medNo:{}", medNo);
        } catch (Exception e) {
            log.error("send med case search error,medNo:{}", medNo, e);
        }
    }

    /**
     * 调解案件池-留案提交前校验
     *
     * @param req             req
     * @param medCaseInfoList 待留案案件
     * @return MedLeaveCountResp
     */
    private MedLeaveCountResp caseLeaveSubmitCheck(MedCaseLeaveReq req, List<MedCaseInfo> medCaseInfoList) {
        // 校验并统计
        MedLeaveCountResp medLeaveCountResp = this.caseLeaveCheckAndCount(medCaseInfoList);
        // 留案日期是否合法
        LocalDate medLeaveDate = NewDateUtil.date2LocalDate(req.getMedLeaveDate());
        LocalDate medExpiryDate = NewDateUtil.date2LocalDate(medLeaveCountResp.getMedExpiryDate());
        // 留案日期不能早于案件截至日期
        if (!medLeaveDate.isAfter(medExpiryDate)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "请选择正确的留案日期！");
        }
        return medLeaveCountResp;
    }

    /**
     * 调解案件池-留案校验并统计
     *
     * @param medCaseInfoList medCaseInfoList
     * @return MedLeaveCountResp
     */
    private MedLeaveCountResp caseLeaveCheckAndCount(List<MedCaseInfo> medCaseInfoList) {
        // 是否有案件
        if (CollectionUtils.isEmpty(medCaseInfoList)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "请选择至少一个案件！");
        }
        // 批量留案选择数量需要有上限，最多100条。
        int caseCount = medCaseInfoList.size();
        if (caseCount > MAX_LEAVE_CASE) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "批量留案选择数量不能超过" + MAX_LEAVE_CASE + "条！");
        }
        // 申请人名称
        String applyName = medCaseInfoList.get(0).getApplyName();
        // 调解截止日期
        Date medExpiryDate = medCaseInfoList.get(0).getMedExpiryDate();
        // 调解总金额
        BigDecimal sumAmount = BigDecimal.ZERO;
        // 调解流水号
        List<String> medSerialList = new ArrayList<>(medCaseInfoList.size());
        for (MedCaseInfo medCaseInfo : medCaseInfoList) {
            // 是否已立案案件
            if (!MedCaseStatus.FILING.getCode().equals(medCaseInfo.getCaseStatus())) {
                // 已立案
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "请选择已立案的案件！");
            }
            // 多个案件的申请人需相同
            if (!applyName.equals(medCaseInfo.getApplyName())) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "请选择相同申请人的案件！");
            }
            // 多个案件调解截止日期需相同
            if (medExpiryDate == null || medExpiryDate.compareTo(medCaseInfo.getMedExpiryDate()) != 0) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "请选择相同截止日期的案件！");
            }
            // 累加调解金额
            sumAmount = sumAmount.add(medCaseInfo.getMedMoney());
            // 添加调解流水号
            medSerialList.add(medCaseInfo.getMedSerial());
        }
        // 是否这批案件存在审批中的留案申请
        long count = medLeaveRecordDAO.countByMedSerialAndStatus(medSerialList, ApplyStatus.PROCESSING.getCode());
        if (count > 0) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "当前案件包含留案审批中的案件！");
        }
        // 组装返回
        MedLeaveCountResp resp = new MedLeaveCountResp();
        resp.setApplyName(applyName);
        resp.setCaseCount(caseCount);
        resp.setSumAmount(sumAmount);
        resp.setMedExpiryDate(medExpiryDate);
        return resp;
    }

    /**
     * 调解案件池-留案统计
     *
     * @param medCaseInfoList medCaseInfoList
     * @return MedLeaveCountResp
     */
    private MedLeaveCountResp caseLeaveCount(List<MedCaseInfo> medCaseInfoList) {
        // 批量留案选择数量
        int caseCount = medCaseInfoList.size();
        // 申请人名称
        String applyName = medCaseInfoList.get(0).getApplyName();
        // 调解截止日期
        Date medExpiryDate = medCaseInfoList.get(0).getMedExpiryDate();
        // 调解总金额
        BigDecimal sumAmount = BigDecimal.ZERO;
        // 调解流水号
        for (MedCaseInfo medCaseInfo : medCaseInfoList) {
            // 累加调解金额
            sumAmount = sumAmount.add(medCaseInfo.getMedMoney());
        }
        // 组装返回
        MedLeaveCountResp resp = new MedLeaveCountResp();
        resp.setApplyName(applyName);
        resp.setCaseCount(caseCount);
        resp.setSumAmount(sumAmount);
        resp.setMedExpiryDate(medExpiryDate);
        return resp;
    }

    /**
     * 组装留案申请信息
     *
     * @param medLeaveDate    留案日期
     * @param reason          留案说明
     * @param medCaseInfoList 待留案案件
     * @return MedCaseLeaveApprovalBO
     */
    private MedCaseLeaveApprovalBO assembleMedCaseLeaveApprovalBo(Date medLeaveDate,
                                                                  String reason,
                                                                  List<MedCaseInfo> medCaseInfoList) {
        // 组装返回
        MedCaseLeaveApprovalBO medCaseLeaveApprovalBO = new MedCaseLeaveApprovalBO();
        // 是否有案件
        if (CollectionUtils.isEmpty(medCaseInfoList)) {
            medCaseLeaveApprovalBO.setCaseCount(0);
            medCaseLeaveApprovalBO.setSumAmount(Constants.ZERO_STR);
        } else {
            // 统计
            MedLeaveCountResp medLeaveCountResp = this.caseLeaveCount(medCaseInfoList);
            medCaseLeaveApprovalBO.setCaseCount(medLeaveCountResp.getCaseCount());
            medCaseLeaveApprovalBO.setSumAmount(BigDecimalUtil.getString(BigDecimalUtil.toYuan(medLeaveCountResp.getSumAmount())));
            medCaseLeaveApprovalBO.setMedExpiryDate(medLeaveCountResp.getMedExpiryDate());
        }
        // 留案日期
        medCaseLeaveApprovalBO.setMedLeaveDateDesc(medLeaveDate);
        medCaseLeaveApprovalBO.setReason(reason);
        medCaseLeaveApprovalBO.setCases(this.assembleMedCaseLeaveBO(medCaseInfoList));
        return medCaseLeaveApprovalBO;
    }

    /**
     * 组装留案申请信息
     *
     * @param medCaseLeaveReq   留案申请
     * @param medLeaveCountResp 留案申请统计
     * @param medCaseInfoList   待留案案件
     * @return MedCaseLeaveApprovalBO
     */
    private MedCaseLeaveApprovalBO assembleMedCaseLeaveApprovalBo(MedCaseLeaveReq medCaseLeaveReq,
                                                                  MedLeaveCountResp medLeaveCountResp,
                                                                  List<MedCaseInfo> medCaseInfoList) {
        MedCaseLeaveApprovalBO medCaseLeaveApprovalBO = new MedCaseLeaveApprovalBO();
        medCaseLeaveApprovalBO.setCaseCount(medLeaveCountResp.getCaseCount());
        medCaseLeaveApprovalBO.setSumAmount(BigDecimalUtil.getString(BigDecimalUtil.toYuan(medLeaveCountResp.getSumAmount())));
        medCaseLeaveApprovalBO.setMedExpiryDate(medLeaveCountResp.getMedExpiryDate());
        // 留案日期
        medCaseLeaveApprovalBO.setMedLeaveDateDesc(medCaseLeaveReq.getMedLeaveDate());
        medCaseLeaveApprovalBO.setReason(medCaseLeaveReq.getReason());
        medCaseLeaveApprovalBO.setCases(this.assembleMedCaseLeaveBO(medCaseInfoList));
        return medCaseLeaveApprovalBO;
    }

    /**
     * 组装留案申请案件列表
     *
     * @param medCaseInfoList 案件
     * @return List<MedCaseLeaveBO>
     */
    private List<MedCaseLeaveBO> assembleMedCaseLeaveBO(List<MedCaseInfo> medCaseInfoList) {
        return medCaseInfoList.stream().map(medCaseInfo -> {
            MedCaseLeaveBO medCaseLeaveBO = new MedCaseLeaveBO();
            // 调解流水号
            medCaseLeaveBO.setMedSerial(medCaseInfo.getMedSerial());
            // 调解案件号
            medCaseLeaveBO.setMedNo(medCaseInfo.getMedNo());
            // 客户唯一标识
            medCaseLeaveBO.setChannelCustNo(medCaseInfo.getChannelCustNo());
            // 申请人姓名
            medCaseLeaveBO.setApplyName(medCaseInfo.getApplyName());
            // 被申请人姓名
            medCaseLeaveBO.setRespondentName(medCaseInfo.getRespondentName());
            // 申请调解金额
            medCaseLeaveBO.setMedMoney(BigDecimalUtil.getString(BigDecimalUtil.toYuan(medCaseInfo.getMedMoney())));
            // 调解立案日期
            medCaseLeaveBO.setMedFilingDate(medCaseInfo.getMedFilingDate());
            // 调解员
            medCaseLeaveBO.setMedOperatorName(medCaseInfo.getMedOperatorName());
            return medCaseLeaveBO;
        }).collect(Collectors.toList());
    }

    /**
     * 组装留案申请数据
     *
     * @param req             req
     * @param approvalNo      审批号
     * @param medCaseInfoList 调解案件
     * @return List<MedLeaveRecord>
     */
    private List<MedLeaveRecord> assembleMedLeaveRecordBO(MedCaseLeaveReq req,
                                                          String approvalNo,
                                                          List<MedCaseInfo> medCaseInfoList) {
        // 当前用户
        SysUserBO sysUserBO = UserContext.get();
        Long userId = sysUserBO.getUserId();
        String realName = sysUserBO.getRealName();
        String userName = sysUserBO.getUserName();
        return medCaseInfoList.stream().map(medCaseInfo -> {
            MedLeaveRecord medLeaveRecord = new MedLeaveRecord();
            medLeaveRecord.setApprovalNo(approvalNo);
            medLeaveRecord.setChannel(medCaseInfo.getChannel());
            medLeaveRecord.setChannelCustNo(medCaseInfo.getChannelCustNo());
            medLeaveRecord.setMedSerial(medCaseInfo.getMedSerial());
            medLeaveRecord.setMedNo(medCaseInfo.getMedNo());
            medLeaveRecord.setStatus(ApplyStatus.PROCESSING.getCode());
            medLeaveRecord.setOperatorId(userId);
            medLeaveRecord.setOperatorName(realName);
            // 留案日期设置为当天的结束时间
            medLeaveRecord.setMedLeaveDate(OldDateUtil.getTimeAtEndOfDay(req.getMedLeaveDate()));
            medLeaveRecord.setReason(req.getReason());
            medLeaveRecord.setCreatedBy(userName);
            medLeaveRecord.setUpdatedBy(userName);
            return medLeaveRecord;
        }).collect(Collectors.toList());
    }

    /**
     * 组装案件留案流水
     *
     * @param medCaseInfo   调解案件
     * @param applyRealName 申请人
     * @param medLeaveDate  留案日期
     * @return MedCaseTurnRecord
     */
    private MedCaseTurnRecord assembleMedLeaveCaseTurnRecord(MedCaseInfo medCaseInfo, String applyRealName, Date medLeaveDate) {
        // 组装流水
        MedCaseTurnRecord medCaseTurnRecord = medCaseTurnRecordConverter.MedCaseInfo2MedCaseTurnRecord(medCaseInfo);
        // 转入
        medCaseTurnRecord.setTurnType(MedCaseTurnRecordTurnTypeE.TURN_IN.getCode());
        // 留案
        medCaseTurnRecord.setAction(MedCaseTurnRecordActionE.LEAVE.getCode());
        // 调解截至日期
        medCaseTurnRecord.setMedExpiryDate(medLeaveDate);
        // 部门名称
        medCaseTurnRecord.setDeptName(sysDepartmentService.getDeptNameByDeptId(medCaseInfo.getDeptId()));
        // 原调解截至日期
        medCaseTurnRecord.setBeforeMedExpiryDate(medCaseInfo.getMedExpiryDate());
        // 操作人
        medCaseTurnRecord.setOperatorName(applyRealName);
        return medCaseTurnRecord;
    }

    /**
     * 组装案件留案流水
     *
     * @param medCaseInfo   调解案件
     * @param applyNo       申请号
     * @param applyRealName 申请人
     * @param medLeaveDate  留案日期
     * @return MedCaseTurnRecord
     */
    private MedCaseTurnRecord assembleMedLeaveCaseTurnRecord(MedCaseInfo medCaseInfo, String applyNo, String applyRealName, Date medLeaveDate) {
        // 组装流水
        MedCaseTurnRecord medCaseTurnRecord = medCaseTurnRecordConverter.MedCaseInfo2MedCaseTurnRecord(medCaseInfo);
        // 转入
        medCaseTurnRecord.setTurnType(MedCaseTurnRecordTurnTypeE.TURN_IN.getCode());
        // 留案
        medCaseTurnRecord.setAction(MedCaseTurnRecordActionE.LEAVE.getCode());
        // 调解截至日期
        medCaseTurnRecord.setMedExpiryDate(medLeaveDate);
        // 部门名称
        medCaseTurnRecord.setDeptName(sysDepartmentService.getDeptNameByDeptId(medCaseInfo.getDeptId()));
        // 原调解截至日期
        medCaseTurnRecord.setBeforeMedExpiryDate(medCaseInfo.getMedExpiryDate());
        // 申请号
        medCaseTurnRecord.setApplyNo(applyNo);
        // 操作人
        medCaseTurnRecord.setOperatorName(applyRealName);
        return medCaseTurnRecord;
    }

    /**
     * 构建案件池查询条件
     *
     * @param req req
     * @return MedCaseInfoExample
     */
    private MedCaseInfoExample buildCasePoolQuery(MediateCaseInfoQueryReq req) {
        MedCaseInfoExample medCaseInfoExample = new MedCaseInfoExample();
        MedCaseInfoExample.Criteria criteria = medCaseInfoExample.createCriteria();
        // 构建查询条件
        this.buildMedCaseInfoCriteria(req, criteria);
        return medCaseInfoExample;
    }

}
