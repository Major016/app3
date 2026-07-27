package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.Operation;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.model.ReviewCallModel;
import cn.fintecher.fplms.service.model.request.CaseApplyRecordCommonRequest;
import cn.fintecher.fplms.service.model.response.CaseApplyHistoryResponse;
import cn.fintecher.fplms.service.model.response.LightChannelResponse;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.PlaceholderResolver;
import com.google.common.collect.Lists;
import com.querydsl.core.BooleanBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.IterableUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * @Description 轻渠道业务处理
 * @Date 2020/11/20 14:15
 **/
@Slf4j
@Service
public class LightChannelServcie {

    @Autowired
    private LightChannelRepository lightChannelRepository;

    @Autowired
    private CaseApplyRecordService caseApplyRecordService;

    @Autowired
    private QueueSignHistoryRepository queueSignHistoryRepository;

    @Autowired
    private ChannelModifyLogRepository channelModifyLogRepository;

    private final SmsSendService smsSendService;
    private final CaseInfoRepository caseInfoRepository;
    private final PlaceholderResolver placeholderResolver;
    private final SmsTemplateRepository smsTemplateRepository;
    private final ChannelSettingRepository channelSettingRepository;

    public LightChannelServcie(SmsSendService smsSendService
            , CaseInfoRepository caseInfoRepository
            , PlaceholderResolver placeholderResolver
            , ChannelSettingRepository channelSettingRepository
            , SmsTemplateRepository smsTemplateRepository) {
        this.smsSendService = smsSendService;
        this.caseInfoRepository = caseInfoRepository;
        this.placeholderResolver = placeholderResolver;
        this.smsTemplateRepository = smsTemplateRepository;
        this.channelSettingRepository = channelSettingRepository;
    }

    /**
     * @Description 添加渠道历史
     * @Date 2020/12/3 14:16
     **/
    private Long createChannelLog(UserModel userModel, Operation operation, LightChannel lightChannel) {
        ChannelModifyLog channelModifyLog = new ChannelModifyLog();
        channelModifyLog.setCreateName(userModel.getRealName());
        channelModifyLog.setTimeCreated(new Date());
        channelModifyLog.setQueueId(lightChannel.getId());
        channelModifyLog.setOperation(operation);
        LightChannelHistory lightChannelHistory = new LightChannelHistory();
        if (Objects.equals(operation, Operation.UPDATE)) {
            lightChannelHistory.setChannelStatus(ApplyStatus.PENDING);
        }
        BeanUtils.copyProperties(lightChannel, lightChannelHistory, "channelSettingSet", "id");
        Set<ChannelSetting> channelSettingSet = lightChannel.getChannelSettingSet();
        Set<ChannelSetHistory> channelSettingHis = new HashSet<>();
        if (!channelSettingSet.isEmpty()) {
            for (ChannelSetting channelSetting : channelSettingSet) {
                ChannelSetHistory channelSettingHistory = new ChannelSetHistory();
                BeanUtils.copyProperties(channelSetting, channelSettingHistory, "channelId");
                channelSettingHistory.setCreateName(userModel.getRealName());
                channelSettingHistory.setTimeCreated(new Date());
                channelSettingHistory.setId(null);
                channelSettingHis.add(channelSettingHistory);
            }
        }
        lightChannelHistory.setId(null);
        lightChannelHistory.setChannelSetHistory(channelSettingHis);
        channelModifyLog.setLightChannelHistory(lightChannelHistory);
        ChannelModifyLog save = channelModifyLogRepository.save(channelModifyLog);
        return save.getId();
    }

