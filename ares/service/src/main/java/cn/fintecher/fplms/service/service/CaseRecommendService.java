package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionengine.common.constant.RecommendCaseScene;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import cn.fintecher.fplms.common.enums.AllocatedStatus;
import cn.fintecher.fplms.common.enums.TurnGoal;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.common.enums.TurnType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.bo.allot.CaseTurnRecordBO;
import cn.fintecher.fplms.service.bo.allot.RecommendDistributeParamBO;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.feign.CollectionEngineFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.model.response.CaseRecommendBaseResponse;
import cn.fintecher.fplms.service.model.response.RecommendCaseInfoResponse;
import cn.fintecher.fplms.service.model.response.RecommendFeignCaseInfoVO;
import cn.fintecher.fplms.service.model.response.RecommendFeignPollCaseVO;
import cn.fintecher.fplms.service.repository.CaseInfoRecordRepository;
import cn.fintecher.fplms.service.repository.RecommendActionRecordRepository;
import cn.fintecher.fplms.service.service.enums.CaseInfoRecordSourceEnum;
import cn.fintecher.fplms.service.service.enums.CollectionStatus;
import cn.fintecher.fplms.service.service.enums.RecommendActionEnum;
import cn.fintecher.fplms.service.service.enums.RecommendCaseStatusEnum;
import cn.fintecher.fplms.service.utils.DateUtils;
import cn.hutool.core.collection.IterUtil;
import cn.sunline.feignclient.TnqBillClientV2;
import cn.sunline.feignclient.model.tnq.TNQBillReqFeign;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

/**
 * Copyright (C), 2022, 上海数禾信息有限公司
 * FileName: CaseRecommendService
 *
 * @author: feiyang.duan
 * @date: 2022/12/7 5:44 PM
 * @description: 案件智能推荐业务
 */
