package cn.caijiajia.aresplus.application.service.approval;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.converter.approval.ApprovalConverter;
import cn.caijiajia.aresplus.application.converter.system.CollectionFileInfoConverter;
import cn.caijiajia.aresplus.application.repository.DepartmentRepository;
import cn.caijiajia.aresplus.application.repository.oss.OssRepository;
import cn.caijiajia.aresplus.application.repository.role.RoleRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.DepartmentService;
import cn.caijiajia.aresplus.application.service.EncryptService;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.application.utils.IdGenerator;
import cn.caijiajia.aresplus.application.utils.JsonUtil;
import cn.caijiajia.aresplus.domain.bo.approval.*;
import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.common.RabbitConstants;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.approval.*;
import cn.caijiajia.aresplus.dto.resp.approval.*;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.*;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectionbase.enums.ApprovalObjType;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.hutool.core.util.IdUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 审批
 *
 * @author shijianpeng
 */
@Slf4j
@Service
class ApprovalService {
    @Resource
    private EncryptService encryptService;
    @Resource
    private DepartmentService departmentService;
    @Resource
    private ApprovalOperationService approvalOperationService;
    @Resource
    private RoleRepository roleRepository;
    @Resource
    private DepartmentRepository departmentRepository;
    @Resource
    private OssRepository ossRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private PlcMsgNoticeMapper plcMsgNoticeMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcFlowTaskMapper plcFlowTaskMapper;
    @Resource
    private PlcFlowNodeMapper plcFlowNodeMapper;
    @Resource
    private PlcFlowNodeRoleMapper plcFlowNodeRoleMapper;
    @Resource
    private PlcCaseApplyRecordMapper plcCaseApplyRecordMapper;
    @Resource
    private PlcCaseApplyRecordDistributeMapper plcCaseApplyRecordDistributeMapper;
    @Resource
    private PlcCaseApplyRecordHistoryMapper plcCaseApplyRecordHistoryMapper;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;
    @Resource
    private Configs configs;
    @Resource
    private OssService ossService;
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;
    @Resource
    private EventProducer eventProducer;
    @Resource
    private ApprovalConverter approvalConverter;
    @Resource
    private CollectionFileInfoConverter collectionFileInfoConverter;
    @Value("${aresplus.oss.buketName}")
    private String bucketName;

    /**
     * 审批文件上传
     *
     * @param req req
     * @return ApprovalUploadFileResp
     */
    public ApprovalUploadFileResp uploadFile(ApprovalUploadFileReq req) {
        // req
        byte[] file = req.getFile();
        String fileName = req.getFileName();
        String fileContentType = req.getFileContentType();
        // do
        // 新文件名称
        String newFileName = IdGenerator.randomUUID();
        // 新文件路径
        String fileOssPath = Constants.APPROVAL_FOLDER_NAME;
        boolean uploadResult;
        try {
            uploadResult = ossService.uploadFile(bucketName, fileOssPath, newFileName, new ByteArrayInputStream(file), fileContentType);
        } catch (Exception e) {
            log.info("approval file upload fail,fileName:{}", fileName);
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        if (!uploadResult) {
            throw new CjjClientException(ErrorResponseConstant.UPLOAD_FILE_ERROR_CODE, ErrorResponseConstant.UPLOAD_FILE_ERROR_MSG);
        }
        PlcCollectionFileInfo plcCollectionFileInfo = new PlcCollectionFileInfo();
        plcCollectionFileInfo.setCategory(FileCategoryEnum.APPROVAL.getCode());
        plcCollectionFileInfo.setFileName(fileName);
        plcCollectionFileInfo.setFilePath(fileOssPath + Constants.SEPARATOR + newFileName);
        plcCollectionFileInfo.setBucketName(bucketName);
        plcCollectionFileInfoMapper.insertSelective(plcCollectionFileInfo);
        Long id = plcCollectionFileInfo.getId();
        log.info("approval file upload suc,fileId:{}", id);
        // resp
        ApprovalUploadFileResp resp = new ApprovalUploadFileResp();
        resp.setFileId(id);
        return resp;
    }

    /**
     * 创建审批
     *
     * @param req 入参
     * @return ApprovalResp
     */
    @Transactional(rollbackFor = Exception.class)
    public ApprovalCreateResp createApproval(ApprovalCreateReq req) {
        Long applyUserId = req.getApplyUserId();
        PlcUser plcUser = userRepository.findById(applyUserId);
        if (plcUser == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在");
        }
        // 校验和准备审批流
        ApprovalFlowBo approvalFlowBo = this.checkAndPrepareApprovalFlowWhenFirst(req.getApplyCategory());
        // 保存审批申请
        PlcCaseApplyRecord plcCaseApplyRecord = this.saveCaseApplyRecord(req, approvalFlowBo, plcUser);
        Long applyId = plcCaseApplyRecord.getId();
        String applyNo = plcCaseApplyRecord.getApplyNo();
        // 保存审批额外信息
        this.saveApprovalData(req, applyNo);
        // 保存文件
        this.saveApprovalFileData(req.getFileIdList(), applyId);
        // 保存审批流程分配
        this.saveApprovalDistribute(applyNo, approvalFlowBo, plcUser);
        // 返回数据
        ApprovalCreateResp resp = new ApprovalCreateResp();
        resp.setApplyNo(applyNo);
        return resp;
    }

    /**
     * 更新审批
     *
     * @param req req
     * @return ApprovalUpdateResp
     */
    public ApprovalUpdateResp updateApproval(ApprovalUpdateReq req) {
        String applyNo = req.getApplyNo();
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批不存在！");
        }
        // 更新审批额外信息
        this.updateApprovalData(req, caseApplyRecord);
        // 返回数据
        ApprovalUpdateResp resp = new ApprovalUpdateResp();
        resp.setApplyNo(applyNo);
        return resp;
    }

