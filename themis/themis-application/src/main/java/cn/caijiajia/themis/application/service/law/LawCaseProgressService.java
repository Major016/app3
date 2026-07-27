package cn.caijiajia.themis.application.service.law;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.converter.law.LawCaseProgressConverter;
import cn.caijiajia.themis.application.manager.law.LawCaseAuthManager;
import cn.caijiajia.themis.application.manager.system.EnAndDecryptionManager;
import cn.caijiajia.themis.application.manager.system.OperationLogManger;
import cn.caijiajia.themis.application.service.file.FileService;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.*;
import cn.caijiajia.themis.domain.system.SysUserBO;
import cn.caijiajia.themis.dto.req.law.LawCaseProgressAddReq;
import cn.caijiajia.themis.dto.req.law.LawCaseProgressAttachInfoReq;
import cn.caijiajia.themis.dto.req.law.LawCaseProgressEditReq;
import cn.caijiajia.themis.dto.resp.PageResp;
import cn.caijiajia.themis.dto.resp.law.FileUploadInfoResp;
import cn.caijiajia.themis.dto.resp.law.LawCaseProgressDetailResp;
import cn.caijiajia.themis.dto.resp.law.LawCaseProgressListResp;
import cn.caijiajia.themis.infrastructure.config.Configs;
import cn.caijiajia.themis.infrastructure.themis.dao.FileUploadInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawBatchInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.dao.LawCaseProgressInfoDAO;
import cn.caijiajia.themis.infrastructure.themis.pojo.FileUploadInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawBatchInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseProgressInfo;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * The type Law case progress service.
 *
 * @Author dengyuanshuai
 * @Description 案件进展
 * @Date 2023 /9/23
 */
@Slf4j
@Service
public class LawCaseProgressService {
    @Resource
    private LawCaseProgressInfoDAO lawCaseProgressInfoDAO;

    @Resource
    private LawCaseProgressConverter lawCaseProgressConverter;

    @Resource
    private FileUploadInfoDAO fileUploadInfoDAO;

    @Resource
    private Configs configs;

    @Resource
    private LawCaseInfoDAO lawCaseInfoDAO;

    @Resource
    private LawCaseAuthManager lawCaseAuthManager;

    @Resource
    private EnAndDecryptionManager enAndDecryptionManager;

    @Resource
    private FileService fileService;

