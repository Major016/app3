package cn.fintecher.fplms.service.service;

import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalFileReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalMyRecordReq;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalSensitiveDetailReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalFileResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalSensitiveDetailResp;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.MyBeanUtils;
import cn.fintecher.fplms.entity.domain.CaseApplyRecord;
import cn.fintecher.fplms.entity.domain.CaseApplyRecordHistory;
import cn.fintecher.fplms.entity.domain.QCaseApplyRecord;
import cn.fintecher.fplms.entity.domain.QCaseApplyRecordHistory;
import cn.fintecher.fplms.service.dto.approval.ApprovalDTO;
import cn.fintecher.fplms.service.dto.approval.CaseApplyRecordDTO;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordRequestBase;
import cn.fintecher.fplms.service.model.request.DealApplyRequest;
import cn.fintecher.fplms.service.model.response.ApplyDetailResponse;
import cn.fintecher.fplms.service.model.response.ApplyResponse;
import cn.fintecher.fplms.service.model.response.CaseApplyHistoryResponse;
import cn.fintecher.fplms.service.model.response.CaseApplyRecordResponse;
import cn.fintecher.fplms.service.repository.CaseApplyRecordHistoryRepository;
import cn.fintecher.fplms.service.repository.CaseApplyRecordRepository;
import cn.fintecher.fplms.service.service.approval.Approval;
import cn.fintecher.fplms.service.utils.ExceptionUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.reflect.TypeToken;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: qijigui
 * @Date: 2018-10-09 11:42
 * @Description:
 */
@Service
public class CaseApplyRecordService {
    private static final Logger logger = LoggerFactory.getLogger(CaseApplyRecordService.class);
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CaseApplyRecordRepository caseApplyRecordRepository;
    @Autowired
    private CaseApplyRecordHistoryRepository caseApplyRecordHistoryRepository;
    @Autowired
    private AresPlusFeignClient aresPlusFeignClient;
    @Autowired
    private DistributedLock distributedLock;

    /**
     * @param applyId
     * @param userModel
     * @return
     */
    public CaseApplyRecordResponse getAccountApplyDetails(Long applyId, UserModel userModel) {
        CaseApplyRecordResponse response = new CaseApplyRecordResponse();
        Optional<CaseApplyRecord> optional = caseApplyRecordRepository.findById(applyId);
        if (optional.isPresent()) {
            MyBeanUtils.copyProperties(optional.get(), response);
        }
        response.setAgentCode(userModel.getUserCode());
        return response;
    }

    /**
     * 发起申请
     *
     * @param request 入参
     * @param userModel 用户
     */
    public ApplyResponse createApproval(CaseApplyRecordCommonRequest request, UserModel userModel) {
        Approval approval = Approval.ApplyCategory2Strategy.get(request.getApplyCategory());
        return approval.createApproval(request, userModel);
    }

    /**
     * 发起申请
     *
     * @param applyNo       审批号
     * @param applyCategory 审批类型
     * @param userModel     用户
     */
    public void tryAutoApprove(String applyNo, ApplyCategory applyCategory, UserModel userModel) {
        Approval approval = Approval.ApplyCategory2Strategy.get(applyCategory);
        approval.tryAutoApprove(applyNo, userModel);
    }

    /**
     * 审批处理
     *
     * @param dealApplyRequest 入参
     * @param userModel        用户
     */
    public void tryApprove(DealApplyRequest dealApplyRequest, UserModel userModel) {
        ApplyStatus applyStatus = dealApplyRequest.getApplyStatus();
        String approvalOpinion = dealApplyRequest.getApprovalOpinion();
        Optional.ofNullable(dealApplyRequest.getApplys())
                .ifPresent(applyList -> applyList.forEach(apply -> {
                    String applyNo = apply.getApplyNo();
                    Integer step = apply.getStep();
                    String lockKey = DistributedLockConstant.APPROVE_LOCK + applyNo;
                    boolean isLock = distributedLock.tryLock(lockKey);
                    if (isLock) {
                        try {
                            ApprovalDTO approvalDTO = ApprovalDTO.builder()
                                    .applyNo(applyNo)
                                    .step(step)
                                    .applyStatus(applyStatus)
                                    .approvalOpinion(approvalOpinion).build();
                            this.approve(approvalDTO, userModel);
                        } catch (Exception e) {
                            ExceptionUtil.dealFeignClientExceptionLog(e, "error,applyNo:{}", applyNo);
                            throw e;
                        } finally {
                            distributedLock.unlock(lockKey);
                        }
                    }
                }));
    }

