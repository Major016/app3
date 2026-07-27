package cn.caijiajia.aresplus.application.service.deduct;


import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionBatchReqV2;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionBatchResp;
import cn.caijiajia.accountingoperation.feignclient.ManualDeductFeignClient;
import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.repository.caseinfo.CaseInfoRecordRepository;
import cn.caijiajia.aresplus.application.repository.constantconfig.ConstantConfigRepository;
import cn.caijiajia.aresplus.application.repository.deduct.ManualDeductRepository;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.ExceptionUtil;
import cn.caijiajia.aresplus.application.utils.IdGenerator;
import cn.caijiajia.aresplus.application.utils.PriceFormatUtils;
import cn.caijiajia.aresplus.domain.bo.ManualDeductConfigBo;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualFrontDataReq;
import cn.caijiajia.aresplus.dto.req.deduct.DeductBatchManualReq;
import cn.caijiajia.aresplus.dto.resp.deduct.DeductBatchManualFrontDataResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcManualDeductMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcManualDeduct;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * 扣款
 *
 * @author ydeng
 */
@Slf4j
@Service
public class DeductService {
    @Resource
    private ManualDeductFeignClient manualDeductFeignClient;
    @Resource
    private ManualDeductRepository manualDeductRepository;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private CaseInfoRecordRepository caseInfoRecordRepository;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private PlcManualDeductMapper plcManualDeductMapper;
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Resource
    private Configs configs;

    /**
     * 全量扣款-前置数据查询
     *
     * @param req       req
     * @param userModel userModel
     * @return BatchManualDeductCheckResp
     */
    public DeductBatchManualFrontDataResp getDeductManualBatchFrontData(DeductBatchManualFrontDataReq req, UserModel userModel) {
        // 获取相关系统参数配置
        List<String> paramCodeList = Arrays.asList(Constants.PROCESSING_TIME_BATCH_DEDUCT, Constants.FULL_DEDUCTION_LIMITS,
                Constants.FULL_DEDUCTION_MIN_AMOUNT, Constants.FULL_DEDUCTION_MAX_AMOUNT);
        Map<String, String> codeAndValueMap = systemParamRepository.getCodeAndValueMap(paramCodeList);
        // 通用校验
        DeductBatchManualFrontDataResp resp = this.checkDeductBatchManualCommon(codeAndValueMap, userModel);

        // 校验全量扣款经办名下案件
        Long caseCount = this.checkDeductBatchManualCase(userModel);
        resp.setCaseCount(caseCount);

        // 全量扣款最小扣款金额
        BigDecimal fullDeductionMinAmount = this.checkDeductBatchManualMinAmount(codeAndValueMap);
        resp.setDeductionMinAmount(PriceFormatUtils.getStringFormatValue(fullDeductionMinAmount, false));

        // 全量扣款最大扣款金额
        BigDecimal fullDeductionMaxAmount = this.checkDeductBatchManualMaxAmount(codeAndValueMap);
        resp.setDeductionMaxAmount(PriceFormatUtils.getStringFormatValue(fullDeductionMaxAmount, false));
        return resp;
    }

    /**
     * 全量扣款提交
     *
     * @param req       req
     * @param userModel userModel
     */
    public void deductBatchManualCheckAndSubmit(DeductBatchManualReq req, UserModel userModel) {
        // 校验并获取到可发起的Uid
        List<String> uidList = this.checkDeductBatchManualSubmit(req, userModel);
        // 异步执行
        threadPoolTaskExecutor.execute(() -> this.deductBatchManual(req, uidList, userModel));
    }

