package cn.caijiajia.collectionengine.service;

import cn.caijiajia.collectionengine.common.constant.*;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.ares.PlcRecommendActionRecord;
import cn.caijiajia.collectionengine.domain.ares.PlcRecommendActionRecordExample;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.RecommendCaseInfoExample;
import cn.caijiajia.collectionengine.dto.RecommendCaseDto;
import cn.caijiajia.collectionengine.enums.AllocatedStatus;
import cn.caijiajia.collectionengine.enums.CommonState;
import cn.caijiajia.collectionengine.enums.RecommendCaseScene2AllocatedStatus;
import cn.caijiajia.collectionengine.mapper.ares.PlcCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.ares.PlcRecommendActionRecordMapper;
import cn.caijiajia.collectionengine.mapper.collectionengine.RecommendCaseInfoMapper;
import cn.caijiajia.collectionengine.req.RecommendCaseHeartbeatReq;
import cn.caijiajia.collectionengine.req.RecommendCaseInfoUpdateReq;
import cn.caijiajia.collectionengine.resp.CaseRecommendResp;
import cn.caijiajia.collectionengine.resp.RecommendCaseInfoResp;
import cn.caijiajia.collectionengine.resp.UpdateRecommendCaseInfoResp;
import cn.caijiajia.collectionengine.util.DateUtils;
import cn.caijiajia.collectionengine.util.INameConvertEnumUtils;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/12
 */
