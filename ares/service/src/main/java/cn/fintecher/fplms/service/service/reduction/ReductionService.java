package cn.fintecher.fplms.service.service.reduction;

import cn.caijiajia.accountingoperation.common.constants.WorkOrderStatusEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.QueryWorkOrderInfoReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryWorkOrderInfoResp;
import cn.caijiajia.accountingoperation.feignclient.CustomerAccountAdjustFeignClient;
import cn.caijiajia.collection.common.req.ReductionUserDataReq;
import cn.caijiajia.collection.common.resp.ReductionUserDataResp;
import cn.caijiajia.collection.feignclient.ReductionFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.UploadType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.ReductionMonthData;
import cn.fintecher.fplms.entity.domain.ReductionRule;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.model.ReductionMonthDataModel;
import cn.fintecher.fplms.service.model.request.ReductionRecordRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleListRequest;
import cn.fintecher.fplms.service.model.request.ReductionRuleRequest;
import cn.fintecher.fplms.service.model.response.ReductionMonthDataResponse;
import cn.fintecher.fplms.service.model.response.ReductionRecordResponse;
import cn.fintecher.fplms.service.model.response.ReductionRuleListResponse;
import cn.fintecher.fplms.service.model.response.ReductionRuleResponse;
import cn.fintecher.fplms.service.repository.ReductionMonthDataRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.UserRoleDataAuthService;
import cn.fintecher.fplms.service.utils.CheckVerifyUtils;
import cn.fintecher.fplms.service.utils.ExceptionUtil;
import cn.fintecher.fplms.service.utils.PriceFormatUtils;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.exception.ExcelCommonException;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 减免
 *
 * @author shijianpeng
 */
