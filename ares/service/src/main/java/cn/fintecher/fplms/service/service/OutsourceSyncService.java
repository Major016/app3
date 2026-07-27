package cn.fintecher.fplms.service.service;

import cn.caijiajia.collectionchannel.dto.resp.caseInfo.OutsourceFtpOrderInfoResp;
import cn.caijiajia.collectionchannel.dto.resp.caseInfo.PlcOutsourceCustomerInfoResp;
import cn.caijiajia.collectionchannel.feignclient.CollectionChannelFeignClient;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.OutSourceFileStatus;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.model.FMQRequest;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.*;
import cn.fintecher.fplms.service.executors.OutsourceFileExecutor;
import cn.fintecher.fplms.service.feign.CollectionFeignClient;
import cn.fintecher.fplms.service.model.request.*;
import cn.fintecher.fplms.service.repository.*;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.IterableUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Auther: xiaqun
 * @Description: 外包数据同步业务处理逻辑
 * @Date: 14:34 2020/12/27
 */

@Service("outsourceSyncService")
public class OutsourceSyncService {
    private static final Logger logger = LoggerFactory.getLogger(OutsourceSyncService.class);

    @Autowired
    private PersonalContactRepository personalContactRepository;

    @Autowired
    private QueueRepository queueRepository;

    @Autowired
    private LoanInfoRepository loanInfoRepository;

    @Autowired
    private OutsourceFileExecutor outsourceFileExecutor;
    @Autowired
    private PlcOutSourceFtpCustomerInfoRepository plcOutSourceFtpCustomerInfoRepository;
    @Autowired
    private PlcOutSourceFtpOrderInfoRepository plcOutSourceFtpOrderInfoRepository;
    @Autowired
    private CollectionFeignClient collectionFeignClient;
    @Resource(name = "outSourceTaskExecutor")
    private ThreadPoolTaskExecutor outSourceTaskExecutor;

    //外包数据删除消息主题
    private static final String DATA_DELETE_TOPIC = "outsource_delete";

    //外包同步催记信息消息主题
    private static final String RECORD_SYNC_TOPIC = "record_to_outsource";

    //外包同步联系人信息主题
    private static final String CONTACT_SYNC_TOPIC = "contact_to_outsource";

    //外包同步地址信息主题
    private static final String ADDRESS_SYNC_TOPIC = "address_to_outsource";

    //外包同步代码参数消息主题
    private static final String CODE_CONFIG_SYNC_TOPIC = "code_config_sync_topic";

    //外包同步外包公司消息主题
    private static final String ORG_OUT_COMPONY_SYNC_TOPIC = "org_out_compony_sync_topic";

    private static final String DO_CASE_UPDATE_TO_OUT_TOPIC = "do_case_update_to_out";

    //同步剔除案件池到外包平台主题
    private static final String ELIMINATE_RECORD_TO_OUT_SOURCE = "eliminate_record_to_out_source";

    @Autowired
    private OutSourceBatchRecordRepository batchRecordRepository;
    @Autowired
    private PlcCustSnapshotTagsRepository plcCustSnapshotTagsRepository;
    @Autowired
    private CollectionChannelFeignClient collectionChannelFeignClient;

    @Async
    public void eliminateRecordToOut(List<RecordDetailSearch> recordDetailSearchList){
        logger.info("同步剔除案件池到外包平台，请求参数:[{}]", recordDetailSearchList);
        if (recordDetailSearchList != null) {
            FMQRequest request = generateCommonRequest(recordDetailSearchList, ELIMINATE_RECORD_TO_OUT_SOURCE);
        }
    }

    /**
     * 同步外包公司到外包平台机构树下
     *
     * @param outCompanySyncRequest
     */
    @Async
    public void outCompanyToOrg(OutCompanySyncRequest outCompanySyncRequest) {
        logger.info("同步外包公司到外包平台机构树，请求参数:[{}]", outCompanySyncRequest);
        if (Objects.nonNull(outCompanySyncRequest)) {
            FMQRequest request = generateCommonRequest(outCompanySyncRequest, ORG_OUT_COMPONY_SYNC_TOPIC);
        }
    }