    @Resource
    private OperationLogManger operationLogManger;
    @Resource
    private LawBatchInfoDAO lawBatchInfoDAO;
    /**
     * 获取下个可新增的案件进展列表
     *
     * @param orderNo           the order no
     * @param excludeProgressId the exclude progress id
     * @return List<String> next case progress
     */
    public List<String> getNextCaseProgress(String orderNo,Long excludeProgressId) {
        String latestCaseProgress = getLatestCaseProgressType(orderNo,excludeProgressId);
        String mode = getLawsuitMode(orderNo);
        // 获取案件进展配置
        Map<String, List<String>> caseProgressMap;
        if (StringUtils.isBlank(mode) || LawMode.PROXY.getCode().equals(mode) || LawMode.DEBT_FOR_DEBT.getCode().equals(mode)) {
            caseProgressMap = configs.getCaseProgressMap();
        } else {
            caseProgressMap = configs.getCaseArbProgressMap();
        }
        if (caseProgressMap == null) {
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_NEXT_NOT_EXISTS.getCode(), ResponseCode.CASE_PROGRESS_NEXT_NOT_EXISTS.getMsg());
        }
        // 获取下一个案件进展
        List<String> nextCaseProgress = caseProgressMap.get(latestCaseProgress);
        if (CollectionUtils.isEmpty(nextCaseProgress)) {
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_NEXT_NOT_EXISTS.getCode(), ResponseCode.CASE_PROGRESS_NEXT_NOT_EXISTS.getMsg());
        }
        return nextCaseProgress;
    }

    /**
     * 获取案件模式
     * @param orderNo
     * @return
     */
    public String getLawsuitMode(String orderNo){
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if(lawCaseInfo==null||StringUtils.isBlank(lawCaseInfo.getBatchNo())){
            return null;
        }
        LawBatchInfo lawBatchInfo = lawBatchInfoDAO.selectByBatchNo(lawCaseInfo.getBatchNo());
        if(lawBatchInfo==null){
            return null;
        }
        return lawBatchInfo.getLawsuitMode();
    }


    /**
     * 分页查看案件进展列表
     *
     * @param orderNo      订单号
     * @param pageNum      页码
     * @param pageSize     每页大小
     * @param caseListType 案件池类型
     * @return PageResp<LawCaseProgressListResp> page resp
     */
    public PageResp<LawCaseProgressListResp> queryLawCaseProgressListPage(String orderNo, int pageNum, int pageSize, CaseListType caseListType) {
        //案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
        //分页查询
        Page<LawCaseProgressInfo> page = PageHelper.startPage(pageNum, pageSize);
        List<LawCaseProgressInfo> lawCaseProgressInfos = lawCaseProgressInfoDAO.selectByOrderNo(orderNo);
        if (CollectionUtils.isEmpty(lawCaseProgressInfos)) {
            return PageResp.empty();
        }
        List<LawCaseProgressListResp> lawCaseProgressListRespList = lawCaseProgressInfos.stream().map(lawCaseProgressConverter::lawCaseProgress2LawCaseProgressListResp).collect(Collectors.toList());
        //查看编辑权限设置
        for (LawCaseProgressListResp lawCaseProgressListResp : lawCaseProgressListRespList) {
            this.applyDataAuthLawCaseProgressListResp(lawCaseProgressListResp, lawCaseInfo, caseListType);
        }
        return PageResp.of(page.getTotal(), page.getPages(), lawCaseProgressListRespList);
    }

    /**
     * 添加案件进展
     *
     * @param lawCaseProgressAddReq req
     * @param caseListType          案件池类型
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void addLawCaseProgress(LawCaseProgressAddReq lawCaseProgressAddReq, CaseListType caseListType) {
        String orderNo = lawCaseProgressAddReq.getOrderNo();
        LawCaseInfo lawCaseInfo = this.convertAfterCheck(lawCaseProgressAddReq.getProgressType(), caseListType, orderNo);
        SysUserBO userBO = UserContext.get();
        LawCaseProgressInfo lawCaseProgressInfo = new LawCaseProgressInfo();
        lawCaseProgressInfo.setOrderNo(orderNo);
        lawCaseProgressInfo.setCompanyCode(lawCaseInfo.getCompanyCode());
        lawCaseProgressInfo.setBatchNo(lawCaseInfo.getBatchNo());
        lawCaseProgressInfo.setProgressType(lawCaseProgressAddReq.getProgressType());
        lawCaseProgressInfo.setProgressContent(lawCaseProgressAddReq.getProgressContent());
        lawCaseProgressInfo.setCreatedBy(userBO.getRealName());
        lawCaseProgressInfo.setUpdatedBy(userBO.getRealName());
        lawCaseProgressInfoDAO.insertSelective(lawCaseProgressInfo);
        Long id = lawCaseProgressInfo.getId();
        // 保存附件
        batchInsertFileUploadInfo(id, FileUploadLinkType.CASE_PROCESS_INFO, userBO.getRealName(), lawCaseProgressAddReq.getAttachContent());
        // 更新案件最新进展状态
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        updateLawCaseInfo.setId(lawCaseInfo.getId());
        updateLawCaseInfo.setCaseProgress(lawCaseProgressAddReq.getProgressType());
        updateLawCaseInfo.setUpdatedBy(userBO.getRealName());
        lawCaseInfoDAO.updateByPrimaryKeySelective(updateLawCaseInfo);
    }

    /**
     * Convert after check law case info.
     *
     * @param progressType the progress type
     * @param caseListType the case list type
     * @param orderNo      the order no
     * @return the law case info
     */
    public LawCaseInfo convertAfterCheck(String progressType, CaseListType caseListType, String orderNo) {
        //案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
        // 案件进展check
        List<String> nextCaseProgress = getNextCaseProgress(orderNo,null);
        if (CollectionUtils.isEmpty(nextCaseProgress) || !nextCaseProgress.contains(progressType)) {
            log.info("增加案件进展失败，progressType={} nextCaseProgress={} ", progressType,nextCaseProgress);
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode(), ResponseCode.CASE_PROGRESS_TYPE_INVALID.getMsg());
        }
        return lawCaseInfo;
    }

    /**
     * 查看案件进展详情
     *
     * @param id           id
     * @param caseListType 案件池类型
     * @return LawCaseProgressDetailResp law case progress detail resp
     */
    public LawCaseProgressDetailResp queryLawCaseProgressDetail(Long id, CaseListType caseListType) {
        LawCaseProgressInfo lawCaseProgressInfo = lawCaseProgressInfoDAO.selectByPrimaryKey(id);
        if(Objects.isNull(lawCaseProgressInfo)){
            log.info("案件进展不存在");
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_NOT_EXISTS.getCode(),ResponseCode.CASE_PROGRESS_NOT_EXISTS.getMsg());
        }
        String orderNo = lawCaseProgressInfo.getOrderNo();
        //案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            log.info("案件不存在 orderNo={}",orderNo);
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
        // 查看权限校验
        String currentCompanyCode = lawCaseInfo.getCompanyCode();
        String progressCompanyCode = lawCaseProgressInfo.getCompanyCode();
        int lawCaseProgressReadable = this.getLawCaseProgressReadable(currentCompanyCode, progressCompanyCode, caseListType);
        if(lawCaseProgressReadable == 0){
            log.info("无查看权限 lawCaseInfo={} lawCaseProgressInfo={}",lawCaseInfo,lawCaseProgressInfo);
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_DETAIL_READABLE_ERROR.getCode(),ResponseCode.CASE_PROGRESS_DETAIL_READABLE_ERROR.getMsg());
        }
        LawCaseProgressDetailResp lawCaseProgressDetailResp = lawCaseProgressConverter.lawCaseProgress2LawCaseProgressDetailResp(lawCaseProgressInfo);
        List<FileUploadInfo> fileUploadInfos = fileUploadInfoDAO.selectByLinkIdAndLinkType(id, FileUploadLinkType.CASE_PROCESS_INFO.name());
        if(!CollectionUtils.isEmpty(fileUploadInfos)){
            List<FileUploadInfoResp> fileUploadInfoRespList = fileUploadInfos.stream().map(fileUploadInfo -> FileUploadInfoResp.builder()
                    .fileName(fileUploadInfo.getFileName())
                    .filePath(fileUploadInfo.getFilePath())
                    .fileIdEn(enAndDecryptionManager.encryptFileId(fileUploadInfo.getId()))
                    .bizType(fileUploadInfo.getBizType())
                    .fileId(fileUploadInfo.getId())
                    .createdAt(fileUploadInfo.getCreatedAt())
                    .createdBy(fileUploadInfo.getCreatedBy())
                    .build()).collect(Collectors.toList());
            lawCaseProgressDetailResp.setAttachContent(fileUploadInfoRespList);
        }
       return lawCaseProgressDetailResp;
    }

    /**
     * 编辑案件进展
     *
     * @param lawCaseProgressEditReq req
     * @param caseListType           案件池类型
     */
    @Transactional(transactionManager = "transactionManager0",rollbackFor = Exception.class)
    public void editLawCaseProgressDetail(LawCaseProgressEditReq lawCaseProgressEditReq, CaseListType caseListType) {
        Long id = lawCaseProgressEditReq.getId();
        LawCaseProgressInfo lawCaseProgressInfo = lawCaseProgressInfoDAO.selectByPrimaryKey(id);
        if(Objects.isNull(lawCaseProgressInfo)){
            log.info("案件进展不存在lawCaseProgressEditReq={}",lawCaseProgressEditReq);
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_NOT_EXISTS.getCode(),ResponseCode.CASE_PROGRESS_NOT_EXISTS.getMsg());
        }
        String orderNo = lawCaseProgressInfo.getOrderNo();
        //案件权限check
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            log.info("案件不存在 orderNo={}",orderNo);
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        lawCaseAuthManager.checkCaseAuth(lawCaseInfo.getCompanyCode(), lawCaseInfo.getCaseStatus(), caseListType);
        //编辑权限校验
        String currentBatchNo = lawCaseInfo.getBatchNo();
        String progressBatchNo = lawCaseProgressInfo.getBatchNo();
        String currentCompanyCode = lawCaseInfo.getCompanyCode();
        String progressCompanyCode = lawCaseProgressInfo.getCompanyCode();
        int lawCaseProgressEditable = this.getLawCaseProgressEditable(currentBatchNo, progressBatchNo, currentCompanyCode, progressCompanyCode, caseListType);
        if (lawCaseProgressEditable == 0){
            log.info("无编辑权限 lawCaseProgressEditReq={} lawCaseInfo={} lawCaseProgressInfo={}",lawCaseProgressEditReq,lawCaseInfo,lawCaseProgressInfo);
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_DETAIL_EDITABLE_ERROR.getCode(),ResponseCode.CASE_PROGRESS_DETAIL_EDITABLE_ERROR.getMsg());
        }

        SysUserBO userBO = UserContext.get();

        //进展更新
        LawCaseProgressInfo updateLawCaseProgressInfo = new LawCaseProgressInfo();
        updateLawCaseProgressInfo.setId(id);
        updateLawCaseProgressInfo.setUpdatedBy(userBO.getRealName());
        // 案件进展是否能编辑，最新一条进展可以编辑状态
        LawCaseProgressInfo latestLawCaseProgressInfo = lawCaseProgressInfoDAO.selectLatestCreateByOrderNo(orderNo);
        if(!latestLawCaseProgressInfo.getId().equals(id)
                && StringUtils.isNotBlank(lawCaseProgressEditReq.getProgressType())
                && !lawCaseProgressEditReq.getProgressType().equals(lawCaseProgressInfo.getProgressType())){
            log.info("案件进展阶段不可编辑 latestId={},latestLawCaseProgressInfo={} lawCaseProgressEditReq={},lawCaseProgressInfo={}",id,latestLawCaseProgressInfo,lawCaseProgressEditReq,lawCaseProgressInfo);
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_TYPE_EDIT_NOT_ALLOWED.getCode(),ResponseCode.CASE_PROGRESS_TYPE_EDIT_NOT_ALLOWED.getMsg());
        }
        LawCaseInfo updateLawCaseInfo = new LawCaseInfo();
        if (latestLawCaseProgressInfo.getId().equals(id) && StringUtils.isNotBlank(lawCaseProgressEditReq.getProgressType())){
            List<String> nextCaseProgress = getNextCaseProgress(orderNo, latestLawCaseProgressInfo.getId());
            if(CollectionUtils.isEmpty(nextCaseProgress) || !nextCaseProgress.contains(lawCaseProgressEditReq.getProgressType())){
                log.info("编辑案件进展失败，案件进展非法lawCaseProgressAddReq={} nextCaseProgress={} ", lawCaseProgressEditReq,nextCaseProgress);
                throw new CjjClientException(ResponseCode.CASE_PROGRESS_TYPE_INVALID.getCode(), ResponseCode.CASE_PROGRESS_TYPE_INVALID.getMsg());
            }
            // 更新案件最新进展状态
            updateLawCaseInfo.setId(lawCaseInfo.getId());
            updateLawCaseInfo.setCaseProgress(lawCaseProgressEditReq.getProgressType());
            updateLawCaseInfo.setUpdatedBy(userBO.getRealName());
            updateLawCaseProgressInfo.setProgressType(lawCaseProgressEditReq.getProgressType());
        }
        updateLawCaseProgressInfo.setProgressContent(lawCaseProgressEditReq.getProgressContent());
        updateLawCaseProgressInfo.setUpdatedAt(new Date());
        lawCaseProgressInfoDAO.updateByPrimaryKeySelective(updateLawCaseProgressInfo);

        // 附件更新
        // 删除库里多余附件
        List<Long> currentFileIds = fileUploadInfoDAO.selectFileIdByLinkIdAndLinkType(id, FileUploadLinkType.CASE_PROCESS_INFO.name());
        List<Long> reqFileIds= new ArrayList<>();
        if(CollectionUtils.isNotEmpty(lawCaseProgressEditReq.getAttachContent())){
            reqFileIds = lawCaseProgressEditReq.getAttachContent().stream().filter(attachInfo -> Objects.nonNull(attachInfo.getFileId())).map(LawCaseProgressAttachInfoReq::getFileId).collect(Collectors.toList());
        }
        if(CollectionUtils.isNotEmpty(currentFileIds)){
            for (Long currentFileId : currentFileIds) {
                if(CollectionUtils.isEmpty(reqFileIds)|| !reqFileIds.contains(currentFileId)){
                    fileUploadInfoDAO.deleteByPrimaryKey(currentFileId);
                }
            }
        }
        // 新增附件
        if(CollectionUtils.isNotEmpty(lawCaseProgressEditReq.getAttachContent())){
            List<LawCaseProgressAttachInfoReq> attachInfoAddReqs = lawCaseProgressEditReq.getAttachContent().stream().filter(attachInfo -> Objects.isNull(attachInfo.getFileId())).collect(Collectors.toList());
            log.debug("需要增加的附件内容{}",attachInfoAddReqs);
            batchInsertFileUploadInfo(id, FileUploadLinkType.CASE_PROCESS_INFO, userBO.getRealName(), attachInfoAddReqs);
        }

        // 更新案件最新进展状态
        if(Objects.nonNull(updateLawCaseInfo.getId())){
            updateLawCaseInfo.setUpdatedAt(new Date());
            lawCaseInfoDAO.updateByPrimaryKeySelective(updateLawCaseInfo);
        }
    }

    /**
     * 查看附件
     *
     * @param idEn         idEn
     * @param logOperation logOperation
     * @return ResponseEntity<byte [ ]> response entity
     * @throws IOException e
     */
    public ResponseEntity<byte[]> downloadOrViewAttach(String idEn, LogOperation logOperation) throws IOException {
        String idStr = enAndDecryptionManager.decrypt(idEn);
        if (StringUtils.isBlank(idStr)) {
            throw new CjjClientException(ResponseCode.FILE_DOWNLOAD_ERROR.getCode(), ResponseCode.FILE_DOWNLOAD_ERROR.getMsg());
        }
        Long fileId = Long.parseLong(idStr);
        ResponseEntity<byte[]> responseEntity = fileService.downloadFileByFileId(fileId);
        Map<String, String> param = new HashMap<>(1);
        param.put("fileId", idStr);
        operationLogManger.addOperationLog(logOperation, param);
        return responseEntity;
    }


    /**
     * 获取最新的案件进展状态
     * 若最新案件进展批次与当前批次不一致，则返回初始化
     *
     * @param orderNo           the order no
     * @param excludeProgressId the exclude progress id
     * @return String latest case progress type
     */
    public String getLatestCaseProgressType(String orderNo,Long excludeProgressId) {
        LawCaseInfo lawCaseInfo = lawCaseInfoDAO.selectByOrderNo(orderNo);
        if (Objects.isNull(lawCaseInfo)) {
            log.info("案件不存在 orderNo={}",orderNo);
            throw new CjjClientException(ResponseCode.CASE_NOT_EXISTS.getCode(), ResponseCode.CASE_NOT_EXISTS.getMsg());
        }
        String currentBatchNo = lawCaseInfo.getBatchNo();
        if(StringUtils.isBlank(currentBatchNo)){
            log.info("案件当前批次不存在 lawCaseInfo={}",lawCaseInfo);
            throw new CjjClientException(ResponseCode.CASE_BATCH_NOT_EXISTS.getCode(),ResponseCode.CASE_BATCH_NOT_EXISTS.getMsg());
        }
        LawCaseProgressInfo lawCaseProgressInfo = lawCaseProgressInfoDAO.selectLatestCreateWithExcludeProgressIdByOrderNo(orderNo,excludeProgressId);
        if (Objects.isNull(lawCaseProgressInfo)) {
            return Constants.CASE_PROGRESS_INIT;
        }
        if(StringUtils.isBlank(lawCaseProgressInfo.getBatchNo())){
            log.info("案件进展批次不存在 lawCaseProgressInfo={}",lawCaseProgressInfo);
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_BATCH_NOT_EXISTS.getCode(),ResponseCode.CASE_PROGRESS_BATCH_NOT_EXISTS.getMsg());
        }
        if(!currentBatchNo.equals(lawCaseProgressInfo.getBatchNo())){
            return Constants.CASE_PROGRESS_INIT;
        }
        if(StringUtils.isBlank(lawCaseProgressInfo.getProgressType())){
            log.info("案件进展progressType不存在 lawCaseProgressInfo={}",lawCaseProgressInfo);
            throw new CjjClientException(ResponseCode.CASE_PROGRESS_TYPE_NOT_EXISTS.getCode(),ResponseCode.CASE_PROGRESS_TYPE_NOT_EXISTS.getMsg());
        }
        return lawCaseProgressInfo.getProgressType();
    }

    /**
     * 案件进展查看编辑权限设置
     *
     * @param lawCaseProgressListResp resp
     * @param lawCaseInfo             案件
     * @param caseListType            案件池类型
     */
    private void applyDataAuthLawCaseProgressListResp(LawCaseProgressListResp lawCaseProgressListResp, LawCaseInfo lawCaseInfo, CaseListType caseListType) {
        String currentBatchNo = lawCaseInfo.getBatchNo();
        String currentCompanyCode = lawCaseInfo.getCompanyCode();
        String progressBatchNo = lawCaseProgressListResp.getBatchNo();
        String progressCompanyCode = lawCaseProgressListResp.getCompanyCode();
        lawCaseProgressListResp.setEditable(this.getLawCaseProgressEditable(currentBatchNo, progressBatchNo, currentCompanyCode, progressCompanyCode, caseListType));
        lawCaseProgressListResp.setReadable(this.getLawCaseProgressReadable(currentCompanyCode, progressCompanyCode, caseListType));
        log.debug("lawCaseProgressListResp={},lawCaseInfo={},caseListType={}", lawCaseProgressListResp, lawCaseInfo, caseListType);
    }

    /**
     * 案件进展编辑权限
     * 编辑权限
     * 1.全部案件池、待分配案件池进入
     * 2.我的案件池&批次号相同&公司相同
     *
     * @param currentBatchNo      当前批次号
     * @param progressBatchNo     进展批次号
     * @param currentCompanyCode  当前公司Code
     * @param progressCompanyCode 进展公司Code
     * @param caseListType        案件池类型
     * @return int
     */
    private int getLawCaseProgressEditable(String currentBatchNo, String progressBatchNo, String currentCompanyCode, String progressCompanyCode, CaseListType caseListType) {
        if (!CaseListType.MY.equals(caseListType)) {
            return 1;
        }
        if (Objects.nonNull(currentBatchNo) && Objects.nonNull(progressBatchNo) && currentBatchNo.equals(progressBatchNo)
        && Objects.nonNull(currentCompanyCode) && Objects.nonNull(progressCompanyCode) && currentCompanyCode.equals(progressCompanyCode)) {
            return 1;
        }
        return 0;
    }

    /**
     * 案件进展查看权限
     * 1.全部案件池、待分配案件池进入
     * 2.我的案件池&与当前公司相同
     *
     * @param currentCompanyCode  当前公司Code
     * @param progressCompanyCode 进展公司Code
     * @param caseListType        案件池类型
     * @return int
     */
    private int getLawCaseProgressReadable(String currentCompanyCode, String progressCompanyCode, CaseListType caseListType) {
        if (!CaseListType.MY.equals(caseListType)) {
            return 1;
        }
        if (Objects.nonNull(currentCompanyCode) && Objects.nonNull(progressCompanyCode) && currentCompanyCode.equals(progressCompanyCode)) {
            return 1;
        }
        return 0;
    }

    /**
     * 批量插入附件
     * @param linkId
     * @param fileUploadLinkType
     * @param operator
     * @param attachContent
     */
    private void batchInsertFileUploadInfo(Long linkId, FileUploadLinkType fileUploadLinkType, String operator, List<LawCaseProgressAttachInfoReq> attachContent) {
        if (CollectionUtils.isEmpty(attachContent)) {
            return;
        }
        List<FileUploadInfo> fileUploadInfoList = attachContent.stream().filter(attachInfo -> StringUtils.isNotBlank(attachInfo.getFileName()) && StringUtils.isNotBlank(attachInfo.getFileIdEn()))
                .map(attachInfo -> {
                    FileUploadInfo fileUploadInfo = new FileUploadInfo();
                    fileUploadInfo.setLinkId(linkId);
                    fileUploadInfo.setLinkType(fileUploadLinkType.name());
                    fileUploadInfo.setFileName(attachInfo.getFileName());
                    String fileIdStr = enAndDecryptionManager.decrypt(attachInfo.getFileIdEn());
                    if(!StringUtils.isNumeric(fileIdStr)){
                        throw new CjjClientException(ResponseCode.CASE_PROGRESS_ATTACH_INFO_ERROR.getCode(),ResponseCode.CASE_PROGRESS_ATTACH_INFO_ERROR.getMsg());
                    }
                    FileUploadInfo fileUploadInfoTmp = fileUploadInfoDAO.selectByPrimaryKey(Long.parseLong(fileIdStr));
                    if(Objects.isNull(fileUploadInfoTmp)){
                        throw new CjjClientException(ResponseCode.CASE_PROGRESS_ATTACH_INFO_ERROR.getCode(),ResponseCode.CASE_PROGRESS_ATTACH_INFO_ERROR.getMsg());
                    }
                    fileUploadInfo.setFilePath(fileUploadInfoTmp.getFilePath());
                    fileUploadInfo.setBizType(attachInfo.getBizType());
                    fileUploadInfo.setCreatedBy(operator);
                    fileUploadInfo.setUpdatedBy(operator);
                    return fileUploadInfo;
                }).collect(Collectors.toList());
        fileUploadInfoDAO.batchInsert(fileUploadInfoList);
    }

    /**
     * Gets law case progress info.
     *
     * @param orderNo      the order no
     * @param progressType the progress type
     * @param excelData    the excel data
     * @return the law case progress info
     */
    public LawCaseProgressInfo getLawCaseProgressInfo(String orderNo, String progressType, Object excelData) {
        LawCaseInfo lawCaseInfo = this.convertAfterCheck(progressType, CaseListType.MY, orderNo);
        SysUserBO userBO = UserContext.get();
        LawCaseProgressInfo lawCaseProgressInfo = new LawCaseProgressInfo();
        lawCaseProgressInfo.setOrderNo(orderNo);
        lawCaseProgressInfo.setCompanyCode(lawCaseInfo.getCompanyCode());
        lawCaseProgressInfo.setBatchNo(lawCaseInfo.getBatchNo());
        lawCaseProgressInfo.setProgressType(progressType);
        lawCaseProgressInfo.setProgressContent(JsonUtil.writeValueAsString(excelData));
        lawCaseProgressInfo.setCreatedBy(userBO.getRealName());
        //页面展示的是更新人，导入时需设置当前导入人
        lawCaseProgressInfo.setUpdatedBy(userBO.getRealName());
        return lawCaseProgressInfo;
    }


    /**
     * Save and update progress.
     *
     * @param dataContainers the data containers
     */
    public void saveAndUpdateProgress(List<LawCaseProgressInfo> dataContainers) {
        List<List<LawCaseProgressInfo>> caseProgressPartitionList = Lists.partition(dataContainers, configs.getBatchSaveDataLimit());
        log.info("caseProgressPartitionList:{}", JSON.toJSONString(caseProgressPartitionList));
        caseProgressPartitionList.forEach(partitionList -> lawCaseProgressInfoDAO.batchInsertSelective(partitionList));
        caseProgressPartitionList.forEach(partitionList ->lawCaseInfoDAO.batchUpdateCaseProgress(partitionList));
    }
}