@Service
public class ReductionService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private ReductionFeignClient reductionFeignClient;
    @Resource
    private CustomerAccountAdjustFeignClient customerAccountAdjustFeignClient;
    @Resource
    private ReductionRuleService reductionRuleService;
    @Resource
    private UserRoleDataAuthService userRoleDataAuthService;
    @Resource
    private ReductionMonthDataRepository reductionMonthDataRepository;
    @Resource
    private SwitchConfigs switchConfigs;
    @Resource
    private DistributedLock distributedLock;

    @Resource
    private UserRepository userRepository;

    /**
     * 减免规则新增
     *
     * @param request   req
     * @param userModel 当前用户
     */
    public void addReductionRule(ReductionRuleRequest request, UserModel userModel) {
        String code = request.getCode();
        String lockKey = DistributedLockConstant.REDUCTION_RULE_SAVE_LOCK + code;
        // 获取锁
        boolean isLock = distributedLock.tryLock(lockKey);
        if (isLock) {
            try {
                // 校验
                reductionRuleService.checkReductionRuleWhenAdd(request);
                // 新增
                reductionRuleService.addReductionRule(request, userModel);
            } catch (Exception e) {
                logger.error("error,code:{}", code, e);
                throw e;
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
    }

    /**
     * 减免规则删除
     *
     * @param id        id
     * @param userModel 当前用户
     */
    public void deleteReductionRule(Long id, UserModel userModel) {
        // 获取规则
        ReductionRule reductionRule = reductionRuleService.checkReductionRuleWhenDelete(id);
        // 删除
        reductionRuleService.deleteReductionRule(reductionRule);
        logger.info("delete,id:{},userId:{}", id, userModel.getUserId());
    }

    /**
     * 减免规则修改
     *
     * @param id        id
     * @param request   req
     * @param userModel 当前用户
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateReductionRule(Long id, ReductionRuleRequest request, UserModel userModel) {
        String code = request.getCode();
        String lockKey = DistributedLockConstant.REDUCTION_RULE_SAVE_LOCK + code;
        // 获取锁
        boolean isLock = distributedLock.tryLock(lockKey);
        if (isLock) {
            try {
                // 校验
                reductionRuleService.checkReductionRuleWhenUpdate(id, request);
                // 修改
                reductionRuleService.updateReductionRule(id, request, userModel);
            } catch (Exception e) {
                logger.error("error,code:{}", code, e);
                throw e;
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
    }

    /**
     * 减免规则获取
     *
     * @param id id
     * @return ReductionRuleResponse
     */
    public ReductionRuleResponse getReductionRule(Long id) {
        // 获取数据
        return reductionRuleService.getReductionRule(id);
    }

    /**
     * 减免规则列表
     *
     * @param request request
     * @return Page<ReductionRuleListResponse>
     */
    public Page<ReductionRuleListResponse> getReductionRuleList(ReductionRuleListRequest request) {
        // 分页条件
        return reductionRuleService.getReductionRuleList(request);
    }

    /**
     * 减免月度数据上传
     *
     * @param file       file
     * @param uploadType uploadType
     * @param userModel  userModel
     * @return ReductionMonthDataResponse
     */
    public ReductionMonthDataResponse uploadRuleMonthData(MultipartFile file, UploadType uploadType, UserModel userModel) {
        // 校验上传类型
        if (!UploadType.addition.equals(uploadType) && !UploadType.cover.equals(uploadType)) {
            ReductionMonthDataResponse response = new ReductionMonthDataResponse();
            response.setIsSuccess(CommonFlag.NO);
            response.setErrorMsg(Collections.singletonList("上传类型不符合要求"));
            return response;
        }
        // 读取excel
        List<ReductionMonthDataModel> reductionMonthDataModelList = this.tryReadReductionMonthDataExcel(file);
        if (CollectionUtils.isEmpty(reductionMonthDataModelList)) {
            ReductionMonthDataResponse response = new ReductionMonthDataResponse();
            response.setIsSuccess(CommonFlag.NO);
            response.setErrorMsg(Collections.singletonList("请至少填写一条数据"));
            return response;
        }
        Date now = new Date();
        Long userId = userModel.getUserId();
        String userName = userModel.getUserName();
        List<String> allErrorList = new ArrayList<>();
        List<ReductionMonthData> reductionMonthDataList = new ArrayList<>();
        for (int i = 0; i < reductionMonthDataModelList.size(); i++) {
            ReductionMonthDataModel reductionMonthDataModel = reductionMonthDataModelList.get(i);
            List<String> errorList = this.checkRuleMonthData(i + 1, reductionMonthDataModel);
            if (CollectionUtils.isNotEmpty(errorList)) {
                allErrorList.addAll(errorList);
                continue;
            }
            // 校验数据
            ReductionMonthData reductionMonthData = reductionMonthDataRepository.queryByMonthAndRuleCode(reductionMonthDataModel.getMonthKey(), reductionMonthDataModel.getRuleCode());
            if (UploadType.addition.equals(uploadType)) {
                if (reductionMonthData != null) {
                    allErrorList.add("第" + (i + 1) + "行数据系统中已经存在");
                    continue;
                }
                reductionMonthData = new ReductionMonthData();
                reductionMonthData.setCreatedAt(now);
            }
            if (UploadType.cover.equals(uploadType)) {
                if (reductionMonthData == null) {
                    allErrorList.add("第" + (i + 1) + "行数据系统中不存在");
                    continue;
                }
            }
            reductionMonthData.setMonthKey(reductionMonthDataModel.getMonthKey());
            reductionMonthData.setRuleCode(reductionMonthDataModel.getRuleCode());
            reductionMonthData.setQueueName(reductionMonthDataModel.getQueueName());
            reductionMonthData.setCanAdjustNum(Integer.valueOf(reductionMonthDataModel.getCanAdjustNum()));
            reductionMonthData.setCanAdjustAmount(new BigDecimal(reductionMonthDataModel.getCanAdjustAmount()));
            reductionMonthData.setOperatorId(userId);
            reductionMonthData.setOperatorRealName(userName);
            reductionMonthData.setUpdatedAt(now);
            reductionMonthDataList.add(reductionMonthData);
        }
        if (CollectionUtils.isNotEmpty(allErrorList)) {
            ReductionMonthDataResponse response = new ReductionMonthDataResponse();
            response.setIsSuccess(CommonFlag.NO);
            response.setErrorMsg(allErrorList);
            return response;
        }
        // 批量保存
        reductionMonthDataRepository.saveAll(reductionMonthDataList);
        // 返回
        ReductionMonthDataResponse response = new ReductionMonthDataResponse();
        response.setIsSuccess(CommonFlag.YES);
        return response;
    }

    /**
     * 减免记录列表
     *
     * @param request   req
     * @param pageable  pageable
     * @param userModel 当期用户
     * @return Page<ReductionRecordResponse>
     */
    public Page<ReductionRecordResponse> getReductionRecordList(ReductionRecordRequest request, Pageable pageable, UserModel userModel) {
        int page = pageable.getPageNumber();
        int size = pageable.getPageSize();
        // 查询条件
        QueryWorkOrderInfoReq queryWorkOrderInfoReq = new QueryWorkOrderInfoReq();
        if (StringUtils.isNotBlank(request.getOperatorName())) {
            User user = userRepository.findByRealName(request.getOperatorName());
            if (Objects.isNull(user)) {
                return Page.empty();
            }
            queryWorkOrderInfoReq.setHandledIdList(Lists.newArrayList(user.getId()));
        }else {
            queryWorkOrderInfoReq.setHandledIdList(switchConfigs.getAresReductionDataAuthSwitch() == 1 ?
                    userRoleDataAuthService.getLimitUserIdByDataAuth(userModel) : userModel.getDeptAllUserId());
        }
        String uid = request.getUid();
        queryWorkOrderInfoReq.setUid(uid);
        queryWorkOrderInfoReq.setAdjustExceed(AdjustExceedEnum.resolve(request.getAdjustmentRange()));
        queryWorkOrderInfoReq.setAdjustType(request.getAdjustmentCategory());
        queryWorkOrderInfoReq.setTaskNo(request.getBpmNo());
        queryWorkOrderInfoReq.setMinAdjustAmount(PriceFormatUtils.getIntegerFormatValue(request.getAdjustmentAmountMin(), Boolean.FALSE));
        queryWorkOrderInfoReq.setMaxAdjustAmount(PriceFormatUtils.getIntegerFormatValue(request.getAdjustmentAmountMax(), Boolean.FALSE));
        queryWorkOrderInfoReq.setStatus(WorkOrderStatusEnum.getEnumByBizName(request.getStatus()));
        queryWorkOrderInfoReq.setStartDate(request.getCreatedAtStart());
        queryWorkOrderInfoReq.setEndDate(request.getCreatedAtEnd());
        queryWorkOrderInfoReq.setPageNum(page + 1);
        queryWorkOrderInfoReq.setPageSize(size);
        QueryWorkOrderInfoResp queryWorkOrderInfoResp = null;
        try {
            // 查询减免记录
            queryWorkOrderInfoResp = customerAccountAdjustFeignClient.queryWorkOrderInfo(queryWorkOrderInfoReq);
        } catch (Exception e) {
            logger.error("error,uid:{},", uid, e);
            // 处理熔断异常
            ExceptionUtil.dealSentinelException(e);
            throw e;
        }
        if (queryWorkOrderInfoResp == null) {
            logger.info("queryWorkOrderInfoResp is null,request:{}", request);
            return Page.empty();
        }
        // 减免记录列表
        List<QueryWorkOrderInfoResp.WorkOrderInfo> workOrderInfoList = queryWorkOrderInfoResp.getList();
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            logger.info("workOrderInfoList is empty,request:{}", request);
            return Page.empty();
        }
        List<ReductionRecordResponse> reductionRecordResponseList = workOrderInfoList.stream().map(this::assembleReductionRecordResponse).collect(Collectors.toList());
        return new PageImpl<>(reductionRecordResponseList, PageRequest.of(page, size), queryWorkOrderInfoResp.getCount());
    }

    /**
     * 校验
     *
     * @param rowIndex                rowIndex
     * @param reductionMonthDataModel reductionMonthDataModel
     * @return List<String>
     */
    private List<String> checkRuleMonthData(int rowIndex, ReductionMonthDataModel reductionMonthDataModel) {
        List<String> errors = new ArrayList<>();
        String queueName = reductionMonthDataModel.getQueueName();
        if (StringUtils.isBlank(queueName)) {
            errors.add("第" + rowIndex + "行【队列名】为空");
        }
        String ruleCode = reductionMonthDataModel.getRuleCode();
        if (StringUtils.isBlank(ruleCode)) {
            errors.add("第" + rowIndex + "行【规则码】为空");
        }
        String canAdjustAmount = reductionMonthDataModel.getCanAdjustAmount();
        if (StringUtils.isBlank(canAdjustAmount)) {
            errors.add("第" + rowIndex + "行【息费额度金额】为空");
            if (!CheckVerifyUtils.checkDECIMALS(canAdjustAmount)) {
                errors.add("第" + rowIndex + "行【息费额度金额】请保留小数点后两位小数");
            }
        }
        String canAdjustNum = reductionMonthDataModel.getCanAdjustNum();
        if (StringUtils.isBlank(canAdjustNum)) {
            errors.add("第" + rowIndex + "行【息费额度人头】为空");
            if (!CheckVerifyUtils.isNumeric(canAdjustNum)) {
                errors.add("第" + rowIndex + "行【息费额度人头】请填写正整数");
            }
        }
        String monthKey = reductionMonthDataModel.getMonthKey();
        if (StringUtils.isBlank(monthKey)) {
            errors.add("第" + rowIndex + "行【月份】为空");
        }
        return errors;
    }

    /**
     * 读取
     *
     * @param multipartFile multipartFile
     * @return List<ReductionMonthDataModel>
     */
    private List<ReductionMonthDataModel> tryReadReductionMonthDataExcel(MultipartFile multipartFile) {
        List<ReductionMonthDataModel> reductionMonthDataModelList;
        try {
            // 读取
            reductionMonthDataModelList = EasyExcelFactory.read(multipartFile.getInputStream(),
                    ReductionMonthDataModel.class, null).sheet().doReadSync();
        } catch (Exception e) {
            logger.error("error", e);
            if (e instanceof ExcelCommonException) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件解析失败,请重新上传");
            }
            if (e instanceof ExcelDataConvertException) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "文件数据转换有误,请确保数据正确性");
            }
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "System error");
        }
        return reductionMonthDataModelList;
    }

    /**
     * 组装减免记录
     *
     * @param workOrderInfo workOrderInfo
     * @return ReductionRecordResponse
     */
    private ReductionRecordResponse assembleReductionRecordResponse(QueryWorkOrderInfoResp.WorkOrderInfo workOrderInfo) {
        ReductionRecordResponse response = new ReductionRecordResponse();
        response.setBpmNo(workOrderInfo.getTaskNo());
        response.setUid(workOrderInfo.getUid());
        response.setStatus(workOrderInfo.getStatus());
        response.setAdjustmentRange(workOrderInfo.getAdjustExceed());
        response.setAdjustmentCategory(workOrderInfo.getAdjustType());
        response.setAdjustmentAmount(workOrderInfo.getAdjustAmount());
        response.setCreatedAt(workOrderInfo.getCreatedAt());
        Optional<User> userOpt = userRepository.findById(workOrderInfo.getHandleId());
        response.setOperatorName(userOpt.isPresent()? userOpt.get().getRealName() : null);
        return response;
    }

    /**
     * 减免账户信息获取V2
     *
     * @param userModel 用户
     * @return ReductionUserDataResp
     */
    public ReductionUserDataResp getAccountDataV2(UserModel userModel) {
        // 组装请求参数
        ReductionUserDataReq reductionUserDataReq = new ReductionUserDataReq();
        reductionUserDataReq.setHandlerId(userModel.getUserId());
        // 调用减免服务
        return reductionFeignClient.getUserData(reductionUserDataReq);
    }

}