    /**
     * @Description 新增操作
     * @Date 2020/11/20 14:19
     **/
    @Transactional
    public void add(LightChannel lightChannel, UserModel userModel) {
        if (lightChannelRepository.existsByQueueCode(lightChannel.getQueueCode())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "queue.code.is.exists");
        }
        if (lightChannelRepository.existsByQueueName(lightChannel.getQueueName())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "queue.name.is.exists");
        }
        lightChannel.setCreateName(userModel.getRealName());
        lightChannel.setTimeCreated(new Date());
        lightChannel.setAgentCode(userModel.getUserCode());
        LightChannel saveChannel = lightChannelRepository.save(lightChannel);
        createChannelLog(userModel, Operation.ADD, saveChannel);

    }

    /**
     * @Description 审批后处理业务数据
     * @Date 2020/11/19 17:43
     **/
    @Transactional
    public void reviewCall(ReviewCallModel reviewCallModel, UserModel userModel) {
        ChannelModifyLog channelModifyLog = channelModifyLogRepository.getOne(reviewCallModel.getQueueId());
        LightChannel lightChannel = lightChannelRepository.getOne(channelModifyLog.getQueueId());
        LightChannelHistory lightChannelHistory = channelModifyLog.getLightChannelHistory();
        if (Objects.equals(reviewCallModel.getApplyStatus(), ApplyStatus.PASS)) {
            BeanUtils.copyProperties(lightChannelHistory, lightChannel, "id", "timeCreated", "createName", "updateName", "timeModified");
            lightChannel.setStatus(lightChannelHistory.getStatus());
            Set<ChannelSetHistory> channelSettingHis = channelModifyLog.getLightChannelHistory().getChannelSetHistory();
            Set<ChannelSetting> channelSettingSet = new HashSet<>();
            if (!channelSettingHis.isEmpty()) {
                for (ChannelSetHistory channelSetHistory : channelSettingHis) {
                    ChannelSetting channelSetting1 = new ChannelSetting();
                    BeanUtils.copyProperties(channelSetHistory, channelSetting1, "id", "timeCreated", "createName", "updateName", "timeModified", "channelId");
                    channelSettingSet.add(channelSetting1);
                }
            }
            lightChannel.setChannelSettingSet(channelSettingSet);
        }
        lightChannel.setChannelStatus(reviewCallModel.getApplyStatus());
        lightChannel.setReviewer(reviewCallModel.getReviewer());
        lightChannel.setReviewerDate(new Date());
        lightChannelHistory.setChannelStatus(reviewCallModel.getApplyStatus());
        lightChannelHistory.setReviewer(reviewCallModel.getReviewer());
        lightChannelHistory.setReviewerDate(new Date());
        channelModifyLogRepository.save(channelModifyLog);
        lightChannelRepository.save(lightChannel);

//        审批完轻渠道的申请信息之后, 需要进行对该渠道中所选电话等级的电话进行短信的发送。
        if (Objects.equals(reviewCallModel.getApplyStatus(), ApplyStatus.PASS)) {
            Iterable<CaseInfo> caseInfoRepositoryAll = caseInfoRepository.findAll(QCaseInfo.caseInfo.ruleCode.eq(lightChannel.getQueueCode()));
            while (caseInfoRepositoryAll.iterator().hasNext()) {
//                Set<PersonalContact> personalContacts = caseInfoRepositoryAll.iterator().next().getPersonal().getPersonalContacts();
//                for (PersonalContact personalContact : personalContacts) {
//                    Optional<ChannelSetting> channelSettingRepositoryOne = channelSettingRepository.findOne(QChannelSetting.channelSetting.channelId.eq(lightChannel.getId()));
//                    ChannelSetting channelSetting = channelSettingRepositoryOne.orElse(new ChannelSetting());
////                    短信停催不发
//                    if (Objects.equals(personalContact.getPauseSms(), CommonFlag.NO) && Objects.equals(personalContact.getPhoneRank().getValue(), channelSetting.getPriority())) {
//                        log.info("案件:{},联系人:{},电话等级:{},电话:{},使用短信模板编号:{}"
//                                , caseInfoRepositoryAll.iterator().next().getCaseNumber()
//                                , personalContact.getContName()
//                                , personalContact.getPhoneRank()
//                                , personalContact.getPhone()
//                                , channelSetting.getSmsTemplateId());
//                        Optional<SmsTemplate> smsTemplateRepositoryOne = smsTemplateRepository.findOne(QSmsTemplate.smsTemplate.id.eq(Long.parseLong(channelSetting.getSmsTemplateId())));
//                        SmsTemplate smsTemplate = smsTemplateRepositoryOne.orElse(new SmsTemplate());
//
//                        SmsTemplateRequest smsTemplateRequest = new SmsTemplateRequest();
//                        smsTemplateRequest.setCaseNumber(caseInfoRepositoryAll.iterator().next().getCaseNumber());
//                        smsTemplateRequest.setRelationName(personalContact.getContName());
//                        smsTemplateRequest.setRelationPhone(personalContact.getPhone());
//                        smsTemplateRequest.setSmsTemplateId(smsTemplate.getId());
//                        smsTemplateRequest.setTemplateName(smsTemplate.getTemplateName());
//                        smsTemplateRequest.setTemplateContent(smsTemplate.getTemplateContent());
////                        组装发送催收短信的报文
//                        Map<String, Object> stringObjectMap = smsSendService.buildMessageContent(smsTemplateRequest, userModel);
//                        /* 发送短信的2中方式
//                        String resolve = placeholderResolver.resolve(smsTemplate.getTemplateContent(), "", "");
//                        Result result = smsSendService.sendMessage(resolve, personalContact.getPhone(), channelSetting.getSmsTemplateId());
//                        */
//                        Result result = smsSendService.sendMessage(stringObjectMap, personalContact.getPhone(), channelSetting.getSmsTemplateId());
//                        log.info("result:{}", result);
//                    }
//                }
            }
        }
    }

    /**
     * @Description 修改操作
     * @Date 2020/11/20 14:19
     **/
    @Transactional
    public void update(LightChannel lightChannelRequest, UserModel userModel) {
        if (lightChannelRepository.countByQueueCode(lightChannelRequest.getQueueCode(), lightChannelRequest.getId()) > 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "queue.code.is.exists");
        }
        LightChannel channel = lightChannelRepository.findById(lightChannelRequest.getId()).orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "Uid为空"));
        //添加历史注记
        QueueSignHistory queueSignHistory = new QueueSignHistory();
        queueSignHistory.setCreateName(userModel.getRealName());
        queueSignHistory.setTimeCreated(new Date());
        queueSignHistory.setQueueId(channel.getId());
        queueSignHistory.setSignContent(channel.getRemark());
        queueSignHistoryRepository.save(queueSignHistory);

        channel.setUpdateName(userModel.getRealName());
        channel.setTimeModified(new Date());
        channel.setAgentCode(userModel.getUserCode());
        channel.setChannelStatus(ApplyStatus.PENDING);
        lightChannelRepository.save(channel);

        lightChannelRequest.setAgentCode(userModel.getHandCode());
        lightChannelRequest.setId(channel.getId());
        Long channelLogId = createChannelLog(userModel, Operation.UPDATE, lightChannelRequest);
        CaseApplyRecordCommonRequest caseApplyRecordCommonRequest = new CaseApplyRecordCommonRequest();
