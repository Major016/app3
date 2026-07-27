package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionchannel.dto.req.deduct.*;
import cn.caijiajia.collectionchannel.dto.resp.BaseResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.DeductRecordListResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.DeductSingleManualFrontDataResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.DeductSingleManualResp;
import cn.caijiajia.collectionchannel.dto.resp.deduct.DeductSingleManualTrialResp;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductCardVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductLoanVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordDetailVO;
import cn.caijiajia.collectionchannel.dto.vo.deduct.DeductRecordListVO;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.bo.DeductStrategyMsg;
import cn.fintecher.fplms.common.constant.AresContstant;
import cn.fintecher.fplms.common.constant.DistributedLockConstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.SystemParamKey;
import cn.fintecher.fplms.common.utils.UuidUtil;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.DeductStrategyRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.constant.ConstantParamCode;
import cn.fintecher.fplms.service.model.DeductCardModel;
import cn.fintecher.fplms.service.model.DeductLoanModel;
import cn.fintecher.fplms.service.model.DeductRecordDetailModel;
import cn.fintecher.fplms.service.model.DeductRecordListModel;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.*;
import cn.fintecher.fplms.service.producer.DeductStrategyProducer;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.aresplus.dto.common.ErrorResponseConstant.*;

/**
 * 扣款
 *
 * @author shijianpeng
 */
