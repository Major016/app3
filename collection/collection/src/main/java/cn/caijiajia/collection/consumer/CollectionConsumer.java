package cn.caijiajia.collection.consumer;


import cn.caijiajia.collection.bo.AsrCompletedBo;
import cn.caijiajia.collection.bo.CollectionBpmMsgBo;
import cn.caijiajia.collection.bo.CollectionChargeUpMsgBo;
import cn.caijiajia.collection.common.constant.restruct.PushStatusEnum;
import cn.caijiajia.collection.common.req.woyang.RepayRecordReq;
import cn.caijiajia.collection.common.resp.woyang.RepayRecordResp;
import cn.caijiajia.collection.configuration.ApiLogConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.WoYangDelegator;
import cn.caijiajia.collection.domain.ApiLog;
import cn.caijiajia.collection.domain.ContactDetail;
import cn.caijiajia.collection.domain.TCollectionPushData;
import cn.caijiajia.collection.mapper.ContactDetailMapper;
import cn.caijiajia.collection.mapper.TCollectionPushDataMapper;
import cn.caijiajia.collection.service.*;
import cn.caijiajia.collection.service.batch.CollectionTaskBatchService;
import cn.caijiajia.collection.service.batch.ReminderTaskService;
import cn.caijiajia.collection.service.restruct.GeneOutCollectionPushDataService;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class CollectionConsumer {

    @Autowired
    private ContactDetailMapper contactDetailMapper;

    @Autowired
    CollectionTaskBatchService collectionTaskBatchService;

    @Autowired
    ReminderTaskService reminderTaskService;

    @Autowired
    ApiLogService apiLogService;

    @Resource
    private FeatureStoreService featureStoreService;

    @Autowired
    private Configs configs;

    @Autowired
    private GeneOutCollectionPushDataService geneOutCollectionPushDataService;

    @Autowired
    private WoYangDelegator woYangDelegator;

    @Autowired
    private TCollectionPushDataMapper tCollectionPushDataMapper;

    @Autowired
    private AsrService asrService;

    @Autowired
    private CollectionBpmService collectionBpmService;
    @Resource
    private ReductionService reductionService;

    public void receiveContactDetail(@Payload Object message) {
        if (message == null) {
            log.error("receiveContactDetail:message is null");
            return;
        }
        try {
            ContactDetail contactDetail = JSON.parseObject(JSON.toJSONString(message), ContactDetail.class);
            contactDetailMapper.insertSelective(contactDetail);
        } catch (Exception e) {
            log.error("receive contactDetail message Thread error" + JSONObject.toJSONString(message), e);
            throw e;
        }
    }

    public void repayApplyResult(@Payload RepayApplyResultMsg repayApplyResultMsg) {
        try {
//            log.info("还款消息：{}", JSONObject.toJSONString(repayApplyResultMsg));
            if (null == repayApplyResultMsg) {
                log.warn("repayApplyResult 消息为空");
            } else {
                try {
                    // 提醒案件接消息
                    reminderTaskService.reminderM0V3(repayApplyResultMsg);
                } catch (Exception e) {
                    log.warn("reminderM0V3 error:" + JSONObject.toJSONString(repayApplyResultMsg), e);
                }

                try {
                    // 逾期催收用户接消息处理
                    collectionTaskBatchService.updateOrStopCase(repayApplyResultMsg);
                } catch (Exception e) {
                    log.warn("updateOrStopCase error:" + JSONObject.toJSONString(repayApplyResultMsg), e);
                }
                //委外催收重构-更催/出催
                if ("SUCCESS".equals(repayApplyResultMsg.getStatus().name()) || "PART_SUCCESS".equals(repayApplyResultMsg.getStatus().name())) {
                    geneOutCollectionPushDataService.updateOrStop(repayApplyResultMsg.getUid());
                }
            }
        } catch (Exception e) {
            log.warn("repayApplyResult error:" + JSONObject.toJSONString(repayApplyResultMsg), e);
        }
    }

    public void apiLog(@Payload Object message) {
        if (message == null) {
            log.error("apiLog:message is null");
            return;
        }
        try {
            ApiLog apiLog = JSON.parseObject(JSON.toJSONString(message), ApiLog.class);
            ApiLogConf apiLogConf = configs.getApiLogConf();
            if (apiLogConf.getDatahub_query_api_flag() != null && apiLogConf.getDatahub_query_api_flag() == 1) {
                try {
                    if (StringUtils.isEmpty(apiLog.getResContent())) {
                        return;
                    }
                    if (apiLogConf.getDatahubFeaturehubRel() != null && apiLogConf.getDatahubFeaturehubRel().size() > 0) {
                        Map<String, String> datahubFeaturehubRel = apiLogConf.getDatahubFeaturehubRel();
                        Map<String, String> resMap = JSON.parseObject(apiLog.getResContent(), Map.class);
                        StringBuffer featurehub = new StringBuffer();

                        for (String k : resMap.keySet()) {
                            if (StringUtils.isNotEmpty(datahubFeaturehubRel.get(k))) {
                                featurehub.append(datahubFeaturehubRel.get(k));
                                featurehub.append(",");
                            }
                        }
                        if (featurehub != null && featurehub.length() > 1) {
                            Map<String, Object> params = Maps.newHashMap();
                            params.put("idType", "UID");
                            /**
                             * 获取标签的结果.
                             *
                             * 针对标签系统：
                             * keys的元素需符合u_featurehub_feature_{标签名称}规范，params的结构为：{"idType":"UID"}，其中idType的值可为UID（用户ID）、DEV_ID（设备ID）、ACT_NO（账户ID）、STG_ORD_NO（订单ID）、STG_PLN_NO（分期订单ID）、LAW_ID（案件号）
                             *
                             * @param identifier 查询参数，比如uid的值
                             * @param keys 标签名
                             * @param params 透传参数
                             * @return {@code CommonResponseV2} 标签结果封装
                             */
                            // 组装
                            FeatureValueReq featureValueReq = new FeatureValueReq();
                            featureValueReq.setIdType("UID");
                            featureValueReq.setIdentifier(apiLog.getUid());
                            featureValueReq.setFeatureList(featurehub.toString());
                            // 调用
                            Map<String, String> result = featureStoreService.fetchFeatureValues(featureValueReq);
                            if (result != null) {
                                apiLog.setFeaturehubResContent(JSONObject.toJSONString(result));

                                Map<String, Boolean> contrastResMap = Maps.newHashMap();
                                for (String k : resMap.keySet()) {
                                    if (StringUtils.isNotEmpty(datahubFeaturehubRel.get(k))) {
                                        String featurehubVal = result.get(datahubFeaturehubRel.get(k));
                                        if (StringUtils.isNotEmpty(featurehubVal)) {
                                            contrastResMap.put(k, resMap.get(k).equals(featurehubVal));
                                        }
                                    }
                                }
                                apiLog.setContrastRes(JSONObject.toJSONString(contrastResMap));
                            }
                        }
                    }

                } catch (Exception e) {
                    log.warn("调用标签平台异常：{}", JSONObject.toJSONString(apiLog), e);
                }
            }

            apiLogService.saveApiLog(apiLog);
        } catch (Exception e) {
            log.warn("输入项埋点日志记录保存异常：{}", JSONObject.toJSONString(message), e);
        }

    }

    public void woyangUpdatePush(@Payload Object message) {
        if (message == null) {
            log.error("woyangUpdatePush:message is null");
            return;
        }
        log.info("woyangUpdatePush message={}", message);
        try {
            TCollectionPushData tCollectionPushData = JSON.parseObject(JSON.toJSONString(message), TCollectionPushData.class);
            if (!tCollectionPushData.getSupplierCode().contains("woyang")) {
                log.info("供应商编码不正确-{}", tCollectionPushData.getSupplierCode());
                return;
            }
            List<Long> ids = Lists.newArrayList();
            ids.add(tCollectionPushData.getId());
            RepayRecordReq repayRecordReq;
            // 应还金额为0，就停止催收
            if (tCollectionPushData.getOverdueAmount().compareTo(new BigDecimal("0.00")) == 0) {
                repayRecordReq = RepayRecordReq
                        .builder()
                        .custNo(tCollectionPushData.getCustNo())
                        .orderNo(tCollectionPushData.getOrderNo())
                        .repayAmt("0")
                        .flag("1")
                        .build();
            } else {
                repayRecordReq = RepayRecordReq
                        .builder()
                        .custNo(tCollectionPushData.getCustNo())
                        .orderNo(tCollectionPushData.getOrderNo())
                        .repayAmt(tCollectionPushData.getOverdueAmount().toPlainString())
                        .flag("0")
                        .build();
            }
            if (configs.getWoyangMock() == 0) {
                try {
                    RepayRecordResp res = woYangDelegator.repayRecord(repayRecordReq);
                    if (res != null && "1".equals(res.getRetCode())) {
                        tCollectionPushDataMapper.batchUpdateStatus(ids, PushStatusEnum.FINISH.getCode());
                    } else if (res == null || "-1".equals(res.getRetCode())) {
                        tCollectionPushDataMapper.batchUpdateStatus(ids, PushStatusEnum.EXCEPTION.getCode());
                        log.error("调取沃泱更新接口异常：{}，{}，{}", JSONObject.toJSONString(repayRecordReq), JSONObject.toJSONString(res), JSONObject.toJSONString(tCollectionPushData));
                    } else {
                        tCollectionPushDataMapper.batchUpdateStatus(ids, PushStatusEnum.EXCEPTION.getCode());
                        log.info("调取沃泱更新接口：{}，{}", JSONObject.toJSONString(res), JSONObject.toJSONString(tCollectionPushData));
                    }
                } catch (Exception e) {
                    log.info("woyang exception={}", e);
                    tCollectionPushDataMapper.batchUpdateStatus(ids, PushStatusEnum.EXCEPTION.getCode());
                }
            } else {
                log.info("沃泱更新接口未开启");
                tCollectionPushDataMapper.batchUpdateStatus(ids, PushStatusEnum.MOCK_FINISH.getCode());
            }
        } catch (Exception e) {
            log.warn("woyangUpdatePush msg 消费异常：{}", e);
        }
    }

    public void asrCompleted(@Payload Object message) {
        if (message == null) {
            log.error("asrCompleted:message is null");
            return;
        }
        log.info("asrCompleted message={}", message);
        try {
            AsrCompletedBo asrCompletedBo = JSON.parseObject(JSON.toJSONString(message), AsrCompletedBo.class);
            asrService.receiveAsrCompleted(asrCompletedBo);
        } catch (Exception e) {
            log.warn("asrCompleted msg 消费异常：{}", e);
        }
    }

    /**
     * 催收录音&催记调取申请BPM
     * @param message message
     */
    public void collectionBpmMsg(@Payload Object message) {
        if (message == null) {
            log.error("bpmMsg:message is null");
            return;
        }
        log.info("bpmMsg message={}", message);
        try {
            CollectionBpmMsgBo collectionBpmMsgBo = JSON.parseObject(JSON.toJSONString(message), CollectionBpmMsgBo.class);
            collectionBpmService.fetchBpmInfo(collectionBpmMsgBo);
        } catch (Exception e) {
            log.warn("bpmMsg msg 消费异常：{}", e);
        }
    }

    /**
     * 账务平台-挂账通知
     *
     * @param message message
     */
    public void collectionChargeUp(@Payload Object message) {
        if (message == null) {
            log.error("chargeUp:message is null");
            return;
        }
        log.info("chargeUp message={}", message);
        try {
            // 解析
            List<CollectionChargeUpMsgBo> collectionChargeUpMsgBoList = JSON.parseArray(JSON.toJSONString(message), CollectionChargeUpMsgBo.class);
            if (CollectionUtils.isEmpty(collectionChargeUpMsgBoList)) {
                log.warn("chargeUp msg is empty");
                return;
            }
            // 保存
            reductionService.saveChargeUpRecord(collectionChargeUpMsgBoList);
        } catch (Exception e) {
            log.warn("chargeUp msg 消费异常,{}", message, e);
        }
    }
}