@Service
@Slf4j
public class RecommendCaseInfoService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private RecommendCaseInfoMapper recommendCaseInfoMapper;
    @Resource
    private PlcRecommendActionRecordMapper plcRecommendActionRecordMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private Configs configs;
    @Resource
    private DistributedLock distributedLock;

    /**
     * 根据caseNumber查询RecommendCaseInfo
     */
    public RecommendCaseInfoResp selectByCaseNumber(String caseNumber) {
        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria()
                .andCaseNumberEqualTo(caseNumber);
        List<RecommendCaseInfo> recommendCaseInfos = recommendCaseInfoMapper.selectByExample(recommendCaseInfoExample);

        if (CollectionUtils.isNotEmpty(recommendCaseInfos)) {
            RecommendCaseInfo recommendCaseInfo = recommendCaseInfos.get(0);
            return RecommendCaseInfoResp.builder()
                    .caseNumber(recommendCaseInfo.getCaseNumber())
                    .caseStatus(INameConvertEnumUtils.convertToEnum(CaseStatusEnum.class, recommendCaseInfo.getCaseStatus()))
                    .recommendCountLeft(recommendCaseInfo.getRecommendCountLeft())
                    .ruleCode(recommendCaseInfo.getRuleCode())
                    .recentCollectorId(recommendCaseInfo.getRecentCollectorId())
                    .build();
        }
        return RecommendCaseInfoResp.builder().build();
    }

    /**
     * 根据caseNumber更新RecommendCaseInfo
     */
    public UpdateRecommendCaseInfoResp updateRecommendCaseInfo(RecommendCaseInfoUpdateReq recommendCaseInfoUpdateReq) {
        UpdateRecommendCaseInfoResp updateRecommendCaseInfoResp = UpdateRecommendCaseInfoResp.builder()
                .code(200)
                .message("更新成功")
                .build();
        boolean isChecked = checkRecommendCaseInfoUpdateReq(recommendCaseInfoUpdateReq, updateRecommendCaseInfoResp);
        if (!isChecked) {
            return updateRecommendCaseInfoResp;
        }
        String caseNumber = recommendCaseInfoUpdateReq.getCaseNumber();
        RecommendCaseInfo dbRecommendCaseInfo = recommendCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (dbRecommendCaseInfo == null) {
            return updateRecommendCaseInfoResp;
        }
        String caseStatus = this.autoReleaseCaseStatus(recommendCaseInfoUpdateReq.getCaseStatus(), dbRecommendCaseInfo.getRecommendCountLeft());
        String allocatedStatus = RecommendCaseScene2AllocatedStatus.getAllocatedStatus(recommendCaseInfoUpdateReq.getScene());
        RecommendCaseInfo recommendCaseInfo = new RecommendCaseInfo();
        recommendCaseInfo.setId(dbRecommendCaseInfo.getId());
        recommendCaseInfo.setCaseStatus(caseStatus);
        if (StringUtils.isNotBlank(allocatedStatus)) {
            recommendCaseInfo.setAllocatedStatus(allocatedStatus);
        }
        int i = recommendCaseInfoMapper.updateByPrimaryKeySelective(recommendCaseInfo);
        updateRecommendCaseInfoResp.setCount(i);
        return updateRecommendCaseInfoResp;
    }

    /**
     * 获取案件推荐
     *
     * @param collectorId 催收员Id
     * @return CaseRecommendResp 案件推荐信息
     */
    public CaseRecommendResp getCaseRecommend(Long collectorId) {
        this.autoReleaseCase(collectorId);
        CaseRecommendResp caseRecommendResp = this.checkBeforeCaseRecommend();
        if (caseRecommendResp != null) {
            return caseRecommendResp;
        }
        caseRecommendResp = this.getRecommendCaseByRule(collectorId);
        String caseNumber = caseRecommendResp.getCaseNumber();
        if (StringUtils.isBlank(caseNumber)) {
            return caseRecommendResp;
        }
        return this.assembleCaseRecommendResp(caseNumber);
    }

    /**
     * 停催时更新推荐案件池
     *
     * @param caseNumber 客户号
     */
    public void updateCaseWhenCaseStop(String caseNumber) {
        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria()
                .andCaseNumberEqualTo(caseNumber)
                .andCaseStatusNotIn(Arrays.asList(CaseStatusEnum.PROCESSED.name(), CaseStatusEnum.PAID_OFF.name()));
        RecommendCaseInfo recommendCaseInfo = new RecommendCaseInfo();
        recommendCaseInfo.setCaseStatus(CaseStatusEnum.PROCESSED.name());
        recommendCaseInfo.setAllocatedStatus(AllocatedStatus.ALLOCATED.name());
        recommendCaseInfo.setUpdatedAt(new Date());
        int row = recommendCaseInfoMapper.updateByExampleSelective(recommendCaseInfo, recommendCaseInfoExample);
        logger.info("caseNumber:{},row:{}", caseNumber, row);
    }

    /**
     * 自动释放推荐案件
     *
     * @param collectorId 催收员Id
     */
    private void autoReleaseCase(Long collectorId) {
        List<RecommendCaseInfo> recommendCaseInfoList = recommendCaseInfoMapper.selectByRecentCollectorIdAndCaseStatus(collectorId, CaseStatusEnum.PROCESSING.name());
        if (CollectionUtils.isEmpty(recommendCaseInfoList)) {
            return;
        }
        recommendCaseInfoMapper.batchUpdate(recommendCaseInfoList.stream().map(this::autoReleaseCaseWhenProcessing).collect(Collectors.toList()));
    }

    /**
     * 案件处于处理中，自动释放推荐案件状态至终态
     *
     * @param recommendCaseInfo recommendCaseInfo
     */
    public RecommendCaseInfo autoReleaseCaseWhenProcessing(RecommendCaseInfo recommendCaseInfo) {
        RecommendCaseInfo record = new RecommendCaseInfo();
        record.setId(recommendCaseInfo.getId());
        Long recommendCountLeft = recommendCaseInfo.getRecommendCountLeft();
        if (recommendCountLeft > 0) {
            record.setCaseStatus(CaseStatusEnum.PENDING.name());
            return record;
        }
        record.setCaseStatus(CaseStatusEnum.PROCESSED.name());
        return record;
    }

    /**
     * 自动释放推荐案件状态至终态
     *
     * @param targetCaseStatus   目标案件状态
     * @param recommendCountLeft 剩余推荐次数
     * @return String
     */
    private String autoReleaseCaseStatus(String targetCaseStatus, Long recommendCountLeft) {
        if (CaseStatusEnum.PENDING.name().equals(targetCaseStatus) && recommendCountLeft == 0) {
            targetCaseStatus = CaseStatusEnum.PROCESSED.name();
        }
        return targetCaseStatus;
    }

    /**
     * 案件推荐校验
     *
     * @return CaseRecommendResp
     */
    private CaseRecommendResp checkBeforeCaseRecommend() {
        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        int allDataCount = recommendCaseInfoMapper.countByExample(recommendCaseInfoExample);
        if (allDataCount == 0) {
            return CaseRecommendResp.builder()
                    .code(ErrorResponseConstant.CASE_RECOMMEND_NO_DATA_CODE)
                    .message(ErrorResponseConstant.CASE_RECOMMEND_NO_DATA_MSG)
                    .build();
        }
        recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria().andCaseStatusIn(Arrays.asList(CaseStatusEnum.PROCESSED.name(), CaseStatusEnum.PAID_OFF.name()));
        int processedAndPaidOffCount = recommendCaseInfoMapper.countByExample(recommendCaseInfoExample);
        if (processedAndPaidOffCount == allDataCount) {
            return CaseRecommendResp.builder()
                    .code(ErrorResponseConstant.CASE_RECOMMEND_OVER_RECOMMEND_LIMIT_CODE)
                    .message(ErrorResponseConstant.CASE_RECOMMEND_OVER_RECOMMEND_LIMIT_MSG)
                    .build();
        }
        return null;
    }

    /**
     * 获取推荐案件号
     *
     * @param collectorId 催收员Id
     * @return CaseRecommendResp 案件推荐响应
     */
    private CaseRecommendResp getRecommendCaseByRule(Long collectorId) {
        final Integer casePageSizeLimit = configs.getCaseRecommendPageSizeLimit();
        final Integer caseMaxSizeLimit = configs.getCaseRecommendMaxSizeLimit();
        final Integer timeLimit = configs.getCaseRecommendHistoryTimeLimit();
        Date endTime = DateUtils.transform(LocalDateTime.now().minusMinutes(timeLimit));
        Integer offset = 0;
        List<RecommendCaseDto> recommendCaseDtoList = recommendCaseInfoMapper.selectCaseNumberByCollectorId(collectorId, offset, casePageSizeLimit);
        AtomicInteger recommendHistoryTimeLimitCount = new AtomicInteger();
        Integer recommendCaseCount = 0;
        while (CollectionUtils.isNotEmpty(recommendCaseDtoList) && offset < caseMaxSizeLimit) {
            recommendCaseCount += recommendCaseDtoList.size();
            String caseNumber = this.getRecommendCaseByRule(collectorId, recommendCaseDtoList, endTime,
                    recommendHistoryTimeLimitCount);
            if (StringUtils.isNotBlank(caseNumber)) {
                logger.info("recommend success,collectorId:{},caseNumber:{}", collectorId, caseNumber);
                return CaseRecommendResp.builder()
                        .code(HttpStatus.OK.value())
                        .caseNumber(caseNumber)
                        .build();
            }
            offset += casePageSizeLimit;
            recommendCaseDtoList = recommendCaseInfoMapper.selectCaseNumberByCollectorId(collectorId, offset, casePageSizeLimit);
        }
        logger.info("recommend fail,collectorId:{},endTime:{},recommendHistoryTimeLimitCount:{}", collectorId, endTime, recommendHistoryTimeLimitCount);
        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria().andCaseStatusEqualTo(CaseStatusEnum.PENDING.name());
        int notBusyCount = recommendCaseInfoMapper.countByExample(recommendCaseInfoExample);
        if (notBusyCount == 0) {
            return CaseRecommendResp.builder()
                    .code(ErrorResponseConstant.CASE_RECOMMEND_BUSY_CODE)
                    .message(ErrorResponseConstant.CASE_RECOMMEND_BUSY_MSG.replace("{VALUE}", timeLimit.toString()))
                    .build();
        }
        if (recommendCaseCount != 0 && recommendCaseCount.equals(recommendHistoryTimeLimitCount.get())) {
            return CaseRecommendResp.builder()
                    .code(ErrorResponseConstant.CASE_RECOMMEND_TIME_LIMIT_CODE)
                    .message(ErrorResponseConstant.CASE_RECOMMEND_TIME_LIMIT_MSG.replace("{VALUE}", timeLimit.toString()))
                    .build();
        }
        return CaseRecommendResp.builder()
                .code(ErrorResponseConstant.CASE_RECOMMEND_NO_DATA_CODE)
                .message(ErrorResponseConstant.CASE_RECOMMEND_NO_DATA_MSG)
                .build();
    }

    /**
     * 获取推荐案件号
     *
     * @param collectorId                    催收员Id
     * @param recommendCaseDtoList           推荐案件List
     * @param endTime                        结束时间
     * @param recommendHistoryTimeLimitCount 推荐历史时间限制统计
     * @return String 推荐案件号
     */
    private String getRecommendCaseByRule(Long collectorId,
                                          List<RecommendCaseDto> recommendCaseDtoList,
                                          Date endTime,
                                          AtomicInteger recommendHistoryTimeLimitCount) {
        recommendCaseDtoList.forEach(recommendCaseDto -> recommendCaseDto.setRandomValue(Math.random()));
        Comparator<RecommendCaseDto> scoreComparator =
                Comparator.comparing(RecommendCaseDto::getScore, Comparator.nullsLast(Comparator.naturalOrder())).reversed();
        Comparator<RecommendCaseDto> randomValueComparator =
                Comparator.comparing(RecommendCaseDto::getRandomValue, Comparator.nullsLast(Comparator.naturalOrder()));
        recommendCaseDtoList.sort(scoreComparator.thenComparing(randomValueComparator));
        return recommendCaseDtoList.stream().filter(recommendCaseDto -> {
            String caseNumber = recommendCaseDto.getCaseNumber();
            String key = DistributeLockConstant.CASE_RECOMMEND_LOCK + caseNumber;
            boolean isLock = distributedLock.tryLock(key);
            if (isLock) {
                try {
                    Long recommendCaseInfoId = recommendCaseDto.getId();
                    boolean matchResult = this.matchRecommendCaseByRule(recommendCaseInfoId, endTime, recommendHistoryTimeLimitCount);
                    if (matchResult) {
                        this.updateCaseWhenProcessing(recommendCaseInfoId, collectorId);
                        return true;
                    }
                } catch (Exception e) {
                    logger.error("caseNumber:{}", caseNumber, e);
                } finally {
                    distributedLock.unlock(key);
                }
            }
            return false;
        }).findFirst().map(RecommendCaseDto::getCaseNumber).orElse(null);
    }

    /**
     * 根据规则匹配案件
     *
     * @param recommendCaseInfoId            推荐案件池Id
     * @param endTime                        结束时间
     * @param recommendHistoryTimeLimitCount 推荐历史时间限制统计
     * @return boolean 匹配结果: true 是 false 否
     */
    private boolean matchRecommendCaseByRule(Long recommendCaseInfoId,
                                             Date endTime,
                                             AtomicInteger recommendHistoryTimeLimitCount) {
        RecommendCaseInfo recommendCaseInfo = recommendCaseInfoMapper.selectByPrimaryKey(recommendCaseInfoId);
        String caseNumber = recommendCaseInfo.getCaseNumber();
        String caseStatus = recommendCaseInfo.getCaseStatus();
        if (!CaseStatusEnum.PENDING.name().equals(caseStatus)) {
            logger.info("case status not pending,recommendCaseInfoId:{},caseNumber:{},caseStatus:{}", recommendCaseInfoId, caseNumber, caseStatus);
            return false;
        }
        Long recommendCountLeft = recommendCaseInfo.getRecommendCountLeft();
        if (recommendCountLeft <= 0) {
            logger.info("recommendCountLeft <= 0,recommendCaseInfoId:{},caseNumber:{},caseStatus:{}", recommendCaseInfoId, caseNumber, caseStatus);
            return false;
        }
        String stopCollectionStatus = plcCaseInfoMapper.selectStopCollectionStatusByCaseNumber(caseNumber);
        if (StopCollectionStatusEnum.YES.name().equals(stopCollectionStatus)) {
            logger.info("case is stop,recommendCaseInfoId:{},caseNumber:{},caseStatus:{}", recommendCaseInfoId, caseNumber, caseStatus);
            return false;
        }
        // 调度规则开关
        boolean isRuleClose = CommonState.DISABLED.name().equals(configs.getCaseRecommendRuleFlag());
        if (isRuleClose) {
            return true;
        }
        // 是否有推荐动作
        List<PlcRecommendActionRecord> plcRecommendActionRecordList = this.getPlcRecommendActionRecordList(caseNumber, endTime);
        boolean isNoActionByCollector = CollectionUtils.isEmpty(plcRecommendActionRecordList);
        if (isNoActionByCollector) {
            return true;
        }
        recommendHistoryTimeLimitCount.incrementAndGet();
        logger.info("is ActionByCollector,recommendCaseInfoId:{},caseNumber:{}", recommendCaseInfoId, caseNumber);
        return false;
    }

    /**
     * 获取推荐动作记录
     *
     * @param caseNumber 客户号
     * @param endTime    结束时间
     * @return List<PlcRecommendActionRecord>
     */
    private List<PlcRecommendActionRecord> getPlcRecommendActionRecordList(String caseNumber, Date endTime) {
        PlcRecommendActionRecordExample plcRecommendActionRecordExample = new PlcRecommendActionRecordExample();
        plcRecommendActionRecordExample.createCriteria().andCaseNumberEqualTo(caseNumber).andEndTimeGreaterThanOrEqualTo(endTime);
        return plcRecommendActionRecordMapper.selectByExample(plcRecommendActionRecordExample);
    }

    /**
     * 处理中，更新推荐案件
     *
     * @param recommendCaseInfoId 推荐案件池Id
     * @param collectorId         催收员Id
     */
    private void updateCaseWhenProcessing(Long recommendCaseInfoId, Long collectorId) {
        RecommendCaseInfo recommendCaseInfo = new RecommendCaseInfo();
        recommendCaseInfo.setId(recommendCaseInfoId);
        recommendCaseInfo.setCaseStatus(CaseStatusEnum.PROCESSING.name());
        recommendCaseInfo.setRecentCollectorId(collectorId);
        recommendCaseInfo.setUpdatedAt(new Date());
        recommendCaseInfoMapper.updateCaseWhenProcessing(recommendCaseInfo);
    }

    /**
     * 组装CaseRecommendResp
     *
     * @param caseNumber 客户号
     * @return CaseRecommendResp
     */
    private CaseRecommendResp assembleCaseRecommendResp(String caseNumber) {
        CaseRecommendResp caseRecommendResp = new CaseRecommendResp();
        caseRecommendResp.setCode(HttpStatus.OK.value());
        RecommendCaseInfo recommendCaseInfo = recommendCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (recommendCaseInfo == null) {
            logger.info("recommendCaseInfo is null,caseNumber:{}", caseNumber);
            return caseRecommendResp;
        }
        caseRecommendResp.setCaseNumber(recommendCaseInfo.getCaseNumber());
        caseRecommendResp.setRuleCode(recommendCaseInfo.getRuleCode());
        caseRecommendResp.setRecommendCountLeft(recommendCaseInfo.getRecommendCountLeft());
        caseRecommendResp.setCaseStatus(INameConvertEnumUtils.convertToEnum(CaseStatusEnum.class, recommendCaseInfo.getCaseStatus()));
        return caseRecommendResp;
    }

    private boolean checkRecommendCaseInfoUpdateReq(RecommendCaseInfoUpdateReq recommendCaseInfoUpdateReq, UpdateRecommendCaseInfoResp updateRecommendCaseInfoResp) {
        CaseStatusEnum caseStatusEnum = INameConvertEnumUtils.convertToEnum(CaseStatusEnum.class, recommendCaseInfoUpdateReq.getCaseStatus());
        if (Objects.nonNull(recommendCaseInfoUpdateReq.getCaseStatus()) && Objects.isNull(caseStatusEnum)) {
            updateRecommendCaseInfoResp.setCode(10001);
            updateRecommendCaseInfoResp.setMessage("案件状态枚举值不合理，案件状态枚举值为PENDING、PROCESSING、PROCESSED、PAID_OFF");
            return false;
        }
        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria()
                .andCaseNumberEqualTo(recommendCaseInfoUpdateReq.getCaseNumber());
        List<RecommendCaseInfo> recommendCaseInfos = recommendCaseInfoMapper.selectByExample(recommendCaseInfoExample);
        if (CollectionUtils.isEmpty(recommendCaseInfos)) {
            return false;
        }
        if (CollectionUtils.isNotEmpty(recommendCaseInfos) && recommendCaseInfos.size() > 1) {
            updateRecommendCaseInfoResp.setCode(10004);
            updateRecommendCaseInfoResp.setMessage("客户号匹配到多条数据，CaseNumber：" + recommendCaseInfoUpdateReq.getCaseNumber());
            return false;
        }
        RecommendCaseInfo recommendCaseInfo = recommendCaseInfos.get(0);
        Long recentCollectorId = recommendCaseInfoUpdateReq.getRecentCollectorId();
        boolean isAuthError = recentCollectorId != null && !recentCollectorId.equals(recommendCaseInfo.getRecentCollectorId());
        if (isAuthError) {
            return false;
        }
        CaseStatusEnum preCaseStatusEnum = INameConvertEnumUtils.convertToEnum(CaseStatusEnum.class, recommendCaseInfo.getCaseStatus());
        // 案件状态转换校验
        boolean needCaseStatusCheck = false;
        boolean caseStatusChecked = false;
        if (Objects.nonNull(preCaseStatusEnum) && Objects.nonNull(caseStatusEnum)) {
            if (caseStatusEnum.equals(preCaseStatusEnum)) {
                return true;
            }
            needCaseStatusCheck = true;
            switch (caseStatusEnum) {
                case PENDING:
                    if (preCaseStatusEnum.equals(CaseStatusEnum.PROCESSING)) {
                        caseStatusChecked = true;
                    }
                    break;
                case PROCESSED:
                    if (preCaseStatusEnum.equals(CaseStatusEnum.PROCESSING)) {
                        caseStatusChecked = true;
                    }
                    if (preCaseStatusEnum.equals(CaseStatusEnum.PENDING)) {
                        caseStatusChecked = true;
                    }
                    break;
                case PROCESSING:
                    if (preCaseStatusEnum.equals(CaseStatusEnum.PENDING)) {
                        caseStatusChecked = true;
                    }
                    break;
                case PAID_OFF:
                    caseStatusChecked = true;
                    break;
                default:
                    break;
            }
        }
        if (needCaseStatusCheck && !caseStatusChecked) {
            updateRecommendCaseInfoResp.setCode(10005);
            updateRecommendCaseInfoResp.setMessage("案件状态流转不合理，preCaseStatus：" + recommendCaseInfo.getCaseStatus() + " postCaseStatus：" + recommendCaseInfoUpdateReq.getCaseStatus());
            return false;
        }

        return true;
    }

    /**
     * 推荐案件心跳
     *
     * @param recommendCaseHeartbeatReq req
     */
    public void caseRecommendHeartbeat(RecommendCaseHeartbeatReq recommendCaseHeartbeatReq) {
        RecommendCaseInfoExample recommendCaseInfoExample = new RecommendCaseInfoExample();
        recommendCaseInfoExample.createCriteria()
                .andCaseStatusEqualTo(CaseStatusEnum.PROCESSING.name())
                .andRecentCollectorIdEqualTo(recommendCaseHeartbeatReq.getCollectorId())
                .andCaseNumberEqualTo(recommendCaseHeartbeatReq.getCaseNumber());
        RecommendCaseInfo recommendCaseInfo = new RecommendCaseInfo();
        recommendCaseInfo.setUpdatedAt(new Date());
        recommendCaseInfoMapper.updateByExampleSelective(recommendCaseInfo, recommendCaseInfoExample);
    }

}