    /**
     * 向外包系统同步数据，供策略引擎处理完毕后调用
     */
    public void dataToOutsource() {
        logger.debug("查询所有需要外包的数据,{}", ZwDateUtil.getDateTime());

        //查询所有启用的外包队列
        Iterable<RuleCode> queueIterable = queueRepository.findAll(QRuleCode.ruleCode1.status.eq(CommonState.ENABLED).and(QRuleCode.ruleCode1.ruleCategory.eq(RuleCategory.OUTER)));
        List<RuleCode> ruleCodes = IterableUtils.toList(queueIterable);
        if (ruleCodes.isEmpty()) {
            logger.debug("没有查询到生效的外包队列信息");
        } else {
            List<String> queueCodes = new ArrayList<>();
            ruleCodes.forEach(e -> queueCodes.add(e.getRuleCode()));
        }
    }

    /**
     * 向外包系统同步需要删除的账户信息，供策略引擎处理完毕后调用
     *
     * @param caseNumbers 账户号集合
     */
    @Async
    public void dataDelete(List<String> caseNumbers) {
        if (Objects.nonNull(caseNumbers) && !caseNumbers.isEmpty()) {
            FMQRequest request = generateCommonRequest(caseNumbers, DATA_DELETE_TOPIC);
        }
    }

    /**
     * 向外包同步催记信息
     *
     * @param caseFollowupRecord 催记对象
     */
    @Async
    public void recordToOutsource(CaseFollowupRecord caseFollowupRecord) {
        if (Objects.nonNull(caseFollowupRecord)) {
            FMQRequest request = generateCommonRequest(caseFollowupRecord, RECORD_SYNC_TOPIC);
        }
    }

    /**
     * 向外包同步联系人信息
     *
     * @param personalContactSyncRequest 同步请求参数
     */
    @Async
    public void contactToOutsource(PersonalContactSyncRequest personalContactSyncRequest) {
        if (Objects.nonNull(personalContactSyncRequest)) {
            FMQRequest request = generateCommonRequest(personalContactSyncRequest, CONTACT_SYNC_TOPIC);
        }
    }

    public void caseUpdateToOut(List<CaseInfo> caseInfoList) {
        List<String> caseNumberList = caseInfoList.stream().map(e -> e.getCaseNumber()).distinct().collect(Collectors.toList());
        Iterable<LoanInfo> loanInfos = loanInfoRepository.findAll(QLoanInfo.loanInfo.accountNo.in(caseNumberList));
        CaseUpdateSyncRequest caseUpdateSyncRequest = new CaseUpdateSyncRequest();
        caseUpdateSyncRequest.setCaseInfoList(caseInfoList);
        caseUpdateSyncRequest.setLoanInfoList(IterableUtils.toList(loanInfos));
        if (Objects.nonNull(caseUpdateSyncRequest)) {
            FMQRequest request = generateCommonRequest(caseUpdateSyncRequest, DO_CASE_UPDATE_TO_OUT_TOPIC);
        }
    }

    /**
     * 向外包同步地址信息
     *
     * @param personalAddressSyncRequest 同步请求参数
     */
    @Async
    public void addressToOutsource(PersonalAddressSyncRequest personalAddressSyncRequest) {
        if (Objects.nonNull(personalAddressSyncRequest)) {
            FMQRequest request = generateCommonRequest(personalAddressSyncRequest, ADDRESS_SYNC_TOPIC);
        }
    }

    /**
     * 向外包同步代码参数
     *
     * @param codeConfigSyncRequest 同步请求参数
     */
    @Async
    public void codeConfigToOutsource(CodeConfigSyncRequest codeConfigSyncRequest) {
        if (Objects.nonNull(codeConfigSyncRequest)) {
            FMQRequest request = generateCommonRequest(codeConfigSyncRequest, CODE_CONFIG_SYNC_TOPIC);
        }
    }

    /**
     * 构造外包消息体
     */
    private FMQRequest generateCommonRequest(Object object, String topic) {
        FMQRequest request = new FMQRequest();
        //消息主题
        request.setTopic(topic);
        //不知道有什么用,暂时放一个UUID
        request.setBusinessId(UUID.randomUUID().toString().replaceAll("-", ""));
        String json = JSONObject.toJSONString(object);
        request.setMessage(Collections.singletonList(json));
        return request;
    }