    /**
     * 审批
     *
     * @param approvalDTO 入参
     * @param userModel   用户
     */
    private void approve(ApprovalDTO approvalDTO, UserModel userModel) {
        String applyNo = approvalDTO.getApplyNo();
        ApplyCategory applyCategory = caseApplyRecordRepository.queryApplyCategoryByApplyNo(applyNo);
        Approval approval = Approval.ApplyCategory2Strategy.get(applyCategory);
        approval.approve(approvalDTO, userModel);
    }

    /**
     * 审批申请详情
     *
     * @param applyNo   申请号
     * @param userModel 用户
     * @return ApplyDetailResponse
     */
    public ApplyDetailResponse getApplyDetail(String applyNo, UserModel userModel) {
        ApplyCategory applyCategory = caseApplyRecordRepository.queryApplyCategoryByApplyNo(applyNo);
        if (applyCategory == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未找到该申请");
        }
        Approval approval = Approval.ApplyCategory2Strategy.get(applyCategory);
        return approval.getApproval(applyNo, userModel);
    }

    /**
     * 获取审批敏感数据
     *
     * @param req       req
     * @param userModel 用户
     * @return ApprovalSensitiveDetailResp
     */
    public ApprovalSensitiveDetailResp getApprovalSensitiveData(ApprovalSensitiveDetailReq req, UserModel userModel) {
        String applyNo = req.getApplyNo();
        // 查询类型
        ApplyCategory applyCategory = caseApplyRecordRepository.queryApplyCategoryByApplyNo(applyNo);
        if (applyCategory == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未找到该申请");
        }
        // 获取实现
        Approval approval = Approval.ApplyCategory2Strategy.get(applyCategory);
        // 获取文件
        return approval.getApprovalSensitiveData(req, userModel);
    }

    /**
     * 获取审批文件
     *
     * @param req       入参
     * @param userModel 用户
     * @return ApprovalFileResp
     */
    public ApprovalFileResp getApprovalFile(ApprovalFileReq req, UserModel userModel) {
        String applyNo = req.getApplyNo();
        // 查询类型
        ApplyCategory applyCategory = caseApplyRecordRepository.queryApplyCategoryByApplyNo(applyNo);
        if (applyCategory == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未找到该申请");
        }
        // 获取实现
        Approval approval = Approval.ApplyCategory2Strategy.get(applyCategory);
        // 获取文件
        return approval.getApprovalFile(req, userModel);
    }