    /**
     * 获取审批申请
     *
     * @param applyNo 申请号
     * @return ApprovalDetailResp
     */
    public ApprovalDetailResp getApproval(String applyNo) {
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批不存在！");
        }
        ApprovalDetailResp applyDetailResp = approvalConverter.toApprovalDetailResp(caseApplyRecord);
        // 文件
        applyDetailResp.setFiles(this.getApprovalFileInfo(caseApplyRecord.getId()));
        // 审批流程
        applyDetailResp.setApplyFlows(this.getApplyFlowList(caseApplyRecord));
        // 扩展信息
        ApprovalExtraBo approvalExtraBo = ossRepository.get(Constants.HUAN_BEI, ApprovalExtraBo.class, applyNo);
        if (approvalExtraBo != null) {
            applyDetailResp.setData(approvalExtraBo.getData());
        }
        return applyDetailResp;
    }

    /**
     * 获取审批敏感数据
     *
     * @param req req
     * @return ApprovalSensitiveDetailResp
     */
    public ApprovalSensitiveDetailResp getApprovalSensitiveData(ApprovalSensitiveDetailReq req) {
        Long userId = req.getUserId();
        String applyNo = req.getApplyNo();
        // 组装敏感信息
        ApprovalSensitiveDetailResp approvalSensitiveDetailResp = new ApprovalSensitiveDetailResp();
        approvalSensitiveDetailResp.setApplyNo(applyNo);
        // 扩展信息
        ApprovalExtraBo approvalExtraBo = ossRepository.get(Constants.HUAN_BEI, ApprovalExtraBo.class, applyNo);
        if (approvalExtraBo == null) {
            return approvalSensitiveDetailResp;
        }
        approvalSensitiveDetailResp.setSensitiveData(approvalExtraBo.getSensitiveData());
        // 稽核
        approvalOperationService.saveSensitiveDataViewLog(approvalExtraBo, userId, req.getIp());
        return approvalSensitiveDetailResp;
    }

    /**
     * 获取审批文件
     *
     * @param req 入参
     * @return ApprovalFileResp
     */
    public ApprovalFileResp getApprovalFile(ApprovalFileReq req) {
        String applyNo = req.getApplyNo();
        String fileIdEn = req.getFileIdEn();
        // 解密
        Long fileId = encryptService.decrypt(fileIdEn);
        // 查询文件
        PlcCollectionFileInfo plcCollectionFileInfo = plcCollectionFileInfoMapper.findById(fileId);
        // 校验文件是否存在
        if (plcCollectionFileInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
        }
        // 校验文件类型
        String category = plcCollectionFileInfo.getCategory();
        if (!FileCategoryEnum.APPROVAL.getCode().equals(category)) {
            throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
        }
        // 查询审批
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批不存在！");
        }
        Long applyId = caseApplyRecord.getId();
        // 校验权限
        Long unionId = plcCollectionFileInfo.getUnionId();
        if (!applyId.equals(unionId)) {
            throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
        }
        String filePath = plcCollectionFileInfo.getFilePath();
        String bucketName = plcCollectionFileInfo.getBucketName();
        Long userId = req.getUserId();
        // 下载文件
        try (InputStream inputStream = ossService.downloadFile(bucketName, filePath)) {
            byte[] bytes = IOUtils.toByteArray(inputStream);
            // 稽核
            approvalOperationService.saveFileViewOperationLog(caseApplyRecord, userId, req.getIp());
            // 转化数据
            FileInfo fileInfo = new FileInfo();
            fileInfo.setFileName(plcCollectionFileInfo.getFileName());
            fileInfo.setFileBase64(Base64.getEncoder().encodeToString(bytes));
            // 封装
            ApprovalFileResp approvalFileResp = new ApprovalFileResp();
            approvalFileResp.setFile(fileInfo);
            return approvalFileResp;
        } catch (IOException e) {
            log.error("download file Error,applyNo:{},fileId:{}", applyNo, fileId, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批附件获取异常，请稍后重试！");
        }
    }

    /**
     * 我的申请
     *
     * @param req req
     * @return PageResponse<ApprovalMyRecordResp>
     */
    public PageResponse<ApprovalMyRecordResp> getMyApprovalRecord(ApprovalMyRecordReq req) {
        try (Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询
            List<ApprovalMyRecordBo> approvalMyRecordBoList = plcCaseApplyRecordMapper.selectMyApplyRecord(req.getApplyNo(),
                    req.getUserId(),
                    req.getApplyCategory(),
                    req.getCaseNumber(),
                    req.getBatchNumber(),
                    req.getApplyStatus(),
                    req.getApplyRealName(),
                    req.getApplyTimeStart(),
                    req.getApplyTimeEnd()
            );
            // 转化
            List<ApprovalMyRecordResp> approvalMyRecordRespList = approvalConverter.myRecordBo2Resp(approvalMyRecordBoList);
            // 返回
            return PageResponse.of(approvalMyRecordRespList, page.getTotal(), page.getPages());
        }
    }

    /**
     * 是否可以审批(审批对象-角色)
     *
     * @param caseApplyRecord caseApplyRecord
     * @param userModel       userModel
     * @return boolean true 可以 false 否
     */
    private boolean isCanApproveByRole(PlcCaseApplyRecord caseApplyRecord, UserModel userModel) {
        // 查询当前审批步骤
        String applyNo = caseApplyRecord.getApplyNo();
        List<PlcCaseApplyRecordDistribute> caseApplyRecordDistributeList =
                plcCaseApplyRecordDistributeMapper.queryByCurrentAndType(applyNo, CommonFlag.YES.toString(), ApprovalObjType.ROLE.getCode());
        if (CollectionUtils.isEmpty(caseApplyRecordDistributeList)) {
            log.info("PlcCaseApplyRecordDistribute is empty,applyNo:{},userId:{}", caseApplyRecord.getApplyNo(), userModel.getUserId());
            return false;
        }
        // 当前审批步骤下审批角色
        List<Long> canApproveRoleIdList = caseApplyRecordDistributeList.stream()
                .map(PlcCaseApplyRecordDistribute::getRoleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        // 审批权限
        ApplyAuth applyAuth = INameConvertEnumUtils.convertToEnum(ApplyAuth.class, caseApplyRecordDistributeList.get(0).getApplyAuth());
        Set<Long> currentUserRoleIdList = Optional.ofNullable(userModel.getRoleIds()).orElse(Collections.emptySet());
        // 当前审批步骤权限是否角色&当前机构和子机构
        if (ApplyAuth.DEPARTMENT.equals(applyAuth)) {
            boolean isContainsRole = currentUserRoleIdList.stream().anyMatch(canApproveRoleIdList::contains);
            if (!isContainsRole) {
                log.info("department,not ContainsRole,applyNo:{},userId:{},currentUserRoleIdList:{}",
                        caseApplyRecord.getApplyNo(), userModel.getUserId(), currentUserRoleIdList);
                return false;
            }
            PlcUser plcUser = userRepository.findById(caseApplyRecord.getApplyUserId());
            Long applyUserDeptId = plcUser.getDeptId();
            List<Long> subDeptIdList = Optional.ofNullable(userModel.getDeptIds()).orElse(Collections.emptyList());
            if (!subDeptIdList.contains(applyUserDeptId)) {
                log.info("not ContainsDept,applyNo:{},userId:{},subDeptIdList:{}", caseApplyRecord.getApplyNo(),
                        userModel.getUserId(), subDeptIdList);
                return false;
            }
        }
        // 当前审批步骤权限是否仅角色
        if (ApplyAuth.ROLE.equals(applyAuth)) {
            boolean isContainsRole = currentUserRoleIdList.stream().anyMatch(canApproveRoleIdList::contains);
            if (!isContainsRole) {
                log.info("role,not ContainsRole,applyNo:{},userId:{},currentUserRoleIdList:{}",
                        caseApplyRecord.getApplyNo(), userModel.getUserId(), currentUserRoleIdList);
                return false;
            }
        }
        return true;
    }

    /**
     * 是否可以审批(审批对象-系统)
     *
     * @param applyNo 审批号
     * @return boolean true 可以 false 否
     */
    private boolean isCanApproveBySystem(String applyNo) {
        // 查询当前审批步骤，审批对象是否是：系统
        long count = plcCaseApplyRecordDistributeMapper.countByCurrentAndType(applyNo, CommonFlag.YES.toString(), ApprovalObjType.SYSTEM.getCode());
        return count > 0;
    }

    /**
     * 在审批之前(审批对象-角色)
     *
     * @param approvalDTO 审批数据
     * @param userModel   当前用户
     */
    public void doBeforeApproveByRole(ApprovalReq approvalDTO, UserModel userModel) {
        String applyNo = approvalDTO.getApplyNo();
        ApplyStatus applyStatus = INameConvertEnumUtils.convertToEnum(ApplyStatus.class, approvalDTO.getApplyStatus());
        if (!ApplyStatus.PASS.equals(applyStatus) && !ApplyStatus.REJECT.equals(applyStatus)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批结果不符合规则");
        }
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        if (ApplyStatus.OVERDUE.name().equals(caseApplyRecord.getApplyStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批数据已过期，无法进行审批！");
        }
        Integer approvalStep = approvalDTO.getStep();
        Integer currentStep = caseApplyRecord.getStep();
        if (approvalStep != null && currentStep != null && !approvalStep.equals(currentStep)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该申请已完成审批，点击审批历史查看审批详情。");
        }
        if (!ApplyStatus.PENDING.name().equals(caseApplyRecord.getApplyStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该申请已完成审批，点击审批历史查看审批详情。");
        }
        boolean isCanApprove = this.isCanApproveByRole(caseApplyRecord, userModel);
        if (!isCanApprove) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "您无权限审批此申请");
        }
    }

    /**
     * 在审批之前(审批对象-系统)
     *
     * @param req req
     * @return PlcCaseApplyRecord
     */
    public PlcCaseApplyRecord doBeforeApproveBySystem(ApproveActionReq req) {
        // 审批结果必传
        String actionType = req.getActionType();
        if (StringUtils.isBlank(actionType)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批结果必传");
        }
        // 审批意见:最多100个字
        String approvalOpinion = req.getApprovalOpinion();
        if (StringUtils.isNotBlank(approvalOpinion) && approvalOpinion.length() > 100) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批意见超长度");
        }
        // 查询申请
        String applyNo = req.getApplyNo();
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "申请号不存在或不在系统审批节点");
        }
        // 审批状态校验
        String applyStatus = caseApplyRecord.getApplyStatus();
        if (ApplyStatus.OVERDUE.name().equals(applyStatus)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批数据已过期，无法进行审批！");
        }
        if (!ApplyStatus.PENDING.name().equals(applyStatus)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该申请已完成审批，点击审批历史查看审批详情。");
        }
        // 是否可审批
        boolean isCanApprove = this.isCanApproveBySystem(applyNo);
        if (!isCanApprove) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "申请号不存在或不在系统审批节点");
        }
        return caseApplyRecord;
    }

    /**
     * 在拒绝之前
     *
     * @param applyNo 审批号
     * @return PlcCaseApplyRecord
     */
    public PlcCaseApplyRecord doBeforeReject(String applyNo) {
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批不存在！");
        }
        if (!ApplyStatus.PENDING.name().equals(caseApplyRecord.getApplyStatus())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该申请已完成审批，点击审批历史查看审批详情。");
        }
        return caseApplyRecord;
    }

    /**
     * 审批(审批对象-角色)
     *
     * @param approvalDTO 审批数据
     * @param userModel   当前用户
     * @return ApprovalResultDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public ApprovalResultResp doApproveByRole(ApprovalReq approvalDTO, UserModel userModel) {
        // 查询待审批的申请
        String applyNo = approvalDTO.getApplyNo();
        String targetApplyStatus = approvalDTO.getApplyStatus();
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNoAndApplyStatus(applyNo, ApplyStatus.PENDING.name());
        // 记录审批历史
        PlcCaseApplyRecordHistory caseApplyRecordHistory = this.assembleApprovalCaseApplyHistory(userModel, approvalDTO, caseApplyRecord);
        plcCaseApplyRecordHistoryMapper.saveByHints(caseApplyRecordHistory, new Hints<>().ignoreNullValue(true));
        // 当前步骤审批通过
        ApplyStatus resultApplyStatus = null;
        if (ApplyStatus.PASS.name().equals(targetApplyStatus)) {
            // 查询下一个审批步骤
            List<PlcCaseApplyRecordDistribute> nextCaseApplyRecordDistributeList =
                    plcCaseApplyRecordDistributeMapper.queryByApplyNoAndStep(applyNo, caseApplyRecord.getStep() + 1);
            if (CollectionUtils.isEmpty(nextCaseApplyRecordDistributeList)) {
                // 如果没有下一个步骤，则申请通过
                resultApplyStatus = this.doApproveWhenAllPass(caseApplyRecord, userModel);
            } else {
                // 如果有下一个步骤，则审批处理当前步骤，并流传到下一个步骤
                this.doApproveWhenHasNextNode(caseApplyRecord, nextCaseApplyRecordDistributeList, userModel);
                // 尝试自动审批下一个步骤
                resultApplyStatus = this.autoApproval(caseApplyRecord, userModel.getUserId());
            }
        }
        // 当前步骤审批拒绝
        if (ApplyStatus.REJECT.name().equals(targetApplyStatus)) {
            resultApplyStatus = this.doApproveWhenReject(caseApplyRecord, userModel);
        }
        // 返回结果
        return ApprovalResultResp.builder()
                .applyNo(applyNo)
                .applyCategory(caseApplyRecord.getApplyCategory())
                .applyStatus(resultApplyStatus == null ? null : resultApplyStatus.name())
                .build();
    }

    /**
     * 审批(审批对象-系统)
     *
     * @param req             审批
     * @param caseApplyRecord caseApplyRecord
     * @return ApprovalResultDTO 审批结果
     */
    @Transactional(rollbackFor = Exception.class)
    public ApprovalResultResp doApproveBySystem(ApproveActionReq req, PlcCaseApplyRecord caseApplyRecord) {
        String actionType = req.getActionType();
        String approvalOpinion = req.getApprovalOpinion();
        // 类型校验
        ApprovalActionType approvalActionType = INameConvertEnumUtils.convertToEnum(ApprovalActionType.class, actionType);
        if (approvalActionType == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批结果不在枚举范围内");
        }
        switch (approvalActionType) {
            case PASS:
                // 通过
                return this.doPass(caseApplyRecord, approvalOpinion);
            case REJECT:
                // 拒绝
                return this.doReject(caseApplyRecord, approvalOpinion);
            case TO_MANUAL:
                // 转人工
                String applyNo = caseApplyRecord.getApplyNo();
                // 查询下一个审批步骤
                List<PlcCaseApplyRecordDistribute> nextCaseApplyRecordDistributeList = plcCaseApplyRecordDistributeMapper.queryByApplyNoAndStep(applyNo, caseApplyRecord.getStep() + 1);
                // 是否有下一个节点
                if (CollectionUtils.isEmpty(nextCaseApplyRecordDistributeList)) {
                    // 如果没有下一个步骤，则审批拒绝
                    return this.doReject(caseApplyRecord, approvalOpinion);
                }
                return this.doToManual(caseApplyRecord,nextCaseApplyRecordDistributeList, approvalOpinion);
            default:
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批结果不在枚举范围内");
        }
    }

    /**
     * 通过处理
     *
     * @param caseApplyRecord 审批
     * @param approvalOpinion 审批意见
     * @return ApprovalResultResp
     */
    private ApprovalResultResp doPass(PlcCaseApplyRecord caseApplyRecord, String approvalOpinion) {
        String applyStatus = ApplyStatus.PASS.name();
        // 添加审批历史
        PlcCaseApplyRecordHistory caseApplyRecordHistory = this.assembleCaseApplyHistoryBySystem(caseApplyRecord, applyStatus, approvalOpinion);
        plcCaseApplyRecordHistoryMapper.saveByHints(caseApplyRecordHistory, new Hints<>().ignoreNullValue(true));
        // 通过处理
        PlcCaseApplyRecord updatePlcCaseApplyRecord = new PlcCaseApplyRecord();
        updatePlcCaseApplyRecord.setId(caseApplyRecord.getId());
        updatePlcCaseApplyRecord.setApplyStatus(applyStatus);
        updatePlcCaseApplyRecord.setCheckTime(new Date());
        updatePlcCaseApplyRecord.setOperatorId(0L);
        updatePlcCaseApplyRecord.setOperatorRealName(Constants.SYSTEM_STR);
        plcCaseApplyRecordMapper.updateByPrimaryKeyHints(updatePlcCaseApplyRecord, new Hints<>().ignoreNullValue(true));
        // 禁用当前步骤
        String applyNo = caseApplyRecord.getApplyNo();
        this.disableCurrentApprovalDistribute(applyNo);
        // 返回
        return ApprovalResultResp.builder()
                .applyNo(applyNo)
                .applyCategory(caseApplyRecord.getApplyCategory())
                .applyStatus(applyStatus)
                .build();
    }

    /**
     * 拒绝处理
     *
     * @param caseApplyRecord 审批
     * @param approvalOpinion 审批意见
     * @return ApprovalResultResp
     */
    @Transactional(rollbackFor = Exception.class)
    public ApprovalResultResp doReject(PlcCaseApplyRecord caseApplyRecord, String approvalOpinion) {
        String applyStatus = ApplyStatus.REJECT.name();
        // 添加审批历史
        PlcCaseApplyRecordHistory caseApplyRecordHistory = this.assembleCaseApplyHistoryBySystem(caseApplyRecord, applyStatus, approvalOpinion);
        plcCaseApplyRecordHistoryMapper.saveByHints(caseApplyRecordHistory, new Hints<>().ignoreNullValue(true));
        // 拒绝处理
        PlcCaseApplyRecord updatePlcCaseApplyRecord = new PlcCaseApplyRecord();
        updatePlcCaseApplyRecord.setId(caseApplyRecord.getId());
        updatePlcCaseApplyRecord.setApplyStatus(applyStatus);
        updatePlcCaseApplyRecord.setCheckTime(new Date());
        updatePlcCaseApplyRecord.setOperatorId(0L);
        updatePlcCaseApplyRecord.setOperatorRealName(Constants.SYSTEM_STR);
        plcCaseApplyRecordMapper.updateByPrimaryKeyHints(updatePlcCaseApplyRecord, new Hints<>().ignoreNullValue(true));
        // 禁用当前步骤
        String applyNo = caseApplyRecord.getApplyNo();
        this.disableCurrentApprovalDistribute(applyNo);
        // 返回
        return ApprovalResultResp.builder()
                .applyNo(applyNo)
                .applyCategory(caseApplyRecord.getApplyCategory())
                .applyStatus(applyStatus)
                .build();
    }

    /**
     * 转人工
     *
     * @param caseApplyRecord 审批
     * @param nextCaseApplyRecordDistributeList 下一个步骤
     * @param approvalOpinion 审批意见
     * @return ApprovalResultResp
     */
    private ApprovalResultResp doToManual(PlcCaseApplyRecord caseApplyRecord,
                                          List<PlcCaseApplyRecordDistribute> nextCaseApplyRecordDistributeList,
                                          String approvalOpinion) {
        // 流传到下一个步骤
        String applyNo = caseApplyRecord.getApplyNo();
        String applyStatus = ApplyStatus.PENDING.name();
        String currentStepApplyStatus = ApplyStatus.PASS.name();
        // 记录审批历史
        PlcCaseApplyRecordHistory caseApplyRecordHistory = this.assembleCaseApplyHistoryBySystem(caseApplyRecord, currentStepApplyStatus, approvalOpinion);
        plcCaseApplyRecordHistoryMapper.saveByHints(caseApplyRecordHistory, new Hints<>().ignoreNullValue(true));
        // 更新审批
        PlcCaseApplyRecord updatePlcCaseApplyRecord = new PlcCaseApplyRecord();
        updatePlcCaseApplyRecord.setId(caseApplyRecord.getId());
        updatePlcCaseApplyRecord.setApplyStatus(applyStatus);
        updatePlcCaseApplyRecord.setStep(caseApplyRecord.getStep() + 1);
        updatePlcCaseApplyRecord.setCheckTime(new Date());
        updatePlcCaseApplyRecord.setOperatorId(0L);
        updatePlcCaseApplyRecord.setOperatorRealName(Constants.SYSTEM_STR);
        plcCaseApplyRecordMapper.updateByPrimaryKeyHints(updatePlcCaseApplyRecord, new Hints<>().ignoreNullValue(true));
        // 关闭当前步骤
        this.disableCurrentApprovalDistribute(applyNo);
        // 启用下一个步骤
        this.enableNextApprovalDistribute(nextCaseApplyRecordDistributeList);
        // 返回
        return ApprovalResultResp.builder()
                .applyNo(applyNo)
                .applyCategory(caseApplyRecord.getApplyCategory())
                .applyStatus(applyStatus)
                .build();
    }

    /**
     * 过期审批
     *
     * @param applyNo 审批号
     * @return String
     */
    @Transactional(rollbackFor = Exception.class)
    public String doOverdue(String applyNo) {
        String applyStatus = ApplyStatus.OVERDUE.name();
        // 查询审批
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        if (caseApplyRecord == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该审批不存在！");
        }
        String applyCategory = caseApplyRecord.getApplyCategory();
        // 记录审批历史
        PlcCaseApplyRecordHistory caseApplyRecordHistory = this.assembleCaseApplyHistoryBySystem(caseApplyRecord, applyStatus, "审批过期");
        plcCaseApplyRecordHistoryMapper.saveByHints(caseApplyRecordHistory, new Hints<>().ignoreNullValue(true));
        // 更新审批
        PlcCaseApplyRecord updatePlcCaseApplyRecord = new PlcCaseApplyRecord();
        updatePlcCaseApplyRecord.setId(caseApplyRecord.getId());
        updatePlcCaseApplyRecord.setApplyStatus(applyStatus);
        updatePlcCaseApplyRecord.setOperatorId(0L);
        updatePlcCaseApplyRecord.setOperatorRealName(Constants.SYSTEM_STR);
        plcCaseApplyRecordMapper.updateByPrimaryKeyHints(updatePlcCaseApplyRecord, new Hints<>().ignoreNullValue(true));
        // 关闭当前步骤
        this.disableCurrentApprovalDistribute(applyNo);
        return applyCategory;
    }

    /**
     * 在审批之后(审批对象-角色)
     *
     * @param approvalResultDTO 审批结果数据
     */
    public void doAfterApproveByRole(ApprovalResultResp approvalResultDTO) {
        String applyNo = approvalResultDTO.getApplyNo();
        String applyStatus = approvalResultDTO.getApplyStatus();
        // 审批拒绝 or 审批通过
        if (ApplyStatus.PASS.name().equals(applyStatus) || ApplyStatus.REJECT.name().equals(applyStatus)) {
            this.doBusinessAfterApproveOver(approvalResultDTO);
        }
        // 尝试发送系统消息
        this.trySendSystemMsg(applyNo);
        // 尝试发送事件
        this.trySendEventMsg(applyNo);
    }

    /**
     * 在审批之后(审批对象-系统)
     *
     * @param approvalResultDTO 审批结果数据
     */
    public void doAfterApproveBySystem(ApprovalResultResp approvalResultDTO) {
        String applyNo = approvalResultDTO.getApplyNo();
        String applyStatus = approvalResultDTO.getApplyStatus();
        // 审批拒绝 or 审批通过
        if (ApplyStatus.PASS.name().equals(applyStatus) || ApplyStatus.REJECT.name().equals(applyStatus)) {
            this.doBusinessAfterApproveOver(approvalResultDTO);
        }
        // 尝试发送系统消息
        this.trySendSystemMsg(applyNo);
    }

    /**
     * 在审批过期之后
     *
     * @param applyNo       审批号
     * @param applyCategory 审批类型
     */
    public void doAfterOverdue(String applyNo, String applyCategory) {
        this.doBusinessAfterOverdue(applyNo, applyCategory);
        this.trySendSystemMsg(applyNo);
    }

    /**
     * 审批流转下一个步骤
     *
     * @param caseApplyRecord                   审批
     * @param nextCaseApplyRecordDistributeList 审批步骤
     * @param userModel                         当前用户
     * @return ApplyStatus 审批状态
     */
    private ApplyStatus doApproveWhenHasNextNode(PlcCaseApplyRecord caseApplyRecord,
                                                 List<PlcCaseApplyRecordDistribute> nextCaseApplyRecordDistributeList,
                                                 UserModel userModel) {
        ApplyStatus applyStatus = ApplyStatus.PENDING;
        String applyNo = caseApplyRecord.getApplyNo();
        caseApplyRecord.setApplyStatus(applyStatus.name());
        caseApplyRecord.setStep(caseApplyRecord.getStep() + 1);
        caseApplyRecord.setCheckTime(new Date());
        caseApplyRecord.setOperatorId(userModel.getUserId());
        caseApplyRecord.setOperatorRealName(userModel.getRealName());
        plcCaseApplyRecordMapper.updateByPrimaryKeyHints(caseApplyRecord, new Hints<>().ignoreNullValue(true));
        this.disableCurrentApprovalDistribute(applyNo);
        this.enableNextApprovalDistribute(nextCaseApplyRecordDistributeList);
        return ApplyStatus.PENDING;
    }

    /**
     * 审批通过
     *
     * @param caseApplyRecord 审批
     * @param userModel       当前用户
     * @return ApplyStatus 审批状态
     */
    private ApplyStatus doApproveWhenAllPass(PlcCaseApplyRecord caseApplyRecord, UserModel userModel) {
        ApplyStatus applyStatus = ApplyStatus.PASS;
        caseApplyRecord.setApplyStatus(applyStatus.name());
        caseApplyRecord.setCheckTime(new Date());
        caseApplyRecord.setOperatorId(userModel.getUserId());
        caseApplyRecord.setOperatorRealName(userModel.getRealName());
        plcCaseApplyRecordMapper.updateByPrimaryKeyHints(caseApplyRecord, new Hints<>().ignoreNullValue(true));
        String applyNo = caseApplyRecord.getApplyNo();
        this.disableCurrentApprovalDistribute(applyNo);
        return ApplyStatus.PASS;
    }

    /**
     * 审批拒绝
     *
     * @param caseApplyRecord 审批
     * @param userModel       当前用户
     * @return ApplyStatus 审批状态
     */
    private ApplyStatus doApproveWhenReject(PlcCaseApplyRecord caseApplyRecord, UserModel userModel) {
        ApplyStatus applyStatus = ApplyStatus.REJECT;
        caseApplyRecord.setApplyStatus(applyStatus.name());
        caseApplyRecord.setCheckTime(new Date());
        caseApplyRecord.setOperatorId(userModel.getUserId());
        caseApplyRecord.setOperatorRealName(userModel.getRealName());
        plcCaseApplyRecordMapper.updateByPrimaryKeyHints(caseApplyRecord, new Hints<>().ignoreNullValue(true));
        String applyNo = caseApplyRecord.getApplyNo();
        this.disableCurrentApprovalDistribute(applyNo);
        return ApplyStatus.REJECT;
    }

    /**
     * 自动审批
     *
     * @param req 审批
     * @return ApprovalResultDTO 审批结果
     */
    @Transactional(rollbackFor = Exception.class)
    public ApprovalResultResp autoApproval(ApprovalAutoReq req) {
        String applyNo = req.getApplyNo();
        Long approvalUserId = req.getApprovalUserId();
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        ApplyStatus applyStatus = this.autoApproval(caseApplyRecord, approvalUserId);
        return ApprovalResultResp.builder()
                .applyNo(applyNo)
                .applyCategory(caseApplyRecord.getApplyCategory())
                .applyStatus(applyStatus.name())
                .build();
    }

    /**
     * 自动审批
     *
     * @param caseApplyRecord 审批申请
     * @param approvalUserId  审批人
     * @return ApplyStatus 审批状态
     */
    private ApplyStatus autoApproval(PlcCaseApplyRecord caseApplyRecord, Long approvalUserId) {
        // 查询当前审批人的角色
        List<Long> roleIdList = userRepository.findAllRoleIdByUserId(approvalUserId);
        if (CollectionUtils.isEmpty(roleIdList)) {
            // 不可自动审批，返回当前审批状态
            return INameConvertEnumUtils.convertToEnum(ApplyStatus.class, caseApplyRecord.getApplyStatus());
        }
        // 查询当前审批人的角色，可审批的步骤
        String applyNo = caseApplyRecord.getApplyNo();
        List<Integer> autoApprovalStepList = plcCaseApplyRecordDistributeMapper.queryByRoleIdAndType(applyNo, roleIdList,
                ApprovalObjType.ROLE.getCode());
        if (CollectionUtils.isEmpty(autoApprovalStepList)) {
            // 不可自动审批，返回当前审批状态
            return INameConvertEnumUtils.convertToEnum(ApplyStatus.class, caseApplyRecord.getApplyStatus());
        }
        // 当前步骤
        Integer currentStep = caseApplyRecord.getStep();
        // 最大步骤
        int maxApprovalStep = plcCaseApplyRecordDistributeMapper.queryMaxStepByApplyNo(applyNo);
        // 获取自动审批最大步骤
        int maxAutoApprovalStep = this.getMaxAutoApprovalStep(currentStep, maxApprovalStep, autoApprovalStepList);
        // 自动审批最大步骤 < 当前步骤
        if (maxAutoApprovalStep < currentStep) {
            // 不可自动审批，返回当前审批状态
            return INameConvertEnumUtils.convertToEnum(ApplyStatus.class, caseApplyRecord.getApplyStatus());
        }
        // 自动审批
        String approvalRealName = plcUserMapper.queryRealNameByUserId(approvalUserId);
        log.info("auto approve,applyNo:{},currentStep:{},maxAutoApprovalStep:{}", applyNo, currentStep, maxAutoApprovalStep);
        // 自动审批后，审批是否全部通过
        ApplyStatus applyStatus = maxApprovalStep == maxAutoApprovalStep ? ApplyStatus.PASS : ApplyStatus.PENDING;
        // 保存申请数据
        caseApplyRecord.setApplyStatus(applyStatus.name());
        caseApplyRecord.setStep(maxAutoApprovalStep + 1);
        caseApplyRecord.setCheckTime(new Date());
        caseApplyRecord.setOperatorId(approvalUserId);
        caseApplyRecord.setOperatorRealName(approvalRealName);
        plcCaseApplyRecordMapper.updateByPrimaryKeyHints(caseApplyRecord, new Hints<>().ignoreNullValue(true));
        // 保存每一个自动审批步骤的审批历史
        List<PlcCaseApplyRecordHistory> caseApplyRecordHistoryList = new ArrayList<>();
        for (int step = currentStep; step <= maxAutoApprovalStep; step++) {
            caseApplyRecordHistoryList.add(this.assembleApprovalCaseApplyHistoryWhenAutoApproval(approvalUserId, approvalRealName, caseApplyRecord, step));
        }
        plcCaseApplyRecordHistoryMapper.saveAllByHints(caseApplyRecordHistoryList, new Hints<>().ignoreNullValue(true));
        // 关闭当前步骤
        this.disableCurrentApprovalDistribute(applyNo);
        // 是否申请未全部自动审批通过
        if (ApplyStatus.PENDING.equals(applyStatus)) {
            // 启用下一个步骤
            List<PlcCaseApplyRecordDistribute> nextCaseApplyRecordDistributeList = plcCaseApplyRecordDistributeMapper.queryByApplyNoAndStep(applyNo, maxAutoApprovalStep + 1);
            this.enableNextApprovalDistribute(nextCaseApplyRecordDistributeList);
        }
        return applyStatus;
    }

    /**
     * 获取自动审批最大Step
     *
     * @param currentStep          当前Step
     * @param maxApprovalStep      最大审批Step
     * @param autoApprovalStepList 可自动审批的StepList
     * @return Integer
     */
    private Integer getMaxAutoApprovalStep(Integer currentStep, Integer maxApprovalStep, List<Integer> autoApprovalStepList) {
        int maxAutoApprovalStep = 0;
        for (int i = currentStep; i <= maxApprovalStep; i++) {
            if (!autoApprovalStepList.contains(i)) {
                break;
            }
            maxAutoApprovalStep = i;
        }
        return maxAutoApprovalStep;
    }

    /**
     * 关闭当前审批申请分发
     *
     * @param applyNo 审批申请号
     */
    private void disableCurrentApprovalDistribute(String applyNo) {
        plcCaseApplyRecordDistributeMapper.disableCurrentApprovalDistribute(applyNo);
    }

    /**
     * 启用下一个审批申请分发
     *
     * @param nextCaseApplyRecordDistributeList 下一个审批申请分发
     */
    private void enableNextApprovalDistribute(List<PlcCaseApplyRecordDistribute> nextCaseApplyRecordDistributeList) {
        List<Long> idList = nextCaseApplyRecordDistributeList.stream().map(PlcCaseApplyRecordDistribute::getId).collect(Collectors.toList());
        plcCaseApplyRecordDistributeMapper.enableNextApprovalDistribute(idList);
    }

    /**
     * 创建审批时，检查并准备审批流数据
     *
     * @param applyCategory 审批类型
     * @return ApprovalFlowBO 审批流数据
     */
    private ApprovalFlowBo checkAndPrepareApprovalFlowWhenFirst(String applyCategory) {
        // 读取配置
        Condition<PlcFlowTask> plcFlowTaskcondition = new Condition<>(PlcFlowTask.class);
        plcFlowTaskcondition.and().andEqual(PlcFlowTask::getApplyCategory, applyCategory);
        PlcFlowTask plcFlowTask = plcFlowTaskMapper.findOne(plcFlowTaskcondition);
        // 检查审批流程是否配置
        if (plcFlowTask == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流程未配置");
        }
        // 检查审批流程是否启用
        if (!CommonState.ENABLED.name().equals(plcFlowTask.getCommonState())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流程未启用");
        }
        String taskCode = plcFlowTask.getTaskCode();
        // 查询步骤
        Condition<PlcFlowNode> plcFlowNodeCondition = new Condition<>(PlcFlowNode.class);
        plcFlowNodeCondition.and().andEqual(PlcFlowNode::getTaskCode, taskCode);
        List<PlcFlowNode> plcFlowNodeList = plcFlowNodeMapper.findAllByCondition(plcFlowNodeCondition);
        // 检查审批步骤是否配置
        if (CollectionUtils.isEmpty(plcFlowNodeList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批流程未配置");
        }
        // 审批对象：角色的步骤
        List<String> nodeCodeByRoleList = plcFlowNodeList.stream()
                .filter(plcFlowNode -> ApprovalObjType.ROLE.getCode().equals(plcFlowNode.getType()))
                .map(PlcFlowNode::getNodeCode)
                .collect(Collectors.toList());
        List<PlcFlowNodeRole> plcFlowNodeRoleList = null;
        if (CollectionUtils.isNotEmpty(nodeCodeByRoleList)) {
            // 查询步骤里的审批角色
            Condition<PlcFlowNodeRole> plcFlowNodeRoleCondition = new Condition<>(PlcFlowNodeRole.class);
            plcFlowNodeRoleCondition.and().andIn(PlcFlowNodeRole::getNodeCode, nodeCodeByRoleList);
            plcFlowNodeRoleList = plcFlowNodeRoleMapper.findAllByCondition(plcFlowNodeRoleCondition);
        }
        // 步骤里的审批角色转Map：nodeCode
        Map<String, List<Long>> nodeCodeRoleIdMap = CollectionUtils.isEmpty(plcFlowNodeRoleList) ? new HashMap<>() : plcFlowNodeRoleList.stream()
                .collect(Collectors.groupingBy(PlcFlowNodeRole::getNodeCode, Collectors.mapping(PlcFlowNodeRole::getRoleId, Collectors.toList())));
        // 组装审批流
        List<ApprovalFlowNodeBo> flowNodeList = plcFlowNodeList.stream()
                .map(plcFlowNode -> {
                    String nodeCode = plcFlowNode.getNodeCode();
                    // 组装审批步骤
                    ApprovalFlowNodeBo approvalFlowNodeBo = new ApprovalFlowNodeBo();
                    approvalFlowNodeBo.setTaskCode(taskCode);
                    approvalFlowNodeBo.setStep(plcFlowNode.getStep());
                    approvalFlowNodeBo.setNodeCode(nodeCode);
                    approvalFlowNodeBo.setType(plcFlowNode.getType());
                    approvalFlowNodeBo.setApplyAuth(plcFlowNode.getApplyAuth());
                    approvalFlowNodeBo.setRoleIdList(nodeCodeRoleIdMap.get(nodeCode));
                    return approvalFlowNodeBo;
                })
                .collect(Collectors.toList());
        // 组装审批流
        return ApprovalFlowBo.builder()
                .taskCode(taskCode)
                .sendMsgFlag(plcFlowTask.getSendMsgFlag())
                .overdueNum(plcFlowTask.getOverdueNum())
                .overdueUnit(plcFlowTask.getOverdueUnit())
                .currentStep(1)
                .flowNodeList(flowNodeList)
                .build();
    }

    /**
     * 计算过期时间
     *
     * @param overdueNum  过期值
     * @param overdueUnit 过期单位
     * @return Date
     */
    private Date calculateOverdueTime(Integer overdueNum, String overdueUnit) {
        if (OverdueUnit.DAY.name().equals(overdueUnit)) {
            LocalDateTime overdueTime = LocalDateTime.now().plusDays(overdueNum);
            return Date.from(overdueTime.atZone(ZoneId.systemDefault()).toInstant());
        }
        return null;
    }

    /**
     * 获取用户动态部门名称
     *
     * @param deptId 当前用户deptId
     * @return String
     */
    private String getApplyUserDynamicDeptName(Long deptId) {
        Long applyUserDynamicDeptId = this.getApplyUserDynamicDeptId(deptId);
        if (applyUserDynamicDeptId == null) {
            return null;
        }
        Department department = departmentRepository.queryDepartmentById(deptId);
        if (department == null) {
            return null;
        }
        return department.getDeptName();
    }

    /**
     * 获取用户动态部门Id
     *
     * @param deptId 机构Id
     * @return Long
     */
    private Long getApplyUserDynamicDeptId(Long deptId) {
        List<Long> deptIdList = departmentService.getParentDepartments(deptId);
        if (CollectionUtils.isEmpty(deptIdList)) {
            return null;
        }
        // 组织机构展示申请人所在三级及以上组织机构中文姓名，即：若申请人组织机构为四级及以下，则追溯三级机构；若为一、二级机构，则直接展示一、二级机构中文名称。
        final int thirdDeep = 2;
        return deptIdList.get(Math.min(thirdDeep, deptIdList.size() - 1));
    }

    /**
     * 获取审批流
     *
     * @param caseApplyRecord 审批申请
     * @return List<ApplyFlowModel>
     */
    private List<ApprovalFlowResp> getApplyFlowList(PlcCaseApplyRecord caseApplyRecord) {
        String applyNo = caseApplyRecord.getApplyNo();
        // 查询所有审批步骤
        List<PlcCaseApplyRecordDistribute> allCaseApplyRecordDistributeList = plcCaseApplyRecordDistributeMapper.selectByApplyNo(applyNo);
        // 查询审批历史
        List<PlcCaseApplyRecordHistory> allCaseApplyRecordHistoryList = plcCaseApplyRecordHistoryMapper.selectByApplyNo(applyNo);
        // 审批历史转为Map：key=第X步骤，value=审批历史
        Map<Integer, List<PlcCaseApplyRecordHistory>> caseApplyRecordHistoryListByStepMap = allCaseApplyRecordHistoryList.stream()
                .collect(Collectors.groupingBy(caseApplyRecordHistory -> Optional.ofNullable(caseApplyRecordHistory.getStep()).orElse(1)));
        List<ApprovalFlowResp> applyFlowModelList = new ArrayList<>();
        // 组装审批流程
        if (CollectionUtils.isNotEmpty(allCaseApplyRecordDistributeList)) {
            // 审批步骤转为Map：key=第X步骤，value=审批步骤
            Map<Integer, List<PlcCaseApplyRecordDistribute>> caseApplyRecordDistributeByStepMap = allCaseApplyRecordDistributeList.stream()
                    .collect(Collectors.groupingBy(PlcCaseApplyRecordDistribute::getStep));
            caseApplyRecordDistributeByStepMap.forEach((step, caseApplyRecordDistributeList) -> {
                // 组装审批流程
                ApprovalFlowResp applyFlowModel = new ApprovalFlowResp();
                applyFlowModel.setStep(step);
                applyFlowModel.setType(caseApplyRecordDistributeList.get(0).getType());
                applyFlowModel.setRoleNames(this.getRoleNameList(caseApplyRecordDistributeList));
                // 补充审批历史
                Optional.ofNullable(caseApplyRecordHistoryListByStepMap.get(step))
                        .ifPresent(caseApplyRecordHistoryList -> {
                            caseApplyRecordHistoryListByStepMap.remove(step);
                            // 补充字段
                            PlcCaseApplyRecordHistory caseApplyRecordHistory = caseApplyRecordHistoryList.get(0);
                            applyFlowModel.setOperatorRealName(caseApplyRecordHistory.getOperatorRealName());
                            applyFlowModel.setUpdatedAt(caseApplyRecordHistory.getUpdatedAt());
                            applyFlowModel.setApplyStatus(caseApplyRecordHistory.getApplyStatus());
                            ApplyStatus applyStatus = INameConvertEnumUtils.convertToEnum(ApplyStatus.class, caseApplyRecordHistory.getApplyStatus());
                            if (Objects.nonNull(applyStatus)) {
                                applyFlowModel.setApplyStatusDesc(applyStatus.getDesc());
                            }
                            applyFlowModel.setApprovalOpinion(caseApplyRecordHistory.getApprovalOpinion());
                        });
                applyFlowModelList.add(applyFlowModel);
            });
        }
        // 兼容老数据：老数据没有plc_case_apply_record_distribute数据
        if (!caseApplyRecordHistoryListByStepMap.isEmpty()) {
            // 组装审批流程
            caseApplyRecordHistoryListByStepMap.forEach((step, caseApplyRecordHistoryList) -> {
                caseApplyRecordHistoryList.forEach(caseApplyRecordHistory -> {
                    ApprovalFlowResp applyFlowModel = new ApprovalFlowResp();
                    applyFlowModel.setStep(step);
                    applyFlowModel.setRoleNames(Collections.emptyList());
                    applyFlowModel.setOperatorRealName(caseApplyRecordHistory.getOperatorRealName());
                    applyFlowModel.setUpdatedAt(caseApplyRecordHistory.getUpdatedAt());
                    applyFlowModel.setApplyStatus(caseApplyRecordHistory.getApplyStatus());
                    ApplyStatus applyStatus = INameConvertEnumUtils.convertToEnum(ApplyStatus.class, caseApplyRecordHistory.getApplyStatus());
                    if (Objects.nonNull(applyStatus)) {
                        applyFlowModel.setApplyStatusDesc(applyStatus.getDesc());
                    }
                    applyFlowModel.setApprovalOpinion(caseApplyRecordHistory.getApprovalOpinion());
                    applyFlowModelList.add(applyFlowModel);
                });
            });
        }
        // by 步骤、更新时间 升序排序
        applyFlowModelList.sort(Comparator.comparing(ApprovalFlowResp::getStep, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(ApprovalFlowResp::getUpdatedAt));
        return applyFlowModelList;
    }

    /**
     * 查询角色名称
     *
     * @param caseApplyRecordDistributeList 分发记录
     * @return List<String> 角色名称
     */
    private List<String> getRoleNameList(List<PlcCaseApplyRecordDistribute> caseApplyRecordDistributeList) {
        List<Long> roleIdList = caseApplyRecordDistributeList.stream()
                .map(PlcCaseApplyRecordDistribute::getRoleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(roleIdList)) {
            return Collections.emptyList();
        }
        return roleRepository.queryRoleNameByRoleIds(roleIdList);
    }

    /**
     * 获取文件信息
     *
     * @param applyId 审批Id
     * @return List<FileInfo> 文件信息
     */
    private List<FileInfo> getApprovalFileInfo(Long applyId) {
        List<PlcCollectionFileInfo> collectionFileInfoList = plcCollectionFileInfoMapper.findByUnionIdAndCategory(applyId, FileCategoryEnum.APPROVAL.getCode());
        if (CollectionUtils.isEmpty(collectionFileInfoList)) {
            return null;
        }
        // 加密
        return collectionFileInfoList.stream()
                .map(collectionFileInfo -> {
                    FileInfo fileInfo = new FileInfo();
                    // 加密
                    fileInfo.setFileIdEn(encryptService.encrypt(collectionFileInfo.getId()));
                    fileInfo.setFileName(collectionFileInfo.getFileName());
                    return fileInfo;
                })
                .collect(Collectors.toList());
    }

    /**
     * 在审批结束之后
     *
     * @param resp 审批结果数据
     */
    private void doBusinessAfterApproveOver(ApprovalResultResp resp) {
        log.info("start,resp:{}", resp);
        String routingKey = resp.getApplyCategory() + Constants.POINT + resp.getApplyStatus();
        rabbitTemplate.convertAndSend(RabbitConstants.APPROVAL_RESULT, routingKey, resp);
        log.info("end");
    }

    /**
     * 在审批过期之后
     *
     * @param applyNo       审批号
     * @param applyCategory 审批类型
     */
    private void doBusinessAfterOverdue(String applyNo, String applyCategory) {
        ApprovalResultResp resp = new ApprovalResultResp();
        resp.setApplyNo(applyNo);
        resp.setApplyCategory(applyCategory);
        resp.setApplyStatus(ApplyStatus.OVERDUE.name());
        log.info("start,resp:{}", resp);
        String routingKey = resp.getApplyCategory() + Constants.POINT + resp.getApplyStatus();
        rabbitTemplate.convertAndSend(RabbitConstants.APPROVAL_RESULT, routingKey, resp);
        log.info("end");
    }

    /**
     * 保存申请记录
     *
     * @param req            req
     * @param approvalFlowBo 审批流
     * @param applyUser      申请人
     * @return PlcCaseApplyRecord 申请记录
     */
    private PlcCaseApplyRecord saveCaseApplyRecord(ApprovalCreateReq req, ApprovalFlowBo approvalFlowBo, PlcUser applyUser) {
        // 组装审批申请
        PlcCaseApplyRecord plcCaseApplyRecord = this.assembleCaseApplyRecord(req, approvalFlowBo, applyUser);
        // 保存
        plcCaseApplyRecordMapper.saveByHints(plcCaseApplyRecord, new Hints<>().ignoreNullValue(true));
        // 查询最新数据
        String applyNo = plcCaseApplyRecord.getApplyNo();
        return plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
    }

    /**
     * 保存申请数据
     *
     * @param req     req
     * @param applyNo 审批号
     */
    private void saveApprovalData(ApprovalCreateReq req, String applyNo) {
        String data = req.getData();
        // 如果没有数据，则直接返回
        if (StringUtils.isBlank(data)) {
            return;
        }
        // 数据组装
        ApprovalExtraBo approvalExtraBo = this.assembleApprovalExtraBo(req, applyNo);
        // 保存oss
        ossRepository.insert(Constants.HUAN_BEI, approvalExtraBo);
    }

    /**
     * 更新审批额外信息
     *
     * @param req             req
     * @param caseApplyRecord 审批
     */
    private void updateApprovalData(ApprovalUpdateReq req, PlcCaseApplyRecord caseApplyRecord) {
        String data = req.getData();
        // 是否有数据
        if (StringUtils.isBlank(data)) {
            return;
        }
        String applyNo = caseApplyRecord.getApplyNo();
        String applyCategory = caseApplyRecord.getApplyCategory();
        // 扩展信息
        ApprovalExtraBo approvalExtraBo = ossRepository.get(Constants.HUAN_BEI, ApprovalExtraBo.class, applyNo);
        if (approvalExtraBo == null) {
            // 数据组装
            approvalExtraBo = new ApprovalExtraBo();
            approvalExtraBo.setApplyNo(applyNo);
            approvalExtraBo.setApplyCategory(applyCategory);
            approvalExtraBo.setData(data);
        } else {
            approvalExtraBo.setData(data);
        }
        // 保存oss
        ossRepository.insert(Constants.HUAN_BEI, approvalExtraBo);
    }

    /**
     * 保存文件
     *
     * @param fileIdList 文件Id
     * @param applyId    审批Id
     */
    private void saveApprovalFileData(List<Long> fileIdList, Long applyId) {
        if (CollectionUtils.isEmpty(fileIdList)) {
            return;
        }
        // 查询文件
        Condition<PlcCollectionFileInfo> condition = new Condition<>(PlcCollectionFileInfo.class);
        condition.and().andIn(PlcCollectionFileInfo::getId, fileIdList);
        List<PlcCollectionFileInfo> plcCollectionFileInfoDbList = plcCollectionFileInfoMapper.findAllByCondition(condition);
        // 校验文件
        if (CollectionUtils.isEmpty(plcCollectionFileInfoDbList)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批申请提交时，上传附件未查询到，请联系系统管理员！");
        }
        // 更新
        List<Long> updateList = new ArrayList<>();
        // 新增
        List<PlcCollectionFileInfo> insertList = new ArrayList<>();
        // 遍历
        plcCollectionFileInfoDbList.forEach(plcCollectionFileInfo -> {
            // 文件场景类型，如果是审批，则仅关联Id；否则，复制一份文件信息，至审批场景类型下
            if (FileCategoryEnum.APPROVAL.getCode().equals(plcCollectionFileInfo.getCategory())) {
                // 关联Id
                updateList.add(plcCollectionFileInfo.getId());
                return;
            }
            // 转化
            PlcCollectionFileInfo plcCollectionFileInfoNew = collectionFileInfoConverter.toPlcCollectionFileInfo(plcCollectionFileInfo);
            // 关联Id
            plcCollectionFileInfoNew.setUnionId(applyId);
            plcCollectionFileInfoNew.setCategory(FileCategoryEnum.APPROVAL.getCode());
            insertList.add(plcCollectionFileInfoNew);
        });
        // 新增
        int row = 0;
        if (CollectionUtils.isNotEmpty(insertList)) {
            row = plcCollectionFileInfoMapper.saveAllByHints(insertList, new Hints<>().ignoreNullValue(true));
        }
        // 更新
        if (CollectionUtils.isNotEmpty(updateList)) {
            plcCollectionFileInfoMapper.updateUnionIdByIdList(applyId, updateList);
            row += updateList.size();
        }
        log.info("save file link suc,applyId:{},row:{}", applyId, row);
    }

    /**
     * 保存审批流程分配
     *
     * @param applyNo        审批号
     * @param approvalFlowBo 审批流
     * @param plcUser        申请人
     */
    private void saveApprovalDistribute(String applyNo, ApprovalFlowBo approvalFlowBo, PlcUser plcUser) {
        // 组装
        List<PlcCaseApplyRecordDistribute> plcCaseApplyRecordDistributeList = this.assembleCaseApplyRecordDistributeList(applyNo, approvalFlowBo, plcUser);
        // 保存
        plcCaseApplyRecordDistributeMapper.batchInsertSelective(plcCaseApplyRecordDistributeList);
    }

    /**
     * 尝试发送消息
     *
     * @param applyNo 审批号
     */
    private void trySendSystemMsg(String applyNo) {
        // 查询审批申请
        PlcCaseApplyRecord caseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        String taskCode = caseApplyRecord.getTaskCode();
        if (StringUtils.isBlank(taskCode)) {
            log.info("taskCode is blank,applyNo:{}", applyNo);
            return;
        }
        String sendMsgFlag = plcFlowTaskMapper.selectSendMsgFlagByTaskCode(taskCode);
        // 查询审批流: 是否发送系统消息
        if (SendMsgFlag.Y.name().equals(sendMsgFlag)) {
            String applyStatus = caseApplyRecord.getApplyStatus();
            ApprovalMsgConfig approvalMsgConfig = configs.getApprovalMsgConfig();
            if (ApplyStatus.PENDING.name().equals(applyStatus) && approvalMsgConfig.isNotInPendingBlackList(caseApplyRecord.getApplyCategory())) {
                this.sendPendingMsg(caseApplyRecord);
                return;
            }
            if (ApplyStatus.PASS.name().equals(applyStatus) && approvalMsgConfig.isNotInPassMsgBlackList(caseApplyRecord.getApplyCategory())) {
                this.sendMsgToApplyUser(caseApplyRecord);
                return;
            }
            if (ApplyStatus.REJECT.name().equals(applyStatus) && approvalMsgConfig.isNotInRejectMsgBlackList(caseApplyRecord.getApplyCategory())) {
                this.sendMsgToApplyUser(caseApplyRecord);
                return;
            }
            if (ApplyStatus.OVERDUE.name().equals(applyStatus) && approvalMsgConfig.isNotInOverdueMsgBlackList(caseApplyRecord.getApplyCategory())) {
                this.sendMsgToApplyUser(caseApplyRecord);
            }
        }
    }

    /**
     * 尝试发送事件
     *
     * @param applyNo 审批号
     */
    private void trySendEventMsg(String applyNo) {
        // 查询当前审批步骤，审批对象是否是：系统
        long count = plcCaseApplyRecordDistributeMapper.countByCurrentAndType(applyNo, CommonFlag.YES.toString(), ApprovalObjType.SYSTEM.getCode());
        if (count == 0) {
            log.debug("current distribute not system,applyNo:{}", applyNo);
            return;
        }
        // 发送事件中心-事件
        ApprovalMsgConfig approvalMsgConfig = configs.getApprovalMsgConfig();
        String waitSystemApproveEventCode = approvalMsgConfig.getWaitSystemApproveEventCode();
        if (StringUtils.isBlank(waitSystemApproveEventCode)) {
            log.debug("no event code config,applyNo:{}", applyNo);
            return;
        }
        // 组装消息体
        WaitSystemApprovalMsg waitSystemApprovalMsg = this.getWaitSystemApprovalMsg(applyNo);
        // 发送事件
        eventProducer.sendAsync(waitSystemApproveEventCode, System.currentTimeMillis(), applyNo, waitSystemApprovalMsg);
        log.debug("send waitSystemApproveEvent suc,applyNo:{},msg:{}", applyNo, JsonUtil.writeValueAsString(waitSystemApprovalMsg));
    }

    /**
     * 发送审批中消息
     *
     * @param caseApplyRecord 审批
     */
    private void sendPendingMsg(PlcCaseApplyRecord caseApplyRecord) {
        // 获取需要发送消息的人
        List<Long> userIdList = this.getNeedSendPendingMsgUser(caseApplyRecord);
        if (CollectionUtils.isEmpty(userIdList)) {
            log.info("no user need send pending msg,applyNo:{}", caseApplyRecord.getApplyNo());
            return;
        }
        // 组装消息
        PlcMsgNotice publicMsgNotice = this.buildMsg(caseApplyRecord);
        List<PlcMsgNotice> msgNoticeList = userIdList.stream().map(userId -> {
            PlcMsgNotice msgNotice = new PlcMsgNotice();
            BeanUtils.copyProperties(publicMsgNotice, msgNotice);
            msgNotice.setUserId(userId);
            return msgNotice;
        }).collect(Collectors.toList());
        // 保存消息
        plcMsgNoticeMapper.saveAllByHints(msgNoticeList, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 发送消息给申请人
     *
     * @param caseApplyRecord 审批
     */
    private void sendMsgToApplyUser(PlcCaseApplyRecord caseApplyRecord) {
        // 组装消息
        PlcMsgNotice msgNotice = this.buildMsg(caseApplyRecord);
        // 发送给申请人
        msgNotice.setUserId(caseApplyRecord.getApplyUserId());
        plcMsgNoticeMapper.saveByHints(msgNotice, new Hints<>().ignoreNullValue(true));
    }

    /**
     * 组装消息
     *
     * @param caseApplyRecord 审批记录
     * @return MsgNotice 消息
     */
    private PlcMsgNotice buildMsg(PlcCaseApplyRecord caseApplyRecord) {
        Date now = new Date();
        PlcMsgNotice msgNotice = new PlcMsgNotice();
        msgNotice.setNoticeType(MsgNoticeType.TASK.name());
        msgNotice.setMsgType(NoticeMsgType.APPROVE.name());
        // 保持审批类型枚举同消息类型
        msgNotice.setMsgName(caseApplyRecord.getApplyCategory());
        String msgContent = this.buildMsgContent(caseApplyRecord);
        msgNotice.setMsgContent(msgContent);
        msgNotice.setMsgStatus(NoticeMsgStatus.UNREAD.name());
        msgNotice.setNoticeTime(now);
        msgNotice.setIsDelete(DeleteStatus.NO.getCode());
        return msgNotice;
    }

    /**
     * 组装消息内容
     *
     * @param caseApplyRecord 审批记录
     * @return String 消息内容
     */
    private String buildMsgContent(PlcCaseApplyRecord caseApplyRecord) {
        // 获取审批状态
        ApplyStatus applyStatus = ApplyStatus.findType(caseApplyRecord.getApplyStatus());
        if (applyStatus == null) {
            log.error("applyStatus error,applyNo:{},applyStatus:{}", caseApplyRecord.getApplyNo(), caseApplyRecord.getApplyStatus());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批状态错误，请联系系统管理员！");
        }
        // 审批结果
        String result = applyStatus.getResult();
        result = StringUtils.isNotBlank(result) ? Constants.CONNECT + result : result;
        // 获取审批类型描述
        String applyCategoryDesc = ApplyCategory.getDescByName(caseApplyRecord.getApplyCategory());
        // 获取申请人
        String realName = plcUserMapper.queryRealNameByUserId(caseApplyRecord.getApplyUserId());
        // 消息内容:{发起人姓名}发起{审批类型}，申请号：{审批号}，审批结果：{审批状态} - {审批结果}。请及时查收！
        return String.format(Constants.APPROVAL_MSG_CONTENT_TEMPLATE,
                realName, applyCategoryDesc, caseApplyRecord.getApplyNo(), applyStatus.getDesc(), result);
    }

    /**
     * 组装待系统审批事件-消息体
     *
     * @param applyNo 申请号
     * @return WaitSystemApprovalMsg
     */
    private WaitSystemApprovalMsg getWaitSystemApprovalMsg(String applyNo) {
        // 查询申请
        PlcCaseApplyRecord plcCaseApplyRecord = plcCaseApplyRecordMapper.selectByApplyNo(applyNo);
        // 客户号
        String caseNumber = plcCaseApplyRecord.getCaseNumber();
        // 组装消息体
        WaitSystemApprovalMsg waitSystemApprovalMsg = new WaitSystemApprovalMsg();
        waitSystemApprovalMsg.setApplyNo(applyNo);
        waitSystemApprovalMsg.setApplyCategory(plcCaseApplyRecord.getApplyCategory());
        waitSystemApprovalMsg.setApplyDescription(plcCaseApplyRecord.getApplyDescription());
        // 申请人信息
        Long applyUserId = plcCaseApplyRecord.getApplyUserId();
        waitSystemApprovalMsg.setApplyUserId(applyUserId);
        String applyUserName = plcUserMapper.queryUserNameByUserId(applyUserId);
        waitSystemApprovalMsg.setApplyUserName(applyUserName);
        // 查询Uid
        if (StringUtils.isNotBlank(caseNumber)) {
            CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
            if (caseInfo != null) {
                waitSystemApprovalMsg.setUid(caseInfo.getUid());
                waitSystemApprovalMsg.setCaseNumber(caseNumber);
                waitSystemApprovalMsg.setCaseTenantCode(caseInfo.getTenantCode());
            }
        }
        // 扩展信息
        ApprovalExtraBo approvalExtraBo = ossRepository.get(Constants.HUAN_BEI, ApprovalExtraBo.class, applyNo);
        if (approvalExtraBo != null) {
            String data = approvalExtraBo.getData();
            if (StringUtils.isNotBlank(data)) {
                waitSystemApprovalMsg.setApplyData(JsonUtil.readValue(data, Map.class));
            }
        }
        return waitSystemApprovalMsg;
    }

    /**
     * 获取需要发送审批中的用户
     *
     * @param caseApplyRecord 审批
     * @return List<Long>
     */
    private List<Long> getNeedSendPendingMsgUser(PlcCaseApplyRecord caseApplyRecord) {
        String applyNo = caseApplyRecord.getApplyNo();
        // 查询当前审批
        List<PlcCaseApplyRecordDistribute> currentCaseApplyRecordDistributeList =
                plcCaseApplyRecordDistributeMapper.queryByCurrentAndType(applyNo, CommonFlag.YES.toString(), ApprovalObjType.ROLE.getCode());
        if (CollectionUtils.isEmpty(currentCaseApplyRecordDistributeList)) {
            log.info("current distribute is empty,applyNo:{}", applyNo);
            return Collections.emptyList();
        }
        // 当前审批的角色Id
        List<Long> roleIdList = currentCaseApplyRecordDistributeList.stream()
                .map(PlcCaseApplyRecordDistribute::getRoleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        // 当前审批权限
        String applyAuth = currentCaseApplyRecordDistributeList.get(0).getApplyAuth();
        // 仅角色
        if (ApplyAuth.ROLE.name().equals(applyAuth)) {
            // 根据角色Id查询用户Id
            return userRepository.selectUserIdByRoleIdList(roleIdList);
        }
        // 该角色所在机构及子机构
        if (ApplyAuth.DEPARTMENT.name().equals(applyAuth)) {
            // 查询申请人
            PlcUser user = userRepository.findById(caseApplyRecord.getApplyUserId());
            if (user == null) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "用户不存在");
            }
            // 查询申请人所有父级机构
            List<Long> parentAndCurrentDeptIdList = departmentService.getParentDepartments(user.getDeptId());
            log.info("applyNo:{},parentAndCurrentDeptIdList:{}", applyNo, parentAndCurrentDeptIdList);
            // 查询父级机构下所有人
            return userRepository.selectUserIdByRoleIdListAndDeptIdList(roleIdList, parentAndCurrentDeptIdList);
        }
        return Collections.emptyList();
    }

    /**
     * 组装审批分发
     *
     * @param applyNo        审批号
     * @param approvalFlowBO 审批流
     * @return List<PlcCaseApplyRecordDistribute>
     */
    private List<PlcCaseApplyRecordDistribute> assembleCaseApplyRecordDistributeList(String applyNo,
                                                                                     ApprovalFlowBo approvalFlowBO,
                                                                                     PlcUser plcUser) {
        List<PlcCaseApplyRecordDistribute> caseApplyRecordDistributeList = new ArrayList<>();
        Integer currentStep = approvalFlowBO.getCurrentStep();
        List<ApprovalFlowNodeBo> approvalFlowNodeBoList = approvalFlowBO.getFlowNodeList();
        approvalFlowNodeBoList.forEach(flowNode -> {
            Integer step = flowNode.getStep();
            String nodeCode = flowNode.getNodeCode();
            // 审批对象
            String type = flowNode.getType();
            // 审批权限
            String applyAuth = flowNode.getApplyAuth();
            // 角色Id
            List<Long> roleIdList = flowNode.getRoleIdList();
            // 组装审批分发
            PlcCaseApplyRecordDistribute publicPlcCaseApplyRecordDistribute = new PlcCaseApplyRecordDistribute();
            publicPlcCaseApplyRecordDistribute.setApplyNo(applyNo);
            publicPlcCaseApplyRecordDistribute.setStep(step);
            publicPlcCaseApplyRecordDistribute.setNodeCode(nodeCode);
            publicPlcCaseApplyRecordDistribute.setType(type);
            publicPlcCaseApplyRecordDistribute.setApplyAuth(applyAuth);
            publicPlcCaseApplyRecordDistribute.setIsCurrent(step != null && step.equals(currentStep) ? CommonFlag.YES.name() : CommonFlag.NO.name());
            publicPlcCaseApplyRecordDistribute.setOperatorId(plcUser.getId());
            publicPlcCaseApplyRecordDistribute.setOperatorRealName(plcUser.getRealName());
            // 是否审批对象为系统
            if (ApprovalObjType.SYSTEM.getCode().equals(type)) {
                caseApplyRecordDistributeList.add(publicPlcCaseApplyRecordDistribute);
                return;
            }
            // 是否审批对象为角色
            if (ApprovalObjType.ROLE.getCode().equals(type)) {
                // by 角色 拆分保存记录
                roleIdList.forEach(roleId -> {
                    PlcCaseApplyRecordDistribute plcCaseApplyRecordDistribute = approvalConverter.toPlcCaseApplyRecordDistribute(publicPlcCaseApplyRecordDistribute);
                    plcCaseApplyRecordDistribute.setRoleId(roleId);
                    caseApplyRecordDistributeList.add(plcCaseApplyRecordDistribute);
                });
            }
        });
        return caseApplyRecordDistributeList;
    }

    /**
     * 组装审批
     *
     * @param req     req
     * @param applyNo applyNo
     * @return ApprovalExtraBo
     */
    private ApprovalExtraBo assembleApprovalExtraBo(ApprovalCreateReq req, String applyNo) {
        // 转化
        ApprovalExtraBo approvalExtraBo = approvalConverter.req2ApprovalExtraBo(req);
        // 设置审批号
        approvalExtraBo.setApplyNo(applyNo);
        return approvalExtraBo;
    }

    /**
     * 组装审批
     *
     * @param req            入参
     * @param approvalFlowBO 审批流
     * @param plcUser        当前用户
     * @return CaseApplyRecord
     */
    private PlcCaseApplyRecord assembleCaseApplyRecord(ApprovalCreateReq req,
                                                       ApprovalFlowBo approvalFlowBO,
                                                       PlcUser plcUser) {
        Long userId = plcUser.getId();
        String realName = plcUser.getRealName();
        Long deptId = plcUser.getDeptId();
        Department department = departmentRepository.queryDepartmentById(deptId);
        PlcCaseApplyRecord caseApplyRecord = approvalConverter.req2PlcCaseApplyRecord(req);
        caseApplyRecord.setApplyNo(IdUtil.fastSimpleUUID());
        caseApplyRecord.setApplyUserId(req.getApplyUserId());
        caseApplyRecord.setApplyRealName(realName);
        caseApplyRecord.setApplyUserDeptId(deptId);
        caseApplyRecord.setApplyUserDeptName(department.getDeptName());
        caseApplyRecord.setApplyTime(new Date());
        caseApplyRecord.setApplyStatus(ApplyStatus.PENDING.name());
        caseApplyRecord.setStep(approvalFlowBO.getCurrentStep());
        caseApplyRecord.setTaskCode(approvalFlowBO.getTaskCode());
        caseApplyRecord.setOverdueTime(this.calculateOverdueTime(approvalFlowBO.getOverdueNum(), approvalFlowBO.getOverdueUnit()));
        caseApplyRecord.setApplyUserDynamicDeptName(this.getApplyUserDynamicDeptName(deptId));
        caseApplyRecord.setOperatorId(userId);
        caseApplyRecord.setOperatorRealName(realName);
        return caseApplyRecord;
    }

    /**
     * 组装审批历史记录
     *
     * @param userModel       当前用户
     * @param approvalDTO     审批流
     * @param caseApplyRecord 审批
     * @return PlcCaseApplyRecordHistory
     */
    private PlcCaseApplyRecordHistory assembleApprovalCaseApplyHistory(UserModel userModel,
                                                                       ApprovalReq approvalDTO,
                                                                       PlcCaseApplyRecord caseApplyRecord) {
        // 审批状态
        ApplyStatus applyStatus = INameConvertEnumUtils.convertToEnum(ApplyStatus.class, approvalDTO.getApplyStatus());
        if (applyStatus == null) {
            log.error("applyStatus error,applyNo:{},applyStatus:{}", caseApplyRecord.getApplyNo(), approvalDTO.getApplyStatus());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "审批状态错误，请联系系统管理员！");
        }
        Date now = new Date();
        String approvalOpinion = approvalDTO.getApprovalOpinion();
        PlcCaseApplyRecordHistory caseApplyRecordHistory = new PlcCaseApplyRecordHistory();
        caseApplyRecordHistory.setApplyNo(caseApplyRecord.getApplyNo());
        caseApplyRecordHistory.setApplyCategory(caseApplyRecord.getApplyCategory());
        caseApplyRecordHistory.setApplyUserId(caseApplyRecord.getApplyUserId());
        caseApplyRecordHistory.setApplyRealName(caseApplyRecord.getApplyRealName());
        caseApplyRecordHistory.setApplyTime(caseApplyRecord.getApplyTime());
        caseApplyRecordHistory.setApprovalTime(now);
        caseApplyRecordHistory.setApplyStatus(applyStatus.name());
        caseApplyRecordHistory.setApprovalOpinion(approvalOpinion);
        caseApplyRecordHistory.setApprovalUserId(userModel.getUserId());
        caseApplyRecordHistory.setApprovalRealName(userModel.getRealName());
        caseApplyRecordHistory.setOperatorId(userModel.getUserId());
        caseApplyRecordHistory.setOperatorRealName(userModel.getRealName());
        caseApplyRecordHistory.setTaskCode(caseApplyRecord.getTaskCode());
        caseApplyRecordHistory.setStep(caseApplyRecord.getStep());
        return caseApplyRecordHistory;
    }

    /**
     * 组装自动审批历史记录
     *
     * @param approvalUserId   审批人Id
     * @param approvalRealName 审批人姓名
     * @param caseApplyRecord  caseApplyRecord
     * @param step             step
     * @return PlcCaseApplyRecordHistory
     */
    private PlcCaseApplyRecordHistory assembleApprovalCaseApplyHistoryWhenAutoApproval(Long approvalUserId,
                                                                                       String approvalRealName,
                                                                                       PlcCaseApplyRecord caseApplyRecord,
                                                                                       Integer step) {
        Date now = new Date();
        PlcCaseApplyRecordHistory caseApplyRecordHistory = new PlcCaseApplyRecordHistory();
        caseApplyRecordHistory.setApplyNo(caseApplyRecord.getApplyNo());
        caseApplyRecordHistory.setApplyCategory(caseApplyRecord.getApplyCategory());
        caseApplyRecordHistory.setApplyUserId(caseApplyRecord.getApplyUserId());
        caseApplyRecordHistory.setApplyRealName(caseApplyRecord.getApplyRealName());
        caseApplyRecordHistory.setApplyTime(caseApplyRecord.getApplyTime());
        caseApplyRecordHistory.setApprovalTime(now);
        caseApplyRecordHistory.setApplyStatus(ApplyStatus.PASS.name());
        caseApplyRecordHistory.setApprovalOpinion("系统自动审批通过，发起人的角色同审批角色或审批步骤角色相同归并审批。");
        caseApplyRecordHistory.setApprovalUserId(approvalUserId);
        caseApplyRecordHistory.setApprovalRealName(approvalRealName);
        caseApplyRecordHistory.setOperatorId(approvalUserId);
        caseApplyRecordHistory.setOperatorRealName(approvalRealName);
        caseApplyRecordHistory.setTaskCode(caseApplyRecord.getTaskCode());
        caseApplyRecordHistory.setStep(step);
        return caseApplyRecordHistory;
    }

    /**
     * 组装审批历史记录
     *
     * @param caseApplyRecord 审批
     * @param approvalOpinion 审批意见
     * @return PlcCaseApplyRecordHistory
     */
    private PlcCaseApplyRecordHistory assembleCaseApplyHistoryBySystem(PlcCaseApplyRecord caseApplyRecord,
                                                                       String applyStatus,
                                                                       String approvalOpinion) {
        Date now = new Date();
        PlcCaseApplyRecordHistory caseApplyRecordHistory = new PlcCaseApplyRecordHistory();
        caseApplyRecordHistory.setApplyNo(caseApplyRecord.getApplyNo());
        caseApplyRecordHistory.setApplyCategory(caseApplyRecord.getApplyCategory());
        caseApplyRecordHistory.setApplyUserId(caseApplyRecord.getApplyUserId());
        caseApplyRecordHistory.setApplyRealName(caseApplyRecord.getApplyRealName());
        caseApplyRecordHistory.setApplyTime(caseApplyRecord.getApplyTime());
        caseApplyRecordHistory.setApprovalTime(now);
        caseApplyRecordHistory.setApplyStatus(applyStatus);
        caseApplyRecordHistory.setApprovalOpinion(approvalOpinion);
        caseApplyRecordHistory.setApprovalUserId(0L);
        caseApplyRecordHistory.setApprovalRealName(Constants.SYSTEM_STR);
        caseApplyRecordHistory.setOperatorId(0L);
        caseApplyRecordHistory.setOperatorRealName(Constants.SYSTEM_STR);
        caseApplyRecordHistory.setTaskCode(caseApplyRecord.getTaskCode());
        caseApplyRecordHistory.setStep(caseApplyRecord.getStep());
        return caseApplyRecordHistory;
    }

}