    public void syncOutsourceFile(List<OutSourceBatchRecordRequest> outSourceBatchRecordRequests) {
        //保留状态为初始化和失败状态批次
        List<OutSourceBatchRecordRequest> batchRecordRequestList = outSourceBatchRecordRequests.stream()
                .filter(a -> (StringUtils.equalsIgnoreCase(a.getFileStatus(), "INIT")) || (StringUtils.equalsIgnoreCase(a.getFileStatus(), "FAILURE")))
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(batchRecordRequestList)){
            logger.info("委外批次不符条件");
            return;
        }
        outSourceTaskExecutor.execute(() -> outsourceFileExecutor.execute(outSourceBatchRecordRequests));

    }

    /**
     * 处理委外客户及订单数据并落库
     *
     * @param customerTemps
     */
    public void handleOutsourceData(List<OutSourceCustomerTemp> customerTemps, UserModel userModel) {
        List<PlcOutsourceFtpCustomerInfo> customerInfoList = new ArrayList<>();
        try {
            for (OutSourceCustomerTemp outSourceCustomerTemp:customerTemps) {
                PlcOutsourceFtpCustomerInfo  info= new PlcOutsourceFtpCustomerInfo();
                PlcOutsourceCustomerInfoResp caseInfoForOutsource;
                try {
                    caseInfoForOutsource = collectionChannelFeignClient.getCaseInfoForOutsource(outSourceCustomerTemp.getUid(), outSourceCustomerTemp.getTenantCode());
                } catch (Exception e) {
                    // BUG-21336：collectionchannel 调用失败（疑似下游 pod 下线 ares 未感知 / Connection refused），打 P2 告警特征日志，监控中心据 [P2-ALERT][BUG-21336] 关键字配 P2 告警规则
                    logger.error("[P2-ALERT][BUG-21336] collectionchannel getCaseInfoForOutsource 调用失败，疑似下游实例下线，uid={}, tenantCode={}, batchNo={}",
                            outSourceCustomerTemp.getUid(), outSourceCustomerTemp.getTenantCode(), outSourceCustomerTemp.getBatchNo(), e);
                    throw e;
                }
                BeanUtils.copyProperties(caseInfoForOutsource,info);
                info.setBatchNo(outSourceCustomerTemp.getBatchNo());
                info.setCustomerNo(outSourceCustomerTemp.getCaseNumber());
                info.setUid(outSourceCustomerTemp.getUid());
                info.setCreatedBy(userModel.getRealName());
                info.setUpdatedBy(userModel.getRealName());
                info.setCreatedAt(new Date());
                info.setUpdatedAt(new Date());
                //专项用户
                info.setSpecial(collectionFeignClient.queryCustSpecialFlag(outSourceCustomerTemp.getUid()));
                //投诉点
                info.setComplainPoint(collectionFeignClient.queryCustComplainPoint(outSourceCustomerTemp.getUid()));
                //联系人
                List<PersonalContact> personalContacts = personalContactRepository.findByCaseNumber(outSourceCustomerTemp.getCaseNumber());
                for (PersonalContact personalContact:personalContacts) {
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"紧急联系人")){
                        info.setCloseName(personalContact.getContName());
                        info.setCloseMobile(personalContact.getContValue());
                    }
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"一般联系人")){
                        info.setCommonName(personalContact.getContName());
                        info.setCommonMobile(personalContact.getContValue());
                    }
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"本人(注册号码)")){
                        info.setMobile(personalContact.getContValue());

                    }
                }
                List<PlcOutsourceFtpOrderInfo> orderInfoList = new ArrayList<>();
                List<OutsourceFtpOrderInfoResp> orderInfoRespList = caseInfoForOutsource.getOrderInfoList();
                if(CollectionUtils.isNotEmpty(orderInfoRespList)){
                    orderInfoRespList.forEach(resp -> {
                        try {
                            PlcOutsourceFtpOrderInfo outSourceOrderInfo = new PlcOutsourceFtpOrderInfo();
                            BeanUtils.copyProperties(resp,outSourceOrderInfo);
                            outSourceOrderInfo.setBatchNo(outSourceCustomerTemp.getBatchNo());
                            outSourceOrderInfo.setUid(outSourceCustomerTemp.getUid());
                            outSourceOrderInfo.setCustomerNo(outSourceCustomerTemp.getCaseNumber());
                            outSourceOrderInfo.setDeletedFlag(0);
                            outSourceOrderInfo.setIsDelevery("1");
                            outSourceOrderInfo.setCreatedAt(new Date());
                            outSourceOrderInfo.setUpdatedAt(new Date());
                            orderInfoList.add(outSourceOrderInfo);
                        } catch (Exception e) {
                            logger.error("处理委外订单数据异常",e);
                        }
                    });
                    if(!CollectionUtils.isEmpty(orderInfoList)) {
                        plcOutSourceFtpOrderInfoRepository.saveAll(orderInfoList);
                    }
                }
                customerInfoList.add(info);
            }
        } catch (Exception e) {
            logger.error("处理委外客户订单数据异常",e);
        }
        if(!CollectionUtils.isEmpty(customerInfoList)){
            plcOutSourceFtpCustomerInfoRepository.saveAll(customerInfoList);
        }

    }

    public void handleOutsourceDataAfterApprove(List<OutSourceCustomerTemp> customerTemps, UserModel userModel) {
        List<PlcOutsourceFtpCustomerInfo> customerInfoList = new ArrayList<>();
        try {
            for (OutSourceCustomerTemp outSourceCustomerTemp:customerTemps) {
                PlcOutsourceFtpCustomerInfo  info= new PlcOutsourceFtpCustomerInfo();
                PlcOutsourceCustomerInfoResp caseInfoForOutsource = collectionChannelFeignClient.getCaseInfoForOutsource(outSourceCustomerTemp.getUid(), outSourceCustomerTemp.getTenantCode());
                BeanUtils.copyProperties(caseInfoForOutsource,info);
                info.setBatchNo(outSourceCustomerTemp.getBatchNo());
                info.setCustomerNo(outSourceCustomerTemp.getCaseNumber());
                info.setUid(outSourceCustomerTemp.getUid());
                info.setCreatedBy(userModel.getRealName());
                info.setUpdatedBy(userModel.getRealName());
                info.setCreatedAt(new Date());
                info.setUpdatedAt(new Date());
                //联系人
                List<PersonalContact> personalContacts = personalContactRepository.findByCaseNumber(outSourceCustomerTemp.getCaseNumber());
                for (PersonalContact personalContact:personalContacts) {
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"紧急联系人")){
                        info.setCloseName(personalContact.getContName());
                        info.setCloseMobile(personalContact.getContValue());
                    }
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"一般联系人")){
                        info.setCommonName(personalContact.getContName());
                        info.setCommonMobile(personalContact.getContValue());
                    }
                    if(StringUtils.equalsIgnoreCase(personalContact.getContactRelation(),"本人(注册号码)")){
                        info.setMobile(personalContact.getContValue());

                    }
                }
                //专项用户
                info.setSpecial(collectionFeignClient.queryCustSpecialFlag(outSourceCustomerTemp.getUid()));
                //投诉点
                info.setComplainPoint(collectionFeignClient.queryCustComplainPoint(outSourceCustomerTemp.getUid()));
                //客户标签
                PlcCustSnapshotTags tags = plcCustSnapshotTagsRepository.findByUidAndTime(outSourceCustomerTemp.getUid(), DateUtils.currentDay());
                info.setCustTags(tags != null ? tags.getCustTags() : null);
                List<PlcOutsourceFtpOrderInfo> orderInfoList = new ArrayList<>();
                List<OutsourceFtpOrderInfoResp> orderInfoRespList = caseInfoForOutsource.getOrderInfoList();
                if(CollectionUtils.isNotEmpty(orderInfoRespList)){
                    orderInfoRespList.forEach(resp -> {
                        try {
                            PlcOutsourceFtpOrderInfo outSourceOrderInfo = new PlcOutsourceFtpOrderInfo();
                            BeanUtils.copyProperties(resp,outSourceOrderInfo);
                            outSourceOrderInfo.setBatchNo(outSourceCustomerTemp.getBatchNo());
                            outSourceOrderInfo.setUid(outSourceCustomerTemp.getUid());
                            outSourceOrderInfo.setCustomerNo(outSourceCustomerTemp.getCaseNumber());
                            outSourceOrderInfo.setDeletedFlag(0);
                            outSourceOrderInfo.setIsDelevery("1");
                            outSourceOrderInfo.setCreatedAt(new Date());
                            outSourceOrderInfo.setUpdatedAt(new Date());
                            orderInfoList.add(outSourceOrderInfo);
                        } catch (Exception e) {
                            logger.error("处理委外订单数据异常",e);
                        }
                    });
                    if(!CollectionUtils.isEmpty(orderInfoList)) {
                        plcOutSourceFtpOrderInfoRepository.saveAll(orderInfoList);
                    }
                }
                customerInfoList.add(info);
            }
        } catch (Exception e) {
            logger.error("处理委外客户订单数据异常{}",e);
        }
        if(!CollectionUtils.isEmpty(customerInfoList)){
            plcOutSourceFtpCustomerInfoRepository.saveAll(customerInfoList);
            batchRecordRepository.updateByBatchNo(customerInfoList.get(0).getBatchNo(),null, OutSourceFileStatus.INIT.getValue(),null);
        }

    }

}