@Service
@Slf4j
public class CaseRecommendService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private Configs configs;
    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private CollectionEngineFeignClient collectionEngineFeignClient;

    @Autowired
    private CaseInfoService caseInfoService;

    @Autowired
    private RecommendActionRecordRepository recommendActionRecordRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private RuleCodeService ruleCodeService;

    @Autowired
    private CaseInfoRecordRepository caseInfoRecordRepository;

    @Autowired
    private TnqBillClientV2 tnqBillClientV2;

    public CaseRecommendBaseResponse<RecommendCaseInfoResponse> pollCase(RecommendPollCaseRequest request, UserModel userModel) {
        // 时间窗口判断
        if (!this.isOnTime()) {
            return CaseRecommendBaseResponse.error(202, "案件智能推荐作业已经结束！等待自动分案");
        }

        // 去CE查询案件
        RecommendFeignPollCaseVO vo = this.getRecommendByCE(userModel.getUserId());
        if (vo.getCode() != HttpStatus.OK.value()) {
            return CaseRecommendBaseResponse.error(vo.getCode(), vo.getMessage());
        }
        if (StringUtils.isBlank(vo.getCaseNumber())) {
            return CaseRecommendBaseResponse.error(201, "无案件推荐");
        }
        // 查询客户号
        CaseInfo caseInfo = caseInfoService.findCaseInfo(vo.getCaseNumber());
        if (Objects.isNull(caseInfo)) {
            throw new CjjClientException(500, "数据异常,推荐客户号" + vo.getCaseNumber() + "没有入催");
        }

        // 记录推荐动作流水
        RecommendActionRecord record = new RecommendActionRecord();
        record.setUserId(userModel.getUserId());
        record.setCusUid(caseInfo.getUid());
        record.setCaseNumber(caseInfo.getCaseNumber());
        //record.setContId();
        record.setRuleCode(vo.getRuleCode());
        record.setAction(Objects.equals(Boolean.TRUE, request.getNextFlag()) ? RecommendActionEnum.GET_NEXT.name() : RecommendActionEnum.GET.name());
        Date now = new Date();
        record.setStartTime(now);
        record.setEndTime(now);
        record.setDuration(0);
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        recommendActionRecordRepository.save(record);

        // 组装出参
        // 查询此用户是否对案件点过赞
        RecommendCaseInfoResponse response = new RecommendCaseInfoResponse();
        response.setCaseNumber(caseInfo.getCaseNumber());
        response.setLikeStatus(this.latestLikeStatus(caseInfo.getCaseNumber(), userModel.getUserId()) ? 1 : 0);
        return CaseRecommendBaseResponse.ok(response);
    }

    private boolean isOnTime() {
        Map<String, String> config = configs.getAresRecommendDurationConfig();
        String start = config.get("start");
        String end = config.get("end");
        String today = DateUtils.convert2Str(new Date(), DateUtils.YMD2);
        Date startTime = DateUtils.parseDateTime(today + " " + start, DateUtils.YMDHM);
        Date endTime = DateUtils.parseDateTime(today + " " + end, DateUtils.YMDHM);
        if (Objects.isNull(startTime) || Objects.isNull(endTime)) {
            throw new CjjClientException(500, "时间窗口配置错误");
        }
        Date now = new Date();
        return now.getTime() >= startTime.getTime() && now.getTime() <= endTime.getTime();
    }

    private RecommendFeignPollCaseVO getRecommendByCE(Long userId) {
        return collectionEngineFeignClient.getRecommend(userId);
    }

    public void dealCaseLike(RecommendCaseLikeRequest request, UserModel userModel) {
        // 查询CE案件池信息
        RecommendFeignCaseInfoVO vo = collectionEngineFeignClient.queryCaseInfo(request.getCaseNumber());
        if (Objects.isNull(vo)) {
            throw new CjjClientException(500, "数据不存在");
        }
        // 查询最新的点赞记录
        RecommendActionRecord recommendActionRecord = this.queryLatestLikeRecord(request.getCaseNumber(), userModel.getUserId());
        // 幂等判断
        if (Objects.nonNull(recommendActionRecord)) {
            // 如果最新点赞记录为:点赞 && 请求也为点赞，不做任何操作
            if (Objects.equals(recommendActionRecord.getAction(), RecommendActionEnum.LIKE.name()) && request.getType() == 1) {
                return;
            }
            // 如果最新点赞记录为:取消点赞 && 请求也为取消点赞，不做任何操作
            if (Objects.equals(recommendActionRecord.getAction(), RecommendActionEnum.CANCEL_LIKE.name()) && request.getType() == 0) {
                return;
            }
        }

        // 记录点赞流水
        // 查询客户号
        CaseInfo caseInfo = caseInfoService.findCaseInfo(vo.getCaseNumber());
        if (Objects.isNull(caseInfo)) {
            throw new CjjClientException(500, "数据异常,推荐客户号" + vo.getCaseNumber() + "没有入催");
        }
        RecommendActionRecord actionRecord = new RecommendActionRecord();
        actionRecord.setUserId(userModel.getUserId());
        actionRecord.setCusUid(caseInfo.getUid());
        actionRecord.setCaseNumber(caseInfo.getCaseNumber());
        //record.setContId();
        actionRecord.setRuleCode(vo.getRuleCode());
        actionRecord.setAction(Objects.equals(request.getType(), 1) ? RecommendActionEnum.LIKE.name() : RecommendActionEnum.CANCEL_LIKE.name());
        Date now = new Date();
        actionRecord.setStartTime(now);
        actionRecord.setEndTime(now);
        actionRecord.setDuration(0);
        actionRecord.setCreatedAt(now);
        actionRecord.setUpdatedAt(now);
        recommendActionRecordRepository.save(actionRecord);
    }


    @Transactional(rollbackFor = Exception.class)
    public CaseRecommendBaseResponse dealCaseSave(RecommendCaseSaveRequest request, UserModel userModel) {
        // 查询案件是否已经分配
        CaseInfo caseInfo = caseInfoService.findCaseInfo(request.getCaseNumber());
        if (Objects.isNull(caseInfo)) {
            return CaseRecommendBaseResponse.error(201, "案件不存在");
        }
        if("YES".equals(caseInfo.getStopCollectionStatus())){
            return CaseRecommendBaseResponse.error(204, "案件状态因停催等其他原因发生转变，无法收藏或下P，请处理一下个案件！");
        }
        // 查询CE案件池信息
        RecommendFeignCaseInfoVO vo = collectionEngineFeignClient.queryCaseInfo(request.getCaseNumber());
        if (Objects.isNull(vo)) {
            throw new CjjClientException(500, "数据不存在");
        }
        if(!userModel.getUserId().equals(vo.getRecentCollectorId())){
            return CaseRecommendBaseResponse.error(204, "案件状态因停催等其他原因发生转变，无法收藏或下P，请处理一下个案件！");
        }
        // 判断案件在案件池状态
        if (Objects.equals(vo.getCaseStatus(), RecommendCaseStatusEnum.PROCESSED.name())) {
            // 判断案件是否重复收藏
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(vo.getCaseNumber());
            if (Objects.nonNull(caseInfoRecord)) {
                if (Objects.equals(userModel.getUserId(), caseInfoRecord.getCurrentCollectorId())) {
                    return CaseRecommendBaseResponse.error(10006, "该案件已在本人名下，无需收藏！");
                } else {
                    return CaseRecommendBaseResponse.error(10006, "该案件已在他人名下，无法收藏！");
                }
            }
        }
        if (!Objects.equals(caseInfo.getAllocatedStatus(), AllocatedStatus.TO_BE_DISTRIBUTED)) {
            CaseInfoRecord caseInfoRecord = caseInfoRecordRepository.queryByCaseNumber(caseInfo.getCaseNumber());
            if (Objects.isNull(caseInfoRecord)) {
                return CaseRecommendBaseResponse.error(10005, "案件状态异常");
            }
            if (Objects.equals(caseInfoRecord.getCurrentCollectorId(), userModel.getUserId())) {
                return CaseRecommendBaseResponse.error(202, "该案件已在本人名下，无需收藏！");
            } else {
                return CaseRecommendBaseResponse.error(202, "该案件已在他人名下，无法收藏！");
            }
        }
        RuleCode ruleCode = ruleCodeService.queryByCode(caseInfo.getRuleCode());
        RecommendDistributeParamBO recommendDistributeParamBO = JSON.parseObject(ruleCode.getCodeDistributeParam(), RecommendDistributeParamBO.class);
        // 判断这个人今天是否达到收藏上限
        BooleanBuilder caseInfoRecordBuilder = new BooleanBuilder();
        caseInfoRecordBuilder.and(QCaseInfoRecord.caseInfoRecord.currentCollectorId.eq(userModel.getUserId()))
                .and(QCaseInfoRecord.caseInfoRecord.ruleCode.eq(caseInfo.getRuleCode()))
                .and(QCaseInfoRecord.caseInfoRecord.distributeTime.after(DateUtils.currentDay()))
                .and(QCaseInfoRecord.caseInfoRecord.source.eq(CaseInfoRecordSourceEnum.RECOMMEND.name()));
        long count = caseInfoRecordRepository.count(caseInfoRecordBuilder);
        if (Objects.nonNull(recommendDistributeParamBO.getSaveLimit()) && count >= recommendDistributeParamBO.getSaveLimit()) {
            return CaseRecommendBaseResponse.error(203, "已达该规则码收藏上限，无法收藏！");
        }

        User user = userService.findById(userModel.getUserId());
        CaseTurnRecordBO caseTurnRecordBO = new CaseTurnRecordBO();
        caseTurnRecordBO.setTurnTypeIn(TurnType.MANUAL_CLAIM);
        caseTurnRecordBO.setTurnGoal(TurnGoal.SHIFT_TO);
        caseTurnRecordBO.setTurnProperty(TurnProperty.MAJOR);
        caseTurnRecordBO.setTurnTypeOut(TurnType.POOLMODE_OUT);
        // 计算到期时间
        if (Objects.nonNull(recommendDistributeParamBO.getSaveDays())) {
            Integer saveDays = recommendDistributeParamBO.getSaveDays();
            Date expireDate = DateUtils.addDays(DateUtils.currentDay(), saveDays == 0 ? saveDays : saveDays - 1);
            caseTurnRecordBO.setCaseExpireDate(expireDate);
        }

        String lockKey = "ares:recommendSaveCase:" + caseInfo.getCaseNumber();
        distributedLock.lock(lockKey);
        try {
            // 分配案件
            caseInfoService.allotCaseToUser(user, caseInfo, caseTurnRecordBO, userModel, CaseInfoRecordSourceEnum.RECOMMEND);

            // 记录动作流水
            RecommendActionRecord actionRecord = new RecommendActionRecord();
            actionRecord.setUserId(userModel.getUserId());
            actionRecord.setCusUid(caseInfo.getUid());
            actionRecord.setCaseNumber(caseInfo.getCaseNumber());
            //record.setContId();
            actionRecord.setRuleCode(caseInfo.getRuleCode());
            actionRecord.setAction(RecommendActionEnum.SAVE.name());
            Date now = new Date();
            actionRecord.setStartTime(now);
            actionRecord.setEndTime(now);
            actionRecord.setDuration(0);
            actionRecord.setCreatedAt(now);
            actionRecord.setUpdatedAt(now);
            recommendActionRecordRepository.save(actionRecord);
            this.dealRecommendProcessed(userModel.getUserId(), request.getCaseNumber(),
                    vo, RecommendCaseScene.COLLECTION);
            log.info("用户userId={}成功分配推荐案件caseNumber={}", userModel.getUserId(), request.getCaseNumber());
        } catch (Exception e) {
            if (e instanceof CjjClientException) {
                throw e;
            } else {
                log.error("智能推荐收藏案件caseNumber={}分配异常", request.getCaseNumber(), e);
                throw new CjjClientException(500, "系统异常");
            }
        } finally {
            distributedLock.unlock(lockKey);
        }
        return CaseRecommendBaseResponse.ok();
    }

    public void dealRecommendProcessed(Long userId,
                                       String caseNumber,
                                       RecommendFeignCaseInfoVO vo,
                                       RecommendCaseScene recommendCaseScene) {
        if (Objects.equals(vo.getCaseStatus(), RecommendCaseStatusEnum.PAID_OFF.name())) {
            return;
        }
        // 更新案件推荐状态
        RecommendUpdateCaseInfoRequest updateRequest = new RecommendUpdateCaseInfoRequest();
        updateRequest.setCaseNumber(caseNumber);
        updateRequest.setCaseStatus(RecommendCaseStatusEnum.PROCESSED.name());
        updateRequest.setScene(recommendCaseScene.name());
        updateRequest.setRecentCollectorId(userId);
        String result = collectionEngineFeignClient.updateCase(updateRequest);
        JSONObject jsonObject = JSON.parseObject(result, JSONObject.class);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, HttpStatus.OK.value())) {
            log.error("智能推荐-调用CE更新案件状态异常,caseNumber={},错误原因={}", caseNumber, jsonObject.getString("message"));
            throw new CjjClientException(code, jsonObject.getString("message"));
        }
    }


    /**
     * 查询用户对案件的最新点赞状态
     *
     * @param caseNumber 案件号
     * @param userId     用户id`
     * @return true = 点赞 ，false=未点赞(先点赞后取消也相当于未点赞)
     */
    public boolean latestLikeStatus(String caseNumber, Long userId) {
        RecommendActionRecord recommendActionRecord = this.queryLatestLikeRecord(caseNumber, userId);
        if (Objects.isNull(recommendActionRecord)) {
            return false;
        }
        // 取最新一条点赞/取消点赞记录,对应其点赞状态
        return Objects.equals(recommendActionRecord.getAction(), RecommendActionEnum.LIKE.name());
    }

    /**
     * 查询用户对案件最新的点赞操作流水
     *
     * @param caseNumber 案件号
     * @param userId     用户id
     * @return 点赞记录
     */
    private RecommendActionRecord queryLatestLikeRecord(String caseNumber, Long userId) {
        BooleanBuilder query = new BooleanBuilder();
        query.and(QRecommendActionRecord.recommendActionRecord.caseNumber.eq(caseNumber))
                .and(QRecommendActionRecord.recommendActionRecord.userId.eq(userId))
                .and(QRecommendActionRecord.recommendActionRecord.action.in(RecommendActionEnum.LIKE.name(), RecommendActionEnum.CANCEL_LIKE.name()));
        PageRequest page = PageRequest.of(0, 1, Sort.by(new Sort.Order(Sort.Direction.DESC, "id")));
        Iterable<RecommendActionRecord> recordIterable = recommendActionRecordRepository.findAll(query, page);
        if(IterUtil.isEmpty(recordIterable)){
            return null;
        }
        if (!recordIterable.iterator().hasNext()) {
            return null;
        }
        return recordIterable.iterator().next();
    }

    public CaseRecommendBaseResponse releaseCaseRecommend(RecommendCaseReleaseRequest request, UserModel userModel) {
        // 查询CE案件池信息
        RecommendFeignCaseInfoVO vo = collectionEngineFeignClient.queryCaseInfo(request.getCaseNumber());
        if (Objects.isNull(vo)) {
            throw new CjjClientException(500, "数据不存在");
        }
        if(!userModel.getUserId().equals(vo.getRecentCollectorId())){
            return CaseRecommendBaseResponse.ok();
        }
        // 如果不为处理中状态直接返回成功
        if (!Objects.equals(vo.getCaseStatus(), RecommendCaseStatusEnum.PROCESSING.name())) {
            return CaseRecommendBaseResponse.ok();
        }
        // 更新案件状态
        RecommendUpdateCaseInfoRequest updateRequest = new RecommendUpdateCaseInfoRequest();
        updateRequest.setCaseNumber(request.getCaseNumber());
        updateRequest.setCaseStatus(RecommendCaseStatusEnum.PENDING.name());
        updateRequest.setRecentCollectorId(userModel.getUserId());
        String result = collectionEngineFeignClient.updateCase(updateRequest);
        JSONObject jsonObject = JSON.parseObject(result, JSONObject.class);
        Integer code = jsonObject.getInteger("code");
        if (!Objects.equals(code, HttpStatus.OK.value())) {
            throw new CjjClientException(code, jsonObject.getString("message"));
        }
        log.info("用户userId={}触发退出类型的事件,将案件caseNumber={}的推荐状态更新为待处理", userModel.getUserId(), request.getCaseNumber());
        return CaseRecommendBaseResponse.ok();
    }

    public void saveAction(RecommendActionRequest request, UserModel userModel) {
        CaseInfo caseInfo = caseInfoService.findCaseInfo(request.getCaseNumber());
        if (Objects.isNull(caseInfo)) {
            throw new CjjClientException(500, "案件不存在");
        }
        // 记录动作流水
        RecommendActionRecord actionRecord = new RecommendActionRecord();
        actionRecord.setUserId(userModel.getUserId());
        actionRecord.setCusUid(caseInfo.getUid());
        actionRecord.setCaseNumber(caseInfo.getCaseNumber());
        //record.setContId();
        actionRecord.setRuleCode(caseInfo.getRuleCode());
        actionRecord.setAction(request.getAction());
        actionRecord.setStartTime(DateUtils.parseDateTime(request.getStartTime(), DateUtils.YMDHMS2));
        if (StringUtils.isNotBlank(request.getEndTime())) {
            actionRecord.setEndTime(DateUtils.parseDateTime(request.getEndTime(), DateUtils.YMDHMS2));
            actionRecord.setDuration((int) ((actionRecord.getEndTime().getTime() - actionRecord.getStartTime().getTime()) / 1000));
        }
        // 不填默认事件发生时间
        else {
            actionRecord.setEndTime(DateUtils.parseDateTime(request.getStartTime(), DateUtils.YMDHMS2));
            actionRecord.setDuration(0);
        }
        Date now = new Date();
        actionRecord.setCreatedAt(now);
        actionRecord.setUpdatedAt(now);
        recommendActionRecordRepository.save(actionRecord);
    }

    /**
     * 尝试更新推荐案件为已还清
     *
     * @param caseInfo caseInfo
     */
    public void tryUpdateRecommendCasePaidOff(CaseInfo caseInfo) {
        if (switchConfigs.getAresRecommendCaseSwitch() == 0) {
            logger.info("aresRecommendCaseSwitch close,caseNumber:{}", caseInfo.getCaseNumber());
            return;
        }
        try {
            this.updateCaseRecommendCasePaidOff(caseInfo);
        } catch (Exception e) {
            logger.error("error,uid:{}", caseInfo.getUid(), e);
        }
    }

    /**
     * 更新推荐案件为已还清
     *
     * @param caseInfo caseInfo
     */
    public void updateCaseRecommendCasePaidOff(CaseInfo caseInfo) {
        String uid = caseInfo.getUid();
        String caseNumber = caseInfo.getCaseNumber();
        String collectionStatus = caseInfo.getCollectionStatus();
        if (!CollectionStatus.IN.getDesc().equals(collectionStatus)) {
            logger.info("collectionStatus mismatch,uid:{}", uid);
            return;
        }
        if (!this.isPaidOff(uid)) {
            return;
        }
        RecommendUpdateCaseInfoRequest updateRequest = new RecommendUpdateCaseInfoRequest();
        updateRequest.setCaseNumber(caseNumber);
        updateRequest.setCaseStatus(RecommendCaseStatusEnum.PAID_OFF.name());
        updateRequest.setScene(RecommendCaseScene.PAID_OFF.name());
        String result = collectionEngineFeignClient.updateCase(updateRequest);
        logger.info("updateCase,uid:{},result:{}", uid, result);
    }

    /**
     * 是否已还清
     *
     * @param uid uid
     * @return boolean true 是 false 否
     */
    public boolean isPaidOff(String uid) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange("L");
        tnqBillReqFeign.setLendStatus(Collections.singletonList("EXCEED"));
        TnqBillRespFeignV2 tnqBillRespFeignV2 = tnqBillClientV2.tnqBillV2(tnqBillReqFeign);
        if (tnqBillRespFeignV2 == null) {
            logger.info("tnqBillRespFeignV2 is null,uid:{}", uid);
            return false;
        }
        return CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList());
    }

}
