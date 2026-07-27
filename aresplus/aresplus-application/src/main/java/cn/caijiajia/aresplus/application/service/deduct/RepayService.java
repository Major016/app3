package cn.caijiajia.aresplus.application.service.deduct;

import cn.caijiajia.accountingoperation.common.constants.AresErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.dto.AresQueryChargeDetailDto;
import cn.caijiajia.accountingoperation.common.dto.OfflineRepayPlanInfoDto;
import cn.caijiajia.accountingoperation.common.dto.OfflineReserveInfoDto;
import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.ares.*;
import cn.caijiajia.accountingoperation.common.req.offlinerepay.enjoy.EnjoyOfflineRepayTrialReq;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.ares.*;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayTrialResp;
import cn.caijiajia.accountingoperation.feignclient.OfflineRepayReserveAresFeignClient;
import cn.caijiajia.aresplus.application.converter.repay.RepayConverter;
import cn.caijiajia.aresplus.application.repository.system.SystemParamRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.application.service.aop.HttpClientApiConfig;
import cn.caijiajia.aresplus.application.service.aop.HttpClientApiKey;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.ExceptionUtil;
import cn.caijiajia.aresplus.application.utils.PriceFormatUtils;
import cn.caijiajia.aresplus.application.utils.PrivacyUtil;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.RedisCacheKey;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.req.repay.*;
import cn.caijiajia.aresplus.dto.resp.repay.*;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonalContactMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.sunline.cls.param.enums.TradeType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.stream.Collectors;