//        caseApplyRecordCommonRequest.setApplyCategory(ApplyCategory.CHANNEL_QUEUE);
        caseApplyRecordCommonRequest.setApplyCategoryType("3");
        caseApplyRecordCommonRequest.setCaseIds(Collections.singletonList(channelLogId));
        caseApplyRecordCommonRequest.setApplyDescription(lightChannelRequest.getRemark());
        caseApplyRecordCommonRequest.setRelationId(lightChannelRequest.getQueueCode());
        caseApplyRecordService.createApproval(caseApplyRecordCommonRequest, userModel);
    }

    /**
     * @Description
     * @Date 2020/11/20 14:50
     **/
    public LightChannelResponse view(Long id) {
        Optional<LightChannel> lightChannelOptional = lightChannelRepository.findById(id);
        LightChannel lightChannel = lightChannelOptional.get();
        LightChannelResponse lightChannelResponse = new LightChannelResponse();
        BeanUtils.copyProperties(lightChannel, lightChannelResponse);
        lightChannelResponse.setQueueSignHistoryList(Lists.newArrayList(queueSignHistoryRepository.findAll(QQueueSignHistory.queueSignHistory.queueId.eq(id))));
        return lightChannelResponse;
    }

    /**
     * @Description 根据id修改渠道状态
     * @Date 2020/11/20 14:53
     **/
    public void updateStatus(Long id) {
        Optional<LightChannel> lightChannelOptional = Optional.of(lightChannelRepository.findById(id)
                .orElseThrow(() -> new CjjClientException(ErrorResponseConstant.COMMON_CODE, "轻渠道不存在")));
        LightChannel lightChannel = lightChannelOptional.get();
        if ("ENABLED".equals(lightChannel.getStatus().name())) {
            lightChannel.setStatus(CommonState.DISABLED);
        } else {
            lightChannel.setStatus(CommonState.ENABLED);
        }
        lightChannelRepository.save(lightChannel);
    }

    public Page<LightChannel> getAll(BooleanBuilder booleanBuilder, Pageable pageable) {
        return lightChannelRepository.findAll(booleanBuilder, pageable);
    }

    public List<ChannelModifyLog> getAllChannelHistory(Long queueId) {
        return IterableUtils.toList(channelModifyLogRepository.findAll(QChannelModifyLog.channelModifyLog.queueId.eq(queueId)));
    }

    public List<CaseApplyHistoryResponse> applyRecord(Long applyId, UserModel userModel) {
//        return caseApplyRecordService.recordHistory(applyId, userModel, ApplyCategory.CHANNEL_QUEUE);
        return null;
    }

    public LightChannelResponse viewBusinessMessage(Long applyId) {
        ChannelModifyLog channelModifyLog = channelModifyLogRepository.getOne(applyId);
        LightChannelHistory lightChannelHistory = channelModifyLog.getLightChannelHistory();
        LightChannelResponse lightChannelResponse = new LightChannelResponse();
        BeanUtils.copyProperties(lightChannelHistory, lightChannelResponse);
        Set<ChannelSetHistory> channelSetHistoryList = lightChannelHistory.getChannelSetHistory();
        if (!channelSetHistoryList.isEmpty()) {
            Set<ChannelSetting> channelSettingSet = new HashSet<>();
            for (ChannelSetHistory channelSetHistory : channelSetHistoryList) {
                ChannelSetting channelSetting = new ChannelSetting();
                BeanUtils.copyProperties(channelSetHistory, channelSetting);
                channelSettingSet.add(channelSetting);
            }
            lightChannelResponse.setChannelSettingSet(channelSettingSet);
        }
        lightChannelResponse.setQueueSignHistoryList(Lists.newArrayList(queueSignHistoryRepository.findAll(QQueueSignHistory.queueSignHistory.queueId.eq(channelModifyLog.getQueueId()))));
        return lightChannelResponse;
    }
}