    /**
     * 全量扣款发起校验
     *
     * @param userModel userModel
     * @return List<String>
     */
    private List<String> checkDeductBatchManualSubmit(DeductBatchManualReq req, UserModel userModel) {
        // 获取相关系统参数配置
        List<String> paramCodeList = Arrays.asList(Constants.PROCESSING_TIME_BATCH_DEDUCT, Constants.FULL_DEDUCTION_LIMITS,
                Constants.FULL_DEDUCTION_MIN_AMOUNT, Constants.FULL_DEDUCTION_MAX_AMOUNT);
        Map<String, String> codeAndValueMap = systemParamRepository.getCodeAndValueMap(paramCodeList);

        // 通用校验
        this.checkDeductBatchManualCommon(codeAndValueMap, userModel);

        // 校验全量扣款发起金额
        BigDecimal deductAmount = req.getDeductAmount();
        this.checkDeductBatchManualAmount(deductAmount, codeAndValueMap);

        // 校验是否存在案件可发起
        List<String> uidList = caseInfoRecordRepository.selectUidByUserId(userModel.getUserId(), userModel.getSelectTenantCode());
        if (CollectionUtils.isEmpty(uidList)) {
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_DEDUCT_CASE_EMPTY_ERROR_CODE, ErrorResponseConstant.MANUAL_BATCH_DEDUCT_CASE_EMPTY_ERROR_MSG);
        }
        return uidList;
    }

    /**
     * 全量扣款发起
     *
     * @param req       req
     * @param uidList   客户Uid
     * @param userModel userModel
     */
    private void deductBatchManual(DeductBatchManualReq req, List<String> uidList, UserModel userModel) {
        // 扣款金额
        Integer deductAmount = PriceFormatUtils.getIntegerFormatValue(req.getDeductAmount());
        // 当前用户名
        String userName = userModel.getUserName();
        // 获取O系统用户名
        String internalUserName = userRepository.getInternalUserName(userModel);
        log.info("invokeBatchDeduct start,username:{},internalUserName:{}", userName, internalUserName);
        // 小批量提交全量扣款
        ManualDeductConfigBo manualDeductConfigBo = configs.getManualDeductConfigBo();
        List<List<String>> uidPageList = Lists.partition(uidList, manualDeductConfigBo.getCustomerBatchSize());
        AtomicBoolean invokeBatchDeductSuccess = new AtomicBoolean(false);
        uidPageList.forEach(uidItemList -> {
            try {
                log.debug("invokeBatchDeduct continue，uid size:{}", uidItemList.size());
                // 组装全量扣款单项
                List<ManualDeductionBatchReqV2.ManualDeductionBatchItem> manualDeductionBatchItemList = this.assembleManualDeductBatchItem(uidItemList, deductAmount);
                // 组装全量扣款请求
                ManualDeductionBatchReqV2 manualDeductionBatchReqV2 = this.assembleManualDeductionBatchReqV2(manualDeductionBatchItemList, userName, internalUserName);
                // 组装全量扣款请求
                ManualDeductionBatchResp resp = manualDeductFeignClient.batchManualDeductV2(manualDeductionBatchReqV2);
                // 判断是否成功
                boolean isSuccess = resp != null && String.valueOf(HttpStatus.OK.value()).equals(resp.getCode());
                if (isSuccess) {
                    // 只要有部分成功,返回便成功
                    invokeBatchDeductSuccess.set(true);
                    return;
                }
                log.info("invokeBatchDeduct fail,username:{},internalUserName:{},resp:{}", userName, internalUserName, resp);
            } catch (Exception e) {
                // 异常处理
                ExceptionUtil.dealFeignClientException(e, "invokeBatchDeduct fail,username:{},internalUserName:{},", userName, internalUserName);
            }
        });
        // 保存数据
        this.saveManualDeductRecord(userModel, invokeBatchDeductSuccess.get());
        log.info("invokeBatchDeduct end,username:{},internalUserName:{}", userName, internalUserName);
    }

    /**
     * 保存划扣记录
     * 只要有部分成功，今日批量扣款次数+1
     * 失败的保存失败信息
     *
     * @param userModel                userModel
     * @param invokeBatchDeductSuccess invokeBatchDeductSuccess
     */
    private void saveManualDeductRecord(UserModel userModel, boolean invokeBatchDeductSuccess) {
        String handCode = userModel.getHandCode();
        // 获取当日经办全量扣款记录
        PlcManualDeduct manualDeduct = this.getTodayDeductBatchRecord(userModel);
        if (manualDeduct == null) {
            // 新增
            manualDeduct = new PlcManualDeduct();
            manualDeduct.setHandCode(handCode);
            manualDeduct.setManualDate(DateUtils.getNowDate());
            if (invokeBatchDeductSuccess) {
                manualDeduct.setManualCount(1);
            } else {
                manualDeduct.setManualCount(0);
                manualDeduct.setErrorMessage(DateUtils.format(new Date()) + ": 批扣异常");
            }
            plcManualDeductMapper.insertSelective(manualDeduct);
            return;
        }
        PlcManualDeduct updatePlcManualDeduct = new PlcManualDeduct();
        updatePlcManualDeduct.setId(manualDeduct.getId());
        // 更新
        if (invokeBatchDeductSuccess) {
            updatePlcManualDeduct.setManualCount(manualDeduct.getManualCount() + 1);
        } else {
            // 组装新的错误信息
            String newErrorMessage = DateUtils.format(new Date()) + ": 批扣异常";
            updatePlcManualDeduct.setErrorMessage(newErrorMessage);
        }
        plcManualDeductMapper.updateByPrimaryKeySelective(updatePlcManualDeduct);
    }

    /**
     * 通用全量扣款校验
     *
     * @param userModel userModel
     * @return DeductBatchManualFrontDataResp
     */
    private DeductBatchManualFrontDataResp checkDeductBatchManualCommon(Map<String, String> codeAndValueMap, UserModel userModel) {
        // 获取当日经办全量扣款记录
        PlcManualDeduct plcManualDeduct = this.getTodayDeductBatchRecord(userModel);

        // 校验全量扣款发起时间窗口
        this.checkDeductBatchManualTimeWindow(codeAndValueMap);
        // 校验全量扣款发起次数
        int deductLimitLeftCount = this.checkDeductBatchManualCountLimit(plcManualDeduct, codeAndValueMap);
        // 校验全量扣款发起间隔
        this.checkDeductBatchManualInterval(plcManualDeduct);

        // 返回扣款剩余次数
        DeductBatchManualFrontDataResp resp = new DeductBatchManualFrontDataResp();
        resp.setDeductLimitLeftCount(deductLimitLeftCount);
        return resp;
    }

    /**
     * 校验全量扣款发起时间窗口
     *
     * @param codeAndValueMap 系统参数配置
     */
    private void checkDeductBatchManualTimeWindow(Map<String, String> codeAndValueMap) {
        // 扣款起始时间格式校验: 08:00-21:00
        String processingTime = codeAndValueMap.get(Constants.PROCESSING_TIME_BATCH_DEDUCT);
        if (StringUtils.isBlank(processingTime)) {
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_DEDUCT_PROCESSING_TIME_MISS_ERROR_CODE,
                    ErrorResponseConstant.MANUAL_BATCH_DEDUCT_PROCESSING_TIME_MISS_ERROR_MSG);
        }
        // 解析扣款起始时间
        LocalTime startLocalTime, endLocalTime;
        try {
            String[] times = processingTime.split(Constants.CONNECT);
            // 08:00
            String[] startTime = times[0].split(Constants.COLON_EN);
            startLocalTime = LocalTime.of(Integer.parseInt(startTime[0]), Integer.parseInt(startTime[1]));
            // 21:00
            String[] endTime = times[1].split(Constants.COLON_EN);
            endLocalTime = LocalTime.of(Integer.parseInt(endTime[0]), Integer.parseInt(endTime[1]));
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_DEDUCT_PROCESSING_TIME_FORMAT_ERROR_CODE,
                    ErrorResponseConstant.MANUAL_BATCH_DEDUCT_PROCESSING_TIME_FORMAT_ERROR_MSG);
        }
        // 扣款起始时间范围校验
        LocalTime now = LocalTime.now();
        if (now.isBefore(startLocalTime) || now.isAfter(endLocalTime)) {
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_DEDUCT_EFFECTIVE_TIME_ERROR_CODE,
                    ErrorResponseConstant.MANUAL_BATCH_DEDUCT_EFFECTIVE_TIME_ERROR_MSG);
        }
    }

    /**
     * 校验全量扣款发起次数
     *
     * @param plcManualDeduct 经办当日扣款记录
     * @param codeAndValueMap 系统参数配置
     * @return int 全量扣款剩余次数
     */
    private int checkDeductBatchManualCountLimit(PlcManualDeduct plcManualDeduct, Map<String, String> codeAndValueMap) {
        // 经办当日全量扣款次数限制: 2
        String fullDeductionLimitsStr = codeAndValueMap.get(Constants.FULL_DEDUCTION_LIMITS);
        if (StringUtils.isBlank(fullDeductionLimitsStr)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【经办当日全量扣款次数限制】配置缺失，请联系管理员！");
        }
        int fullDeductionLimits;
        try {
            fullDeductionLimits = Integer.parseInt(fullDeductionLimitsStr);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【经办当日全量扣款次数限制】配置格式错误，请联系管理员！");
        }
        // 获取经办今天已扣款次数
        int manualCount = this.getTodayDeductBatchCount(plcManualDeduct);
        // 计算剩余扣款次数
        int deductLimitLeftCount = Math.max(fullDeductionLimits - manualCount, 0);
        if (deductLimitLeftCount == 0) {
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_DEDUCT_DEDUCT_NUMBER_LIMIT_ERROR_CODE,
                    ErrorResponseConstant.MANUAL_BATCH_DEDUCT_DEDUCT_NUMBER_LIMIT_ERROR_MSG);
        }
        return deductLimitLeftCount;
    }

    /**
     * 校验全量扣款发起金额
     *
     * @param deductAmount    全量扣款发起金额
     * @param codeAndValueMap 系统参数配置
     */
    private void checkDeductBatchManualAmount(BigDecimal deductAmount, Map<String, String> codeAndValueMap) {
        // 全量扣款最小扣款金额: 10
        BigDecimal fullDeductionMinAmount = this.checkDeductBatchManualMinAmount(codeAndValueMap);
        // 全量扣款最大扣款金额: 10000
        BigDecimal fullDeductionMaxAmount = this.checkDeductBatchManualMaxAmount(codeAndValueMap);
        // 全量扣款金额范围校验
        if (deductAmount.compareTo(fullDeductionMinAmount) < 0 || fullDeductionMaxAmount.compareTo(deductAmount) < 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "全量扣款扣款金额超限制，请修改后重试！");
        }
    }

    /**
     * 校验全量扣款发起金额最大值
     *
     * @param codeAndValueMap 系统参数配置
     * @return BigDecimal
     */
    private BigDecimal checkDeductBatchManualMaxAmount(Map<String, String> codeAndValueMap) {
        String fullDeductionMaxAmountStr = codeAndValueMap.get(Constants.FULL_DEDUCTION_MAX_AMOUNT);
        if (StringUtils.isBlank(fullDeductionMaxAmountStr)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【全量扣款最大扣款金额】配置缺失，请联系管理员！");
        }
        BigDecimal fullDeductionMaxAmount;
        try {
            fullDeductionMaxAmount = new BigDecimal(fullDeductionMaxAmountStr);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【全量扣款最大扣款金额】配置格式错误，请联系管理员！");
        }
        return fullDeductionMaxAmount;
    }

    /**
     * 校验全量扣款发起金额最小值
     *
     * @param codeAndValueMap 系统参数配置
     * @return BigDecimal
     */
    private BigDecimal checkDeductBatchManualMinAmount(Map<String, String> codeAndValueMap) {
        String fullDeductionMinAmountStr = codeAndValueMap.get(Constants.FULL_DEDUCTION_MIN_AMOUNT);
        if (StringUtils.isBlank(fullDeductionMinAmountStr)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【全量扣款最小扣款金额】配置缺失，请联系管理员！");
        }
        BigDecimal fullDeductionMinAmount;
        try {
            fullDeductionMinAmount = new BigDecimal(fullDeductionMinAmountStr);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【全量扣款最小扣款金额】配置格式错误，请联系管理员！");
        }
        return fullDeductionMinAmount;
    }

    /**
     * 校验全量扣款发起间隔
     *
     * @param plcManualDeduct 经办当日扣款记录
     */
    private void checkDeductBatchManualInterval(PlcManualDeduct plcManualDeduct) {
        if (Objects.isNull(plcManualDeduct)) {
            log.info("不存在扣款记录，校验结束");
            return;
        }
        // 扣款操作间隔校验: 1
        String intervalMinutesStr = constantConfigRepository.queryParamValueByCode("intervalMinutes");
        if (StringUtils.isBlank(intervalMinutesStr)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【扣款操作间隔分钟】配置缺失，请联系管理员！");
        }
        long intervalMinutes;
        try {
            intervalMinutes = Long.parseLong(intervalMinutesStr);
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_DEDUCT_INTERVAL_MINUTES_FORMAT_ERROR_CODE,
                    ErrorResponseConstant.MANUAL_BATCH_DEDUCT_INTERVAL_MINUTES_FORMAT_ERROR_MSG);
        }
        Date updateTime = plcManualDeduct.getUpdatedAt();
        long time = DateUtil.between(updateTime, new Date(), DateUnit.MINUTE);
        if (time < intervalMinutes) {
            String intervalMinutesLimitErrorMsg = "距离上一次操作时间不足" + intervalMinutes + "分钟，请稍后再试！";
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_DEDUCT_INTERVAL_MINUTES_LIMIT_ERROR_CODE, intervalMinutesLimitErrorMsg);
        }
    }

    /**
     * 校验全量扣款经办名下案件
     *
     * @param userModel 经办
     * @return Long
     */
    private Long checkDeductBatchManualCase(UserModel userModel) {
        // 获取并校验可扣款的案件数量
        Long caseCount = caseInfoRecordRepository.countCaseNumberByUserId(userModel.getUserId(), userModel.getSelectTenantCode());
        if (null == caseCount || caseCount == 0) {
            throw new CjjClientException(ErrorResponseConstant.MANUAL_BATCH_DEDUCT_CASE_EMPTY_ERROR_CODE, ErrorResponseConstant.MANUAL_BATCH_DEDUCT_CASE_EMPTY_ERROR_MSG);
        }
        return caseCount;
    }

    /**
     * 获取当日经办全量扣款次数
     *
     * @return int
     */
    private int getTodayDeductBatchCount(PlcManualDeduct plcManualDeduct) {
        if (plcManualDeduct == null) {
            return 0;
        }
        Integer manualCount = plcManualDeduct.getManualCount();
        if (manualCount == null) {
            return 0;
        }
        return manualCount;
    }

    /**
     * 获取当日经办全量扣款记录
     *
     * @param userModel userModel
     * @return PlcManualDeduct
     */
    private PlcManualDeduct getTodayDeductBatchRecord(UserModel userModel) {
        // 每日扣款次数
        Date nowDate = DateUtils.getNowDate();
        String handCode = userModel.getHandCode();
        return manualDeductRepository.findByHandCodeAndManualDate(handCode, nowDate);
    }

    /**
     * 组装全量扣款请求
     *
     * @param manualDeductionBatchItemList 全量扣款单项
     * @param userName                     用户名
     * @param internalUserName             内部用户名
     * @return ManualDeductionBatchReqV2
     */
    private ManualDeductionBatchReqV2 assembleManualDeductionBatchReqV2(List<ManualDeductionBatchReqV2.ManualDeductionBatchItem> manualDeductionBatchItemList, String userName, String internalUserName) {
        ManualDeductionBatchReqV2 manualDeductionBatchReqV2 = new ManualDeductionBatchReqV2();
        manualDeductionBatchReqV2.setBizSerial(IdGenerator.randomUUID());
        manualDeductionBatchReqV2.setDeductItems(manualDeductionBatchItemList);
        manualDeductionBatchReqV2.setOperatorId(internalUserName);
        manualDeductionBatchReqV2.setExtraOperator(userName);
        return manualDeductionBatchReqV2;
    }

    /**
     * 组装全量扣款单项
     *
     * @param uidList      客户uid
     * @param deductAmount 扣款金额
     * @return List<ManualDeductionBatchReqV2.ManualDeductionBatchItem>
     */
    private List<ManualDeductionBatchReqV2.ManualDeductionBatchItem> assembleManualDeductBatchItem(List<String> uidList, Integer deductAmount) {
        return uidList.stream().map(uid -> {
            ManualDeductionBatchReqV2.ManualDeductionBatchItem item = new ManualDeductionBatchReqV2.ManualDeductionBatchItem();
            item.setUid(uid);
            item.setDeductAmount(deductAmount);
            return item;
        }).collect(Collectors.toList());
    }

}