@Service
public class DeductService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private DeductStrategyProducer deductStrategyProducer;
    @Resource
    private DeductStrategyRecordRepository deductStrategyRecordRepository;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private CaseInfoRepository caseInfoRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private DepartmentRepository departmentRepository;
    @Resource
    private LoanInfoRepository loanInfoRepository;
    @Resource
    private SystemParamService systemParamService;
    @Resource
    private CollectionChannelFeignClient collectionChannelFeignClient;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private ModelMapper modelMapper;
    @Resource
    private Configs configs;

    /**
     * 获取策略扣款剩余次数
     *
     * @param caseNumber 客户号
     * @return DeductLeftCountResponse
     */
    public DeductLeftCountResponse getDeductStrategyLeftCount(String caseNumber) {
        // 获取剩余次数
        Integer leftCount = this.getDeductLeftCount(caseNumber);
        // 返回
        return DeductLeftCountResponse.builder()
                .leftCount(leftCount)
                .build();
    }

    /**
     * 发起策略扣款
     *
     * @param request   request
     * @param userModel userModel
     * @return DeductStrategyResponse response
     */
    public DeductStrategyResponse tryDeductByStrategy(DeductStrategyRequest request, UserModel userModel) {
        String caseNumber = request.getCaseNumber();
        DeductStrategyResponse response = null;
        // 获取锁
        String lockKey = DistributedLockConstant.DEDUCT_STRATEGY_LOCK + caseNumber;
        boolean isLock = distributedLock.tryLock(lockKey);
        if (isLock) {
            try {
                // 发起策略扣款
                response = this.deductByStrategy(request, userModel);
            } catch (CjjException e) {
                logger.warn("CjjException,caseNumber:{}", caseNumber, e);
                throw e;
            } catch (Exception e) {
                logger.error("error,caseNumber:{}", caseNumber, e);
            } finally {
                distributedLock.unlock(lockKey);
            }
        }
        return response;
    }

    /**
     * 发起策略扣款
     *
     * @param request   request
     * @param userModel userModel
     * @return DeductStrategyResponse response
     */
    public DeductStrategyResponse deductByStrategy(DeductStrategyRequest request, UserModel userModel) {
        // 校验
        DeductStrategyResponse response = this.checkBeforeDeductByStrategy(request);
        if (response != null) {
            return response;
        }
        String caseNumber = request.getCaseNumber();
        CaseInfo caseInfo = caseInfoRepository.findByCaseNumber(caseNumber);
        if (caseInfo == null) {
            return DeductStrategyResponse.builder()
                    .errorMsg("客户号不存在")
                    .build();
        }
        // 保存
        DeductStrategyRecord deductStrategyRecord = this.saveDeductStrategyRecord(caseNumber, request, userModel);
        DeductStrategyMsg strategyDeductMsg = DeductStrategyMsg.builder()
                .deductNo(deductStrategyRecord.getDeductNo())
                .operatorUserName(userModel.getUserName())
                .operatorTime(DateUtils.convert2Str(deductStrategyRecord.getCreatedAt(), DateUtils.YMDHMS2))
                .uid(caseInfo.getUid())
                .deductType(deductStrategyRecord.getDeductType())
                .build();
        // 发送消息
        deductStrategyProducer.sendMsg(strategyDeductMsg);
        return DeductStrategyResponse.builder().build();
    }

    /**
     * 校验-发起策略扣款
     *
     * @param request req
     * @return DeductStrategyResponse
     */
    private DeductStrategyResponse checkBeforeDeductByStrategy(DeductStrategyRequest request) {
        // 校验时间窗口
        this.isNotTimeWindow(SystemParamKey.PROCESSING_TIME_STRATEGIC_DEDUCT);
        String caseNumber = request.getCaseNumber();
        // 获取剩余次数
        Integer leftCount = this.getDeductLeftCount(caseNumber);
        // 判断剩余次数
        if (leftCount <= 0) {
            logger.info("leftCount limit,caseNumber:{}", caseNumber);
            return DeductStrategyResponse.builder()
                    .errorMsg("已达当日策略扣款次数限制")
                    .build();
        }
        return null;
    }

    /**
     * 保存策略扣款记录
     *
     * @param caseNumber 客户号
     * @param request    request
     * @param userModel  userModel
     * @return DeductStrategyRecord
     */
    private DeductStrategyRecord saveDeductStrategyRecord(String caseNumber, DeductStrategyRequest request, UserModel userModel) {
        Date now = new Date();
        DeductStrategyRecord deductStrategyRecord = new DeductStrategyRecord();
        deductStrategyRecord.setDeductNo(UuidUtil.get32UUID());
        deductStrategyRecord.setCaseNumber(caseNumber);
        deductStrategyRecord.setDeductType(request.getDeductType());
        deductStrategyRecord.setOperatorId(userModel.getUserId());
        deductStrategyRecord.setOperatorRealName(userModel.getRealName());
        deductStrategyRecord.setCreatedAt(now);
        deductStrategyRecord.setUpdatedAt(now);
        deductStrategyRecordRepository.save(deductStrategyRecord);
        return deductStrategyRecord;
    }

    /**
     * 获取策略扣款剩余次数
     *
     * @param caseNumber 客户号
     * @return Integer
     */
    private Integer getDeductLeftCount(String caseNumber) {
        Date startTime = DateUtils.getTimeAtStartOfDay(new Date());
        Date endTime = DateUtils.getTimeAtEndOfDay(new Date());
        Integer count = deductStrategyRecordRepository.countByCaseNumberAndTime(caseNumber, startTime, endTime);
        String paramValue = constantConfigRepository.findByParamCode(ConstantParamCode.POLICY_DEDUCTION_LIMITS);
        return Integer.parseInt(paramValue) - count;
    }

    /**
     * 人工单个用户扣款-前置数据查询
     *
     * @param request request
     * @return DeductSingleManualDataResponse
     */
    public DeductSingleManualDataResponse getDeductManualSingleFrontData(DeductSingleManualFrontDataRequest request, UserModel userModel) {
        // uid、caseNumber，优先用uid
        String uid = request.getUid();
        String caseNumber = request.getCaseNumber();
        // 查询案件
        CaseInfo caseInfo = this.getCaseInfo(uid, caseNumber, userModel.getSelectTenantCode());
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.CASE_NOT_EXISTS_CODE, ErrorResponseConstant.CASE_NOT_EXISTS_MSG);
        }
        uid = caseInfo.getUid();
        String deductType = request.getDeductType();
        // 组装请求
        DeductSingleManualFrontDataReq req = new DeductSingleManualFrontDataReq();
        req.setUid(uid);
        req.setCaseNumber(caseInfo.getCaseNumber());
        req.setDeductDate(new Date());
        // 组装订单信息
        req.setLoans(this.getDeductLoans(caseInfo.getCaseNumber()));
        // 组装操作人信息
        req.setOSystemUserName(this.getOSystemUserName(userModel));
        req.setDeductNumberLimit(this.getDeductNumberLimit(userModel.getSelectTenantCode()));
        req.setDeductType(deductType);
        req.setTenantCode(userModel.getSelectTenantCode());
        // 获取扣款前置数据
        DeductSingleManualFrontDataResp resp = collectionChannelFeignClient.getDeductManualSingleFrontData(req);
        if (resp == null) {
            // 返回案件信息
            DeductSingleManualDataResponse deductSingleManualDataResponse = new DeductSingleManualDataResponse();
            deductSingleManualDataResponse.setCaseNumber(caseInfo.getCaseNumber());
            deductSingleManualDataResponse.setCustomerName(caseInfo.getCustomerName());
            return deductSingleManualDataResponse;
        }
        // 校验是否成功
        if (!BaseResp.ResponseCode.OK.getCode().equals(resp.getResponseCode())) {
            throw new CjjClientException(resp.getResponseCode(), resp.getResponseMsg());
        }
        // 返回成功数据
        DeductSingleManualDataResponse deductSingleManualDataResponse = modelMapper.map(resp, DeductSingleManualDataResponse.class);
        deductSingleManualDataResponse.setCaseNumber(caseInfo.getCaseNumber());
        deductSingleManualDataResponse.setCustomerName(caseInfo.getCustomerName());
        deductSingleManualDataResponse.setLoans(this.assembleDeductLoansResp(resp.getLoans()));
        deductSingleManualDataResponse.setCards(this.assembleDeductCardsResp(resp.getCards()));
        return deductSingleManualDataResponse;
    }

    /**
     * 人工单个用户扣款-扣款试算
     *
     * @param request   request
     * @param userModel userModel
     * @return DeductSingleManualTrialResponse
     */
    public DeductSingleManualTrialResponse deductTrialBySingleManual(DeductSingleManualTrialRequest request, UserModel userModel) {
        String uid = request.getUid();
        DeductSingleManualTrialReq req = new DeductSingleManualTrialReq();
        req.setUid(uid);
        // 组装订单
        req.setLoans(this.assembleDeductLoansReq(uid, request.getLoans()));
        req.setDeductDate(new Date());
        req.setTenantCode(userModel.getSelectTenantCode());
        // 扣款试算
        DeductSingleManualTrialResp resp = collectionChannelFeignClient.deductTrialBySingleManual(req);
        if (resp == null) {
            throw new CjjClientException(ErrorResponseConstant.DEDUCT_TRIAL_ERROR_CODE, ErrorResponseConstant.DEDUCT_TRIAL_ERROR_MSG);
        }
        DeductSingleManualTrialResponse response = new DeductSingleManualTrialResponse();
        response.setLoans(this.assembleDeductLoansResp(resp.getLoans()));
        return response;
    }

    /**
     * 人工单个用户扣款-扣款提交
     *
     * @param request   request
     * @param userModel userModel
     */
    public void tryDeductBySingleManual(DeductSingleManualRequest request, UserModel userModel) {
        // 校验
        this.checkBeforeDeductBySingleManual();
        // 组装扣款请求参数
        DeductSingleManualReq deductSingleManualReq = this.assembleDeductSingleManualReq(request, userModel);
        String uid = deductSingleManualReq.getUid();
        // 响应
        DeductSingleManualResp deductSingleManualResp;
        // 加锁
        String lockKey = DistributedLockConstant.DEDUCT_SINGLE_MANUAL_LOCK + uid;
        boolean isLock = distributedLock.tryLock(lockKey);
        if (isLock) {
            try {
                deductSingleManualResp = collectionChannelFeignClient.deductBySingleManual(deductSingleManualReq);
            } catch (Exception e) {
                if (!(e instanceof CjjException || e instanceof HttpClientException)) {
                    // 非校验类异常记录日志
                    logger.error("deduct error,uid:{}", uid, e);
                }
                throw e;
            } finally {
                distributedLock.unlock(lockKey);
            }
            // 校验是否响应
            if (deductSingleManualResp == null) {
                logger.info("deductSingleManualResp is null,uid:{}", uid);
                throw new CjjServerException();
            }
            // 校验是否成功
            if (!BaseResp.ResponseCode.OK.getCode().equals(deductSingleManualResp.getResponseCode())) {
                throw new CjjClientException(deductSingleManualResp.getResponseCode(), deductSingleManualResp.getResponseMsg());
            }
        } else {
            throw new CjjClientException(ErrorResponseConstant.DEDUCT_BUSY_OPERATION_CODE, ErrorResponseConstant.COMMON_BUSY_OPERATION_MSG);
        }
    }

    /**
     * 人工单个用户扣款-扣款查询列表
     *
     * @param request request
     * @return DeductRecordListResponse
     */
    public DeductRecordListResponse getDeductRecordList(DeductRecordListRequest request, UserModel userModel) {
        List<String> operatorRealNameList= Optional.ofNullable(request.getOperatorRealNames()).orElse(Collections.emptyList());
        List<Long> operatorIds = new ArrayList<>();
        List<String> operatorNames = new ArrayList<>();
        List<String> oSystemUserNames = new ArrayList<>();
        //根据真实姓名获取id、用户名、O系统用户名
        if (CollectionUtils.isNotEmpty(operatorRealNameList)) {
            List<Map<String, String>> userMapList = userRepository.queryByRealNameList(operatorRealNameList);
            operatorIds = this.getOperatorIds(userMapList);
            operatorNames = this.getOperatorNames(userMapList);
            oSystemUserNames = this.getOSystemUserNames(userMapList);
        }
        DeductRecordListReq deductRecordListReq = new DeductRecordListReq();
        deductRecordListReq.setCaseNumbers(request.getCaseNumbers());
        deductRecordListReq.setCustomerName(request.getCustomerName());
        deductRecordListReq.setDeductWay(request.getDeductWay());
        deductRecordListReq.setDeductDateStart(request.getDeductDateStart());
        deductRecordListReq.setDeductDateEnd(request.getDeductDateEnd());
        deductRecordListReq.setOSystemUserNames(oSystemUserNames);
        deductRecordListReq.setOperatorNames(operatorNames);
        deductRecordListReq.setOperatorIds(operatorIds);
        deductRecordListReq.setPageNum(request.getPage());
        deductRecordListReq.setPageSize(request.getSize());
        deductRecordListReq.setTenantCode(userModel.getSelectTenantCode());
        DeductRecordListResp deductRecordListResp = collectionChannelFeignClient.getDeductRecordList(deductRecordListReq);
        DeductRecordListResponse deductRecordListResponse = new DeductRecordListResponse();
        if (deductRecordListResp == null) {
            deductRecordListResponse.setData(Page.empty());
            return deductRecordListResponse;
        }
        List<DeductRecordListVO> deductRecordListVOList = deductRecordListResp.getData();
        if (CollectionUtils.isEmpty(deductRecordListVOList)) {
            deductRecordListResponse.setData(Page.empty());
            return deductRecordListResponse;
        }
        Map<String, String> userNameAndRealNameMap = this.getUserNameAndRealNameMap(deductRecordListVOList);
        List<DeductRecordListModel> deductRecordListModelList = deductRecordListVOList.stream()
                .map(deductRecordListVO -> this.assembleDeductRecordList(deductRecordListVO, userNameAndRealNameMap))
                .collect(Collectors.toList());
        Long total = deductRecordListResp.getTotal();
        Pageable pageable = PageRequest.of(request.getPage() - 1, request.getSize());
        Page<DeductRecordListModel> data = new PageImpl<>(deductRecordListModelList, pageable, total);
        deductRecordListResponse.setData(data);
        return deductRecordListResponse;
    }

    /**
     * 校验-人工单个用户扣款-扣款提交
     */
    private void checkBeforeDeductBySingleManual() {
        // 时间窗口校验
        this.isNotTimeWindow(SystemParamKey.PROCESSING_TIME_MANUAL_DEDUCT);
    }

    /**
     * 是否时间窗口
     */
    private void isNotTimeWindow(String paramCode) {
        // 从常量获取配置
        String paramValue = systemParamService.getSystemParamByCode(paramCode, null);
        if (StringUtils.isBlank(paramValue)) {
            logger.info("is blank,paramValue:{}", paramValue);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, MANUAL_BATCH_DEDUCT_PROCESSING_TIME_MISS_ERROR_MSG);
        }
        try {
            // 解析并且校验
            String[] paramValueArray = paramValue.split(Constant.CONNECT_EN);
            String startTimeStr = paramValueArray[0];
            String startHour = startTimeStr.split(AresContstant.COLON_CHAR_EN)[0];
            String startMinute = startTimeStr.split(AresContstant.COLON_CHAR_EN)[1];
            String endTimeStr = paramValueArray[1];
            String endHour = endTimeStr.split(AresContstant.COLON_CHAR_EN)[0];
            String endMinute = endTimeStr.split(AresContstant.COLON_CHAR_EN)[1];
            LocalTime localTime = LocalTime.now();
            LocalTime startTime = LocalTime.of(Integer.parseInt(startHour), Integer.parseInt(startMinute));
            LocalTime endTime = LocalTime.of(Integer.parseInt(endHour), Integer.parseInt(endMinute));
            // 当前时间是否在时间窗口内
            if (localTime.isBefore(startTime) || localTime.isAfter(endTime)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, MANUAL_BATCH_DEDUCT_EFFECTIVE_TIME_ERROR_MSG);
            }
        } catch (CjjException e) {
            throw e;
        } catch (Exception e) {
            logger.error("扣款起始时间常量配置的格式有误,paramValue:{}", paramValue, e);
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, MANUAL_BATCH_DEDUCT_PROCESSING_TIME_FORMAT_ERROR_MSG);
        }
    }

    /**
     * 组装扣款记录列表
     *
     * @param deductRecordListVO     deductRecordListVO
     * @param userNameAndRealNameMap userNameAndRealNameMap
     * @return DeductRecordListModel DeductRecordListModel
     */
    private DeductRecordListModel assembleDeductRecordList(DeductRecordListVO deductRecordListVO, Map<String, String> userNameAndRealNameMap) {
        DeductRecordListModel deductRecordListModel = new DeductRecordListModel();
        deductRecordListModel.setDeductDate(deductRecordListVO.getDeductDate());
        deductRecordListModel.setCaseNumber(deductRecordListVO.getCaseNumber());
        deductRecordListModel.setCustomerName(deductRecordListVO.getCustomerName());
        deductRecordListModel.setDeductExpectedAmount(deductRecordListVO.getDeductExpectedAmount());
        deductRecordListModel.setDeductSuccessAmount(deductRecordListVO.getDeductSuccessAmount());
        deductRecordListModel.setDeductWay(deductRecordListVO.getDeductWay());
        deductRecordListModel.setOperatorRealName(userNameAndRealNameMap.get(deductRecordListVO.getOperatorName()));
        Optional.ofNullable(deductRecordListVO.getDetails()).ifPresent(details ->
                deductRecordListModel.setDetails(this.assembleDeductRecordDetailList(details)));
        return deductRecordListModel;
    }

    /**
     * 组装扣款记录明细
     *
     * @param deductRecordDetailVOList deductRecordDetailVOList
     * @return DeductRecordResponse
     */
    public List<DeductRecordDetailModel> assembleDeductRecordDetailList(List<DeductRecordDetailVO> deductRecordDetailVOList) {
        return deductRecordDetailVOList.stream().map(this::assembleDeductRecordDetail).collect(Collectors.toList());
    }

    /**
     * 组装扣款记录明细
     *
     * @param deductRecordDetailVO deductRecordDetailVOList
     * @return DeductRecordResponse
     */
    private DeductRecordDetailModel assembleDeductRecordDetail(DeductRecordDetailVO deductRecordDetailVO) {
        DeductRecordDetailModel deductRecordDetailModel = new DeductRecordDetailModel();
        deductRecordDetailModel.setDeductNo(deductRecordDetailVO.getDeductNo());
        deductRecordDetailModel.setLoanNo(deductRecordDetailVO.getLoanNo());
        deductRecordDetailModel.setAssetBank(deductRecordDetailVO.getAssetBank());
        deductRecordDetailModel.setCardNo(deductRecordDetailVO.getCardNo());
        deductRecordDetailModel.setBank(deductRecordDetailVO.getBank());
        deductRecordDetailModel.setChannel(deductRecordDetailVO.getChannel());
        deductRecordDetailModel.setDeductExpectedAmount(deductRecordDetailVO.getDeductExpectedAmount());
        deductRecordDetailModel.setDeductSuccessAmount(deductRecordDetailVO.getDeductSuccessAmount());
        deductRecordDetailModel.setBookedTime(deductRecordDetailVO.getBookedTime());
        deductRecordDetailModel.setDeductTime(deductRecordDetailVO.getDeductTime());
        deductRecordDetailModel.setDeductStatus(deductRecordDetailVO.getDeductStatus());
        return deductRecordDetailModel;
    }

    /**
     * 人工单个用户扣款-扣款提交-参数组装
     *
     * @param request   req
     * @param userModel userModel
     * @return DeductSingleManualReq
     */
    private DeductSingleManualReq assembleDeductSingleManualReq(DeductSingleManualRequest request, UserModel userModel) {
        // uid、caseNumber，优先用uid
        String uid = request.getUid();
        String caseNumber = request.getCaseNumber();
        // 查询案件
        CaseInfo caseInfo = this.getCaseInfo(uid, caseNumber, userModel.getSelectTenantCode());
        if (caseInfo == null) {
            // 案件不存在
            throw new CjjClientException(ErrorResponseConstant.CASE_NOT_EXISTS_CODE, ErrorResponseConstant.CASE_NOT_EXISTS_MSG);
        }
        // 组装请求
        uid = caseInfo.getUid();
        DeductSingleManualReq deductSingleManualReq = modelMapper.map(request, DeductSingleManualReq.class);
        deductSingleManualReq.setUid(uid);
        deductSingleManualReq.setCaseNumber(caseInfo.getCaseNumber());
        deductSingleManualReq.setCustomerName(caseInfo.getCustomerName());
        deductSingleManualReq.setDeductDate(new Date());
        // 组装订单
        deductSingleManualReq.setLoans(this.assembleDeductLoansReq(uid, request.getLoans()));
        // 组装发起人信息
        deductSingleManualReq.setOSystemUserName(this.getOSystemUserName(userModel));
        deductSingleManualReq.setOperatorId(userModel.getUserId());
        deductSingleManualReq.setOperatorName(userModel.getUserName());
        // 组装系统配置的扣款次数
        deductSingleManualReq.setDeductNumberLimit(this.getDeductNumberLimit(userModel.getSelectTenantCode()));
        deductSingleManualReq.setTenantCode(userModel.getSelectTenantCode());
        return deductSingleManualReq;
    }

    /**
     * 组装扣款订单
     *
     * @param loans loans
     * @return List<DeductLoanModel>
     */
    private List<DeductLoanModel> assembleDeductLoansResp(List<DeductLoanVO> loans) {
        if (CollectionUtils.isEmpty(loans)) {
            return Collections.emptyList();
        }
        Type listType = new TypeToken<List<DeductLoanModel>>() {
        }.getType();
        return modelMapper.map(loans, listType);
    }

    /**
     * 组装扣款订单
     *
     * @param uid   uid
     * @param loans loans
     * @return List<DeductLoanReq>
     */
    private List<DeductLoanReq> assembleDeductLoansReq(String uid, List<DeductLoanModel> loans) {
        if (CollectionUtils.isEmpty(loans)) {
            return Collections.emptyList();
        }
        List<String> loanNoList = loanInfoRepository.findLoanNoByUid(uid);
        return loans.stream()
                .map(loan -> {
                    String loanNo = loan.getLoanNo();
                    if (!loanNoList.contains(loanNo)) {
                        throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
                    }
                    DeductLoanReq deductLoanReq = new DeductLoanReq();
                    deductLoanReq.setLoanNo(loanNo);
                    deductLoanReq.setOrderDeductAmount(loan.getOrderDeductAmount());
                    return deductLoanReq;
                }).collect(Collectors.toList());
    }

    /**
     * 组装扣款银行卡
     *
     * @param cards cards
     * @return List<DeductCardModel>
     */
    private List<DeductCardModel> assembleDeductCardsResp(List<DeductCardVO> cards) {
        if (CollectionUtils.isEmpty(cards)) {
            return Collections.emptyList();
        }
        Type listType = new TypeToken<List<DeductCardModel>>() {
        }.getType();
        return modelMapper.map(cards, listType);
    }

    /**
     * 获取扣款订单
     *
     * @param caseNumber caseNumber
     * @return List<DeductLoanReq>
     */
    private List<DeductLoanReq> getDeductLoans(String caseNumber) {
        List<String> loanNoList = loanInfoRepository.findLoanNoByCaseNumber(caseNumber);
        if (CollectionUtils.isEmpty(loanNoList)) {
            return Collections.emptyList();
        }
        return loanNoList.stream()
                .map(loanNo -> {
                    DeductLoanReq deductLoanReq = new DeductLoanReq();
                    deductLoanReq.setLoanNo(loanNo);
                    return deductLoanReq;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取扣款次数限制
     *
     * @return Integer
     */
    private Integer getDeductNumberLimit(String tenantCode) {
        Map<String, String> tenantSystemParam = configs.getTenantSystemParam().getOrDefault(tenantCode, new HashMap<>());
        String deductNumberLimitConfigValue = tenantSystemParam.get(SystemParamKey.DEDUCTION_LIMITS);
        if (StringUtils.isNotBlank(deductNumberLimitConfigValue)) {
            return Integer.parseInt(deductNumberLimitConfigValue);
        }
        logger.warn("【扣款次数限制】简易配置缺失, tenantCode:{}", tenantCode);

        // 老公共配置表兜底
        String deductNumberLimit = systemParamService.getSystemParamByCode(SystemParamKey.DEDUCTION_LIMITS, null);
        if (StringUtils.isBlank(deductNumberLimit)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "【扣款次数限制】配置缺失，请联系管理员！");
        }
        return Integer.parseInt(deductNumberLimit);
    }

    /**
     * 获取O系统用户名
     *
     * @param userModel userModel
     * @return String O系统用户名
     */
    private String getOSystemUserName(UserModel userModel) {
        // 是否是委外
        if (DepartmentType.OUTER.equals(userModel.getDepartmentType())) {
            Long deptId = userModel.getDeptId();
            return departmentRepository.queryDeptOwnerUserNameById(deptId);
        }
        return userModel.getUserName();
    }

    /**
     * 获取O系统用户名
     *
     * @param userMapList userMapList
     * @return List<String> O系统用户名
     */
    private List<String> getOSystemUserNames(List<Map<String, String>> userMapList) {
        if (CollectionUtils.isEmpty(userMapList)) {
            return null;
        }
        List<Long> outerDeptIdList = this.getOuterDeptIdList(userMapList);
        Set<Long> outsourceDeptIdSet = new HashSet<>();
        Set<String> oSystemUserNameSet = new HashSet<>();
        userMapList.forEach(user -> {
            String userName = user.get("userName");
            Long deptId = Long.parseLong(user.get("deptId"));
            // 是否是委外
            if (outerDeptIdList.contains(deptId)) {
                outsourceDeptIdSet.add(deptId);
            } else {
                oSystemUserNameSet.add(userName);
            }
        });
        if (CollectionUtils.isNotEmpty(outsourceDeptIdSet)) {
            List<String> deptOwnerUserNameList = departmentRepository.queryDeptOwnerUserNameById(new ArrayList<>(outsourceDeptIdSet));
            if (CollectionUtils.isNotEmpty(deptOwnerUserNameList)) {
                oSystemUserNameSet.addAll(deptOwnerUserNameList);
            }
        }
        return new ArrayList<>(oSystemUserNameSet);
    }

    /**
     * 获取委外机构Id
     *
     * @param userMapList userMapList
     * @return List<Long>
     */
    private List<Long> getOuterDeptIdList(List<Map<String, String>> userMapList) {
        List<Long> deptIdList = userMapList.stream().map(user -> Long.parseLong(user.get("deptId"))).collect(Collectors.toList());
        return departmentRepository.queryIdByIdAndDeptType(deptIdList, DepartmentType.OUTER.name());
    }

    /**
     * 获取操作人Id
     *
     * @param userMapList userMapList
     * @return List<Long>
     */
    private List<Long> getOperatorIds(List<Map<String, String>> userMapList) {
        return userMapList.stream().map(user -> Long.parseLong(user.get("id"))).collect(Collectors.toList());
    }

    /**
     * 获取操作人
     *
     * @param userMapList userMapList
     * @return List<String>
     */
    private List<String> getOperatorNames(List<Map<String, String>> userMapList) {
        return userMapList.stream().map(user -> user.get("userName")).collect(Collectors.toList());
    }

    /**
     * 获取UserName、RealName映射Map
     *
     * @param deductRecordListVOList deductRecordListVOList
     * @return Map<String, String>
     */
    private Map<String, String> getUserNameAndRealNameMap(List<DeductRecordListVO> deductRecordListVOList) {
        List<String> operatorNameList = deductRecordListVOList.stream()
                .map(DeductRecordListVO::getOperatorName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(operatorNameList)) {
            return Maps.newHashMap();
        }
        List<Map<String, String>> userList = userRepository.queryByUserNameList(operatorNameList);
        return userList.stream()
                .collect(Collectors.toMap(user -> user.get("userName"), user -> user.get("realName"), (key1, key2) -> key2));
    }

    /**
     * 获取案件
     *
     * @param uid              客户Uid
     * @param caseNumber       客户号
     * @param selectTenantCode 扣款请求
     * @return CaseInfo
     */
    private CaseInfo getCaseInfo(String uid, String caseNumber, String selectTenantCode) {
        // 优先使用uid
        if (StringUtils.isNotBlank(uid)) {
            return caseInfoRepository.queryByUidAndTenantCode(uid, selectTenantCode);
        }
        // 其次使用客户号
        if (StringUtils.isNotBlank(caseNumber)) {
            return caseInfoRepository.findByCaseNumber(caseNumber);
        }
        return null;
    }

}