/**
 * 案件还款相关
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class RepayService {
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PersonalContactMapper personalContactMapper;
    @Resource
    private UserRepository userRepository;
    @Resource
    private SystemParamRepository systemParamRepository;
    @Resource
    private OfflineRepayReserveAresFeignClient offlineRepayReserveAresFeignClient;
    @Resource
    private RepayConverter repayConverter;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private RedisTemplate<String, Object> jacksonObjectRedisTemplate;

    /**
     * 线下还款预约-银行卡流水查询
     *
     * @param req req
     * @return PageResponse<OfflineRepayChargeListResp>
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public PageResponse<OfflineRepayChargeListResp> listOfflineRepayCharge(OfflineRepayChargeListReq req) {
        // 校验
        this.checkListOfflineRepayCharge(req);
        // 组装
        AresQueryChargeDetailsReq aresQueryChargeDetailsReq = repayConverter.toAresQueryChargeDetailsReq(req);
        // 分页参数
        aresQueryChargeDetailsReq.setPageNum(req.getPage());
        aresQueryChargeDetailsReq.setPageSize(req.getSize());
        // 调用挂销账明细查询
        Callable<AresQueryChargeDetailsResp> callable = () -> offlineRepayReserveAresFeignClient.queryChargeDetails(aresQueryChargeDetailsReq);
        AresQueryChargeDetailsResp aresQueryChargeDetailsResp = this.callAndCheckSuc(callable);
        // 明细为空
        List<AresQueryChargeDetailDto> chargeDetails = aresQueryChargeDetailsResp.getChargeDetails();
        if (CollectionUtils.isEmpty(chargeDetails)) {
            return PageResponse.empty();
        }
        // 返回
        PageResponse<OfflineRepayChargeListResp> resp = new PageResponse<>();
        resp.setTotalElements(aresQueryChargeDetailsResp.getRecordCount());
        resp.setTotalPages(aresQueryChargeDetailsResp.getPageCount());
        resp.setContent(repayConverter.toOfflineRepayChargeListResp(chargeDetails));
        return resp;
    }

    /**
     * 线下还款预约-预约列表
     *
     * @param req req
     * @return PageResponse<OfflineRepayListResp>
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public PageResponse<OfflineRepayListResp> listOfflineRepay(OfflineRepayListReq req) {
        // 校验
        this.checkListOfflineRepay(req);
        // 组装
        QueryAresReserveInfoReq queryAresReserveInfoReq = repayConverter.toQueryAresReserveInfoReq(req);
        // 分页参数
        queryAresReserveInfoReq.setPageNum(req.getPage());
        queryAresReserveInfoReq.setPageSize(req.getSize());
        // 当前登录用户信息
        BaseUserModel baseUserModel = req.getBaseUserModel();
        // 当前用户名
        String userName = baseUserModel.getUserName();
        // 外部操作员
        queryAresReserveInfoReq.setExtraOperator(userName);
        // 调用预约信息查询
        Callable<QueryAresReserveInfoResp> callable = () -> offlineRepayReserveAresFeignClient.queryReserveInfo(queryAresReserveInfoReq);
        QueryAresReserveInfoResp queryAresReserveInfoResp = this.callAndCheckSuc(callable);
        // 明细为空
        List<OfflineReserveInfoDto> reserveInfoDtoList = queryAresReserveInfoResp.getReserveInfoDtoList();
        if (CollectionUtils.isEmpty(reserveInfoDtoList)) {
            return PageResponse.empty();
        }
        // 获取用户名、姓名Map
        List<String> userNameList = reserveInfoDtoList.stream().map(OfflineReserveInfoDto::getExtraOperator).distinct().collect(Collectors.toList());
        Map<String, String> userNameAndRealNameMap = userRepository.getRealNameMapByUserName(userNameList);
        // 返回
        PageResponse<OfflineRepayListResp> resp = new PageResponse<>();
        resp.setTotalElements(queryAresReserveInfoResp.getRecordCount());
        resp.setTotalPages(queryAresReserveInfoResp.getPageCount());
        resp.setContent(reserveInfoDtoList.stream().map(item -> {
            OfflineRepayListResp offlineRepayListResp = repayConverter.toOfflineRepayResp(item);
            // 翻译用户名
            String extraOperator = item.getExtraOperator();
            if (StringUtils.isNotBlank(extraOperator)) {
                offlineRepayListResp.setExtraOperator(userNameAndRealNameMap.getOrDefault(extraOperator, extraOperator));
            }
            return offlineRepayListResp;
        }).collect(Collectors.toList()));
        return resp;
    }

    /**
     * 线下还款预约-明细
     *
     * @param req req
     * @return OfflineRepayGetResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public OfflineRepayGetResp getOfflineRepay(OfflineRepayGetReq req) {
        // 组装
        QueryReserveDetailReq queryReserveDetailReq = repayConverter.toQueryReserveDetailReq(req);
        // 调用预约分期信息查询
        Callable<QueryReserveDetailQueryResp> callable = () -> offlineRepayReserveAresFeignClient.queryReserveDetail(queryReserveDetailReq);
        QueryReserveDetailQueryResp queryReserveDetailQueryResp = this.callAndCheckSuc(callable);
        // 预约的分期信息
        List<ReservePlanInfoDto> reservePlanInfoList = queryReserveDetailQueryResp.getReservePlanInfoList();
        // 返回
        OfflineRepayGetResp resp = new OfflineRepayGetResp();
        resp.setReservePlanInfos(repayConverter.toOfflineRepayGetReservePlanInfo(reservePlanInfoList));
        return resp;
    }

    /**
     * 线下还款预约-客户信息
     *
     * @param req req
     * @return OfflineRepayCaseGetResp
     */
    public OfflineRepayCaseGetResp getOfflineRepayCaseInfo(OfflineRepayCaseGetReq req) {
        // 校验-每日提交次数限制
        BaseUserModel baseUserModel = req.getBaseUserModel();
        Long userId = baseUserModel.getUserId();
        this.checkOfflineRepayApplyLimit(userId);
        // 查询客户
        String caseNumber = req.getCaseNumber();
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // 查询最新的本人(注册号码)
        String selfMobile = personalContactMapper.selectSelfMobile(caseInfo.getCaseNumber());
        // 组装返回
        OfflineRepayCaseGetResp offlineRepayCaseGetResp = new OfflineRepayCaseGetResp();
        offlineRepayCaseGetResp.setCustomerName(caseInfo.getCustomerName());
        // 脱敏
        offlineRepayCaseGetResp.setPhoneNum(PrivacyUtil.encryptMobile(selfMobile));
        offlineRepayCaseGetResp.setUid(caseInfo.getUid());
        offlineRepayCaseGetResp.setCaseNumber(caseNumber);
        return offlineRepayCaseGetResp;
    }

    /**
     * 线下还款预约-全部待还计划查询接口-订单类
     *
     * @param req req
     * @return OfflineRepayOrderGetResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public OfflineRepayOrderGetResp getOfflineRepayOrder(OfflineRepayOrderGetReq req) {
        // 组装
        QueryOrderInfoReq queryOrderInfoReq = repayConverter.toQueryOrderInfoReq(req);
        // 调用订单信息查询
        Callable<QueryOrderInfoResp> callable = () -> offlineRepayReserveAresFeignClient.queryOrderInfoByUser(queryOrderInfoReq);
        QueryOrderInfoResp queryOrderInfoResp = this.callAndCheckSuc(callable);
        // 分期信息
        List<OfflineRepayPlanInfoDto> planInfoDtoList = queryOrderInfoResp.getPlanInfoDtos();
        if (CollectionUtils.isEmpty(planInfoDtoList)) {
            return null;
        }
        // 转换
        List<OfflineRepayOrderGetResp.PlanInfo> planInfoDtos = repayConverter.toOfflineRepayOrderGetPlanInfo(planInfoDtoList);
        // 按照【还款日期】+【订单号】升序排序。
        planInfoDtos.sort(Comparator.comparing(OfflineRepayOrderGetResp.PlanInfo::getRepayDate, Comparator.nullsLast(Date::compareTo))
                .thenComparing(OfflineRepayOrderGetResp.PlanInfo::getOrderNo, Comparator.nullsLast(String::compareTo)));
        // 组转返回
        OfflineRepayOrderGetResp resp = new OfflineRepayOrderGetResp();
        resp.setPlanInfos(planInfoDtos);
        return resp;
    }

    /**
     * 线下还款预约-全部待还计划查询接口-账单类
     *
     * @param req req
     * @return OfflineRepayEnjoyGetResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public OfflineRepayEnjoyGetResp getOfflineRepayEnjoy(OfflineRepayEnjoyGetReq req) {
        // 组装
        QueryEnjoyOrderReq queryEnjoyOrderReq = repayConverter.toQueryEnjoyOrderReq(req);
        queryEnjoyOrderReq.setTradeType(TradeType.STMT.name());
        // 调用还享花-账单查询
        Callable<QueryEnjoyOrderResp> callable = () -> offlineRepayReserveAresFeignClient.queryEnjoyOrderByUser(queryEnjoyOrderReq);
        QueryEnjoyOrderResp queryEnjoyOrderResp = this.callAndCheckSuc(callable);
        // 分期信息
        List<QueryEnjoyOrderResp.EnjoyInfo> enjoyInfoList = queryEnjoyOrderResp.getEnjoyInfoList();
        if (CollectionUtils.isEmpty(enjoyInfoList)) {
            return null;
        }
        // 转换
        List<OfflineRepayEnjoyGetResp.EnjoyInfo> enjoyInfos = repayConverter.toOfflineRepayEnjoyGetEnjoyInfo(enjoyInfoList);
        // 待还账单需要按照【账单号】升序排序。
        enjoyInfos.sort(Comparator.comparing(OfflineRepayEnjoyGetResp.EnjoyInfo::getStmtNo, Comparator.nullsLast(String::compareTo)));
        // 组转返回
        OfflineRepayEnjoyGetResp resp = new OfflineRepayEnjoyGetResp();
        resp.setEnjoyInfos(enjoyInfos);
        return resp;
    }

    /**
     * 线下还款预约-全部待还计划查询接口-订单类-试算
     *
     * @param req req
     * @return OfflineRepayOrderTrialResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public OfflineRepayOrderTrialResp trialOfflineRepayOrder(OfflineRepayOrderTrialReq req) {
        String caseNumber = req.getCaseNumber();
        // 查询客户
        String uid = plcCaseInfoMapper.selectUidByCaseNumber(caseNumber);
        if (uid == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // 组装
        AresOfflineRepayTrialReq aresOfflineRepayTrialReq = repayConverter.toAresOfflineRepayTrialReq(req);
        aresOfflineRepayTrialReq.setUid(uid);
        // 调用订单还款试算
        Callable<AresOfflineRepayTrialResp> callable = () -> offlineRepayReserveAresFeignClient.repayTrial(aresOfflineRepayTrialReq);
        AresOfflineRepayTrialResp aresOfflineRepayTrialResp = this.callAndCheckSuc(callable);
        // 试算结果
        List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> resultPlanInfoList = aresOfflineRepayTrialResp.getResultPlanInfoList();
        // 按照【还款日期】+【订单号】升序排序。
        resultPlanInfoList.sort(Comparator.comparing(OfflineRepayReserveTrialResp.TrialResultPlanInfo::getRepayDate, Comparator.nullsLast(Date::compareTo))
                .thenComparing(OfflineRepayReserveTrialResp.TrialResultPlanInfo::getOrderNo, Comparator.nullsLast(String::compareTo)));
        // 转换
        OfflineRepayOrderTrialResp resp = new OfflineRepayOrderTrialResp();
        resp.setPlanInfos(repayConverter.toOfflineRepayOrderTrialPlanInfo(resultPlanInfoList));
        return resp;
    }

    /**
     * 线下还款预约-全部待还计划查询接口-账单类-试算
     *
     * @param req req
     * @return OfflineRepayEnjoyTrialResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public OfflineRepayEnjoyTrialResp trialOfflineRepayEnjoy(OfflineRepayEnjoyTrialReq req) {
        String caseNumber = req.getCaseNumber();
        // 查询客户
        String uid = plcCaseInfoMapper.selectUidByCaseNumber(caseNumber);
        if (uid == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // 账单
        List<OfflineRepayEnjoyTrialReq.EnjoyInfo> enjoyInfos = req.getEnjoyInfos();
        // 账单号
        List<String> stmtNoList = enjoyInfos.stream()
                .map(OfflineRepayEnjoyTrialReq.EnjoyInfo::getStmtNo)
                .collect(Collectors.toList());
        // 组装
        EnjoyOfflineRepayTrialReq enjoyOfflineRepayTrialReq = new EnjoyOfflineRepayTrialReq();
        enjoyOfflineRepayTrialReq.setUid(uid);
        enjoyOfflineRepayTrialReq.setStmtNo(stmtNoList);
        // 调用还享花-账单查询
        Callable<AresEnjoyOfflineTrialResp> callable = () -> offlineRepayReserveAresFeignClient.enjoyRepayTrial(enjoyOfflineRepayTrialReq);
        AresEnjoyOfflineTrialResp aresEnjoyOfflineTrialResp = this.callAndCheckSuc(callable);
        // 试算结果
        List<EnjoyOfflineRepayTrialResp> enjoyOfflineRepayTrialRespList = aresEnjoyOfflineTrialResp.getEnjoyOfflineRepayTrialRespList();
        // 待还账单需要按照【账单号】升序排序。
        enjoyOfflineRepayTrialRespList.sort(Comparator.comparing(EnjoyOfflineRepayTrialResp::getStmtNo, Comparator.nullsLast(String::compareTo)));
        // 转换
        OfflineRepayEnjoyTrialResp resp = new OfflineRepayEnjoyTrialResp();
        resp.setEnjoyInfos(repayConverter.toOfflineRepayEnjoyTrialEnjoyInfo(enjoyOfflineRepayTrialRespList));
        return resp;
    }

    /**
     * 线下还款预约-订单类-提交
     *
     * @param req req
     * @return OfflineRepayApplyResultResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public OfflineRepayApplyResultResp applyOfflineRepayOrder(OfflineRepayApplyOrderReq req) {
        String caseNumber = req.getCaseNumber();
        // 查询客户
        String uid = plcCaseInfoMapper.selectUidByCaseNumber(caseNumber);
        if (uid == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // 当前登录用户信息
        BaseUserModel baseUserModel = req.getBaseUserModel();
        // 当前用户id
        Long userId = baseUserModel.getUserId();
        // 当前用户名
        String userName = baseUserModel.getUserName();
        // 获取O系统用户名
        String internalUserName = userRepository.getInternalUserName(baseUserModel);
        // 加锁：by 用户限制发起并发
        String key = RedisLockKey.OFFLINE_REPAY_ORDER_APPLY.getCode() + userId;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 校验每日提交次数限制
            this.checkOfflineRepayApplyLimit(userId);
            // 组装
            SaveReserveInfoReq saveReserveInfoReq = repayConverter.toSaveReserveInfoReq(req);
            saveReserveInfoReq.setUid(uid);
            saveReserveInfoReq.setPlanInfos(repayConverter.toSaveReserveInfoPlanInfo(req.getPlanInfos()));
            // 内部操作员
            saveReserveInfoReq.setOperator(internalUserName);
            // 外部操作员
            saveReserveInfoReq.setExtraOperator(userName);
            // 调用订单保存预约信息
            Callable<SaveReserveInfoResp> callable = () -> offlineRepayReserveAresFeignClient.saveReserveInfo(saveReserveInfoReq);
            SaveReserveInfoResp saveReserveInfo = this.callAndCheckSuc(callable);
            // 记录当前用户提交次数
            this.addOfflineRepayApplyCount(userId);
            // 组转返回
            return repayConverter.toOfflineRepayApplyResultResp(saveReserveInfo);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 线下还款预约-账单类-提交
     *
     * @param req req
     * @return OfflineRepayApplyResultResp
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public OfflineRepayApplyResultResp applyOfflineRepayEnjoy(OfflineRepayApplyEnjoyReq req) {
        String caseNumber = req.getCaseNumber();
        // 查询客户
        String uid = plcCaseInfoMapper.selectUidByCaseNumber(caseNumber);
        if (uid == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在！");
        }
        // 当前登录用户信息
        BaseUserModel baseUserModel = req.getBaseUserModel();
        // 当前用户id
        Long userId = baseUserModel.getUserId();
        // 当前用户名
        String userName = baseUserModel.getUserName();
        // 获取O系统用户名
        String internalUserName = userRepository.getInternalUserName(baseUserModel);
        // 加锁：by 用户限制发起并发
        String key = RedisLockKey.OFFLINE_REPAY_ORDER_APPLY.getCode() + userId;
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 校验每日提交次数限制
            this.checkOfflineRepayApplyLimit(userId);
            // 账单
            List<OfflineRepayApplyEnjoyReq.EnjoyInfo> enjoyInfos = req.getEnjoyInfos();
            // 账单号
            List<String> stmtNoList = enjoyInfos.stream()
                    .map(OfflineRepayApplyEnjoyReq.EnjoyInfo::getStmtNo)
                    .collect(Collectors.toList());
            // 组装
            SaveEnjoyReserveInfoReq saveEnjoyReserveInfoReq = new SaveEnjoyReserveInfoReq();
            saveEnjoyReserveInfoReq.setUid(uid);
            saveEnjoyReserveInfoReq.setLeftAmount(PriceFormatUtils.getIntegerFormatValue(req.getLeftAmount()));
            saveEnjoyReserveInfoReq.setRepayAmount(PriceFormatUtils.getIntegerFormatValue(req.getRepayAmount()));
            // 账单号
            saveEnjoyReserveInfoReq.setStmtNoList(stmtNoList);
            // 账单制的入参里【是否部分还款】默认传“否”
            saveEnjoyReserveInfoReq.setParRepaymentFlag(CommonFlag.NO.getCodeStringValue());
            saveEnjoyReserveInfoReq.setTradeType(TradeType.STMT.name());
            // 内部操作员
            saveEnjoyReserveInfoReq.setOperator(internalUserName);
            // 外部操作员
            saveEnjoyReserveInfoReq.setExtraOperator(userName);
            // 调用还享花-预约信息保存
            Callable<SaveReserveInfoResp> callable = () -> offlineRepayReserveAresFeignClient.enjoySaveReserveInfo(saveEnjoyReserveInfoReq);
            SaveReserveInfoResp saveReserveInfo = this.callAndCheckSuc(callable);
            // 记录当前用户提交次数
            this.addOfflineRepayApplyCount(userId);
            // 组转返回
            return repayConverter.toOfflineRepayApplyResultResp(saveReserveInfo);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 线下还款预约-置为失效
     *
     * @param req req
     */
    @HttpClientApiConfig(key = HttpClientApiKey.OFFLINE_REPAY)
    public void cancelOfflineRepay(OfflineRepayCancelReq req) {
        // 当前登录用户信息
        BaseUserModel baseUserModel = req.getBaseUserModel();
        // 当前用户名
        String userName = baseUserModel.getUserName();
        // 获取O系统用户名
        String internalUserName = userRepository.getInternalUserName(baseUserModel);
        // 调用更新预约信息
        AresUpdateReserveInfoReq aresUpdateReserveInfoReq = repayConverter.toAresUpdateReserveInfoReq(req);
        aresUpdateReserveInfoReq.setReserveNo(req.getReserveNo());
        aresUpdateReserveInfoReq.setSetAsInvalid(true);
        aresUpdateReserveInfoReq.setOperator(internalUserName);
        aresUpdateReserveInfoReq.setExtraOperator(userName);
        // 调用更新预约信息
        this.callAndCheckSuc(() -> offlineRepayReserveAresFeignClient.updateReserveInfo(aresUpdateReserveInfoReq));
    }

    /**
     * 线下还款预约-银行卡流水查询-校验
     *
     * @param req req
     */
    private void checkListOfflineRepayCharge(OfflineRepayChargeListReq req) {
        // 转账开始日期
        Date transDateStart = req.getTransDateStart();
        // 转账结束日期
        Date transDateEnd = req.getTransDateEnd();
        // 挂账开始日期
        Date chargeUpDateStart = req.getChargeUpDateStart();
        // 挂账结束日期
        Date chargeUpDateEnd = req.getChargeUpDateEnd();
        // 销账开始日期
        Date chargeOffDateStart = req.getChargeOffDateStart();
        // 销账结束日期
        Date chargeOffDateEnd = req.getChargeOffDateEnd();
        //【转账日期】、【挂账日期】或【销账日期】至少需填其中一个
        boolean isDateValid = (transDateStart != null && transDateEnd != null)
                || (chargeUpDateStart != null && chargeUpDateEnd != null)
                || (chargeOffDateStart != null && chargeOffDateEnd != null);
        if (!isDateValid) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【转账日期】、【挂账日期】或【销账日期】至少需填其中一个!");
        }
        // 流水号
        String bankSerial = req.getBankSerial();
        // 付方姓名
        String paymentName = req.getPaymentName();
        // 付方账号
        String paymentAccount = req.getPaymentAccount();
        // 摘要
        String abstr = req.getAbstr();
        // 客户UID
        String uid = req.getUid();
        boolean isParamValid = StringUtils.isNotBlank(bankSerial)
                || StringUtils.isNotBlank(paymentName)
                || StringUtils.isNotBlank(paymentAccount)
                || StringUtils.isNotBlank(abstr)
                || StringUtils.isNotBlank(uid);
        if (!isParamValid) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【流水号】、【付方姓名】、【付方账号】、【摘要】、【客户UID】 至少需填其中一个");
        }
    }

    /**
     * 线下还款预约-预约列表-校验
     *
     * @param req req
     */
    private void checkListOfflineRepay(OfflineRepayListReq req) {
        // 日期控件，默认当天。不可选择未来日期，且历史日期只允许选择近3个月
        Date startTime = req.getStartTime();
        Date endTime = req.getEndTime();
    }

    /**
     * 线下还款预约-记录当前用户提交次数
     *
     * @param userId 用户id
     */
    private void addOfflineRepayApplyCount(Long userId) {
        // 当前用户发起次数缓存key
        String applyCountByUserKey = this.getOfflineRepayApplyCountCacheKey(userId);
        // 记录发起次数
        Long count = jacksonObjectRedisTemplate.opsForValue().increment(applyCountByUserKey);
        // 设置过期时间至当天24点
        jacksonObjectRedisTemplate.expireAt(applyCountByUserKey, DateUtils.getTimeAtEndOfDay(new Date()));
        log.debug("apply offline repay,key:{},userId:{},count:{}", applyCountByUserKey, userId, count);
    }

    /**
     * 线下还款预约-每日提交次数限制
     *
     * @param userId 用户id
     */
    private void checkOfflineRepayApplyLimit(Long userId) {
        // 获取用户当日发起线下还款预约次数限制
        int userOfflineRepaySubmitLimit = systemParamRepository.getUserOfflineRepaySubmitLimit();
        // 获取当前用户发起次数缓存key
        String applyCountByUserKey = this.getOfflineRepayApplyCountCacheKey(userId);
        // 获取当前用户发起次数
        Object obj = jacksonObjectRedisTemplate.opsForValue().get(applyCountByUserKey);
        if (obj == null) {
            return;
        }
        long count = Long.parseLong(obj.toString());
        // 是否已达上限
        if (count >= userOfflineRepaySubmitLimit) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "预约次数超过每日限制，请明日再试！");
        }
    }

    /**
     * 获取线下还款预约-当前用户发起次数缓存key
     *
     * @param userId 用户id
     * @return String
     */
    private String getOfflineRepayApplyCountCacheKey(Long userId) {
        // 当前用户发起次数缓存key
        return RedisCacheKey.OFFLINE_REPAY_APPLY_COUNT.getCode() + userId;
    }

    /**
     * 调用并且检查结果
     *
     * @param callable callable
     * @param <V>      V
     * @return V
     */
    private <V extends BaseResp> V callAndCheckSuc(Callable<V> callable) {
        // 调用接口
        V v;
        try {
            v = callable.call();
        } catch (Exception e) {
            log.warn("call error", e);
            // 获取错误信息
            String message = ExceptionUtil.getMessageFromException((Exception) e.getCause());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, message);
        }
        // 判断接口是否调用成功
        this.isCallSuc(v);
        // 返回结果
        return v;
    }

    /**
     * 接口调用是否成功
     *
     * @param baseResp baseResp
     */
    private void isCallSuc(BaseResp baseResp) {
        // 响应结果为空
        if (baseResp == null || baseResp.getCode() == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "查询失败！");
        }
        // 是否成功
        Integer code = baseResp.getCode();
        if (AresErrorCodeEnum.SUCCESS.getCode() == code) {
            return;
        }
        // 响应结果失败
        String message = baseResp.getMessage();
        message = StringUtils.isBlank(message) ? "查询失败！" : message;
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, message);
    }

}