    @Transactional(rollbackFor = Exception.class)
    public void revertVisitAssist(Long caseId) {
        Optional<CaseApplyRecord> caseApplyRecordOptional = Optional.empty();
        CaseApplyRecord caseApplyRecord = caseApplyRecordOptional.orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未找到该申请"));

        if (!Objects.equals(caseApplyRecord.getApplyStatus(), ApplyStatus.PENDING)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "此申请已处理,不能被撤回");
        }
        caseApplyRecordRepository.delete(caseApplyRecord);
    }

    /**
     * 查询历史审批记录
     *
     * @param taskId
     * @param userModel
     * @return
     */
    public List<CaseApplyHistoryResponse> recordHistory(Long taskId, UserModel userModel, ApplyCategory applyCategory) {
        Iterable<CaseApplyRecordHistory> caseApplyRecordHistories = caseApplyRecordHistoryRepository.findAll(
                QCaseApplyRecordHistory.caseApplyRecordHistory.applyCategory.eq(applyCategory), new Sort(Sort.Direction.ASC, "approvalTime"));
        Type listType = new TypeToken<List<CaseApplyHistoryResponse>>() {
        }.getType();
        return modelMapper.map(IterableUtils.toList(caseApplyRecordHistories), listType);
    }

    public void autoReject(List<String> caseNumberList,String type) {
        int tempStep = 0;
        if (Objects.nonNull(caseNumberList)) {
            for (String caseNumber : caseNumberList) {
                Iterable<CaseApplyRecord> caseApplyRecordIterable = caseApplyRecordRepository.findAll(QCaseApplyRecord.caseApplyRecord.applyStatus.eq(ApplyStatus.PENDING));
                Type listType = new TypeToken<List<CaseApplyRecord>>() {
                }.getType();
                List<CaseApplyRecord> caseApplyRecordList = modelMapper.map(IterableUtils.toList(caseApplyRecordIterable), listType);
                if (caseApplyRecordList.size() != 0) {
                    for (CaseApplyRecord caseApplyRecord : caseApplyRecordList) {

                    }
                }
            }
        }
    }

    /**
     * 审批管理-审批查询
     *
     * @param caseApplyRecordRequest caseApplyRecordRequest
     * @param pageable               pageable
     * @return Page<CaseApplyRecordResponse>
     */
    public Page<CaseApplyRecordResponse> queryAllApplyRecord(CaseApplyRecordRequestBase caseApplyRecordRequest, Pageable pageable) {
        String applyCategory =
                Optional.ofNullable(caseApplyRecordRequest.getApplyCategory()).map(Enum::toString).orElse(null);
        String applyStatus =
                Optional.ofNullable(caseApplyRecordRequest.getApplyStatus()).map(Enum::toString).orElse(null);
        Page<Map<String, Object>> caseApplyRecordMapPage =
                caseApplyRecordRepository.queryAllApplyRecord(caseApplyRecordRequest.getApplyNo(), applyCategory,
                        caseApplyRecordRequest.getCaseNumber(), caseApplyRecordRequest.getBatchNumber(), applyStatus, caseApplyRecordRequest.getApplyRealName()
                        , caseApplyRecordRequest.getApplyTimeStart(), caseApplyRecordRequest.getApplyTimeEnd(), pageable);
        return this.assemblePageCaseApplyRecord(caseApplyRecordMapPage);
    }

    /**
     * 审批管理-我的申请
     *
     * @param req       req
     * @param userModel 用户
     * @return PageResponse<ApprovalMyRecordResp>
     */
    public PageResponse<ApprovalMyRecordResp> queryMyApplyRecord(ApprovalMyRecordReq req, UserModel userModel) {
        req.setUserId(userModel.getUserId());
        req.setPage(Optional.ofNullable(req.getPage()).orElse(0) + 1);
        return aresPlusFeignClient.getMyApprovalRecord(req);
    }

    /**
     * 审批管理-我的审批-待处理
     *
     * @param caseApplyRecordRequest caseApplyRecordRequest
     * @param pageable               pageable
     * @param userModel              用户
     * @return Page<CaseApplyRecordResponse>
     */
    public Page<CaseApplyRecordResponse> queryApprovalPendingRecord(CaseApplyRecordRequestBase caseApplyRecordRequest, Pageable pageable, UserModel userModel) {
        String applyCategory =
                Optional.ofNullable(caseApplyRecordRequest.getApplyCategory()).map(Enum::toString).orElse(null);
        String applyStatus =
                Optional.ofNullable(caseApplyRecordRequest.getApplyStatus()).map(Enum::toString).orElse(null);
        List<Long> roleIdList = new ArrayList<>(userModel.getRoleIds());
        List<Long> deptIdList = userModel.getDeptIds();
        List<Long> deptAllUserId = userModel.getDeptAllUserId();
        logger.info("userName:{}, roleId:{}, deptIds:{}", userModel.getUserName(), roleIdList, deptIdList);
        Page<Map<String, Object>> caseApplyRecordMapPage =
                caseApplyRecordRepository.queryApprovalPendingRecord(caseApplyRecordRequest.getApplyNo(), roleIdList, deptIdList, deptAllUserId, applyCategory,
                        caseApplyRecordRequest.getCaseNumber(), caseApplyRecordRequest.getBatchNumber(), applyStatus, caseApplyRecordRequest.getApplyRealName()
                        , caseApplyRecordRequest.getApplyTimeStart(), caseApplyRecordRequest.getApplyTimeEnd(), pageable);
        return this.assemblePageCaseApplyRecordForApprovalPending(caseApplyRecordMapPage);
    }

    /**
     * 审批管理-我的审批-已处理
     *
     * @param caseApplyRecordRequest caseApplyRecordRequest
     * @param pageable               pageable
     * @param userModel              用户
     * @return Page<CaseApplyRecordResponse>
     */
    public Page<CaseApplyRecordResponse> queryApprovalHistory(CaseApplyRecordRequestBase caseApplyRecordRequest, Pageable pageable, UserModel userModel) {
        String applyCategory =
                Optional.ofNullable(caseApplyRecordRequest.getApplyCategory()).map(Enum::toString).orElse(null);
        String applyStatus =
                Optional.ofNullable(caseApplyRecordRequest.getApplyStatus()).map(Enum::toString).orElse(null);
        Page<Map<String, Object>> caseApplyRecordMapPage =
                caseApplyRecordRepository.queryApprovalHistory(caseApplyRecordRequest.getApplyNo(), userModel.getUserId(), applyCategory,
                        caseApplyRecordRequest.getCaseNumber(), caseApplyRecordRequest.getBatchNumber(), applyStatus, caseApplyRecordRequest.getApplyRealName()
                        , caseApplyRecordRequest.getApplyTimeStart(), caseApplyRecordRequest.getApplyTimeEnd(), pageable);
        return this.assemblePageCaseApplyRecord(caseApplyRecordMapPage);
    }

    /**
     * 组装我的审批-待处理-审批分页数据
     *
     * @param caseApplyRecordMapPage 审批分页数据
     * @return Page<CaseApplyRecordResponse>
     */
    private Page<CaseApplyRecordResponse> assemblePageCaseApplyRecordForApprovalPending(Page<Map<String, Object>> caseApplyRecordMapPage) {
        List<Map<String, Object>> content = caseApplyRecordMapPage.getContent();
        if (CollectionUtils.isEmpty(content)) {
            return Page.empty();
        }
        List<CaseApplyRecordResponse> caseApplyRecordResponseList = content.stream().map(caseApplyRecordMap -> {
            CaseApplyRecordDTO caseApplyRecordDTO =
                    JSON.parseObject(JSON.toJSONString(caseApplyRecordMap), CaseApplyRecordDTO.class);
            CaseApplyRecordResponse caseApplyRecordResponse = new CaseApplyRecordResponse();
            BeanUtils.copyProperties(caseApplyRecordDTO, caseApplyRecordResponse);
            caseApplyRecordResponse.setCanApprove(true);
            return caseApplyRecordResponse;
        }).collect(Collectors.toList());
        return new PageImpl<>(caseApplyRecordResponseList, caseApplyRecordMapPage.getPageable(), caseApplyRecordMapPage.getTotalElements());
    }

    /**
     * 组装审批分页数据
     *
     * @param caseApplyRecordMapPage 审批分页数据
     * @return Page<CaseApplyRecordResponse>
     */
    private Page<CaseApplyRecordResponse> assemblePageCaseApplyRecord(Page<Map<String, Object>> caseApplyRecordMapPage) {
        List<Map<String, Object>> content = caseApplyRecordMapPage.getContent();
        if (CollectionUtils.isEmpty(content)) {
            return Page.empty();
        }
        List<CaseApplyRecordResponse> caseApplyRecordResponseList = content.stream().map(caseApplyRecordMap -> {
            CaseApplyRecordDTO caseApplyRecordDTO =
                    JSON.parseObject(JSON.toJSONString(caseApplyRecordMap), CaseApplyRecordDTO.class);
            CaseApplyRecordResponse caseApplyRecordResponse = new CaseApplyRecordResponse();
            BeanUtils.copyProperties(caseApplyRecordDTO, caseApplyRecordResponse);
            return caseApplyRecordResponse;
        }).collect(Collectors.toList());
        return new PageImpl<>(caseApplyRecordResponseList, caseApplyRecordMapPage.getPageable(), caseApplyRecordMapPage.getTotalElements());
    }

}
