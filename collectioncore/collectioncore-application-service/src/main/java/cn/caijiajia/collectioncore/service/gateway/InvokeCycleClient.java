package cn.caijiajia.collectioncore.service.gateway;

import cn.caijiajia.collectioncore.common.req.cycle.AsrResultRequest;
import cn.caijiajia.collectioncore.common.req.cycle.QualityResultInfoRequest;
import cn.caijiajia.collectioncore.common.req.cycle.QualityResultRequest;
import cn.caijiajia.collectioncore.common.resp.cycle.*;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * @author liuxiang2640
 * @date 2022/4/13
 * description: 调用循环接口客户端
 */
@Component
@Slf4j
public class InvokeCycleClient {


    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;


    /**
     * 查询ASR结果
     * @param source_id source_id
     * @return CycleAsrResultResp
     */
    public CycleAsrResultResp asrResultInvoke(String source_id) {
        //构建asr请求request
        AsrResultRequest asrResultRequest = new AsrResultRequest();
        asrResultRequest.setData(Collections.singletonList(source_id));
        String reqJsonString = JSONObject.toJSONString(asrResultRequest);
        CycleAsrResultResp cycleAsrResultResp = null;
        try {
            log.info("get asr result request:{}", reqJsonString);
            cycleAsrResultResp = collectionGatewayAdaptor.sendMsg("xunhuan", AiChannelApiEnum.ASR_RESULT_INFO, reqJsonString, CycleAsrResultResp.class);
            log.info("source_id:{},get asr result response:{}", source_id,JSONObject.toJSONString(cycleAsrResultResp));
        } catch (Exception e) {
            log.error("source_id:{},查询asr接口异常", source_id, e);
        }
        return cycleAsrResultResp;
    }

    /**
     * 查询质检结果（循环1.0版本的质检结果查询接口，已废弃，只在人工质检结果补偿job中使用一次）
     * @param sourceId sourceId
     * @return CycleQualityResultInfoResp
     */
    public CycleQualityResultInfoResp qualityResultInfoInvoke(String sourceId) {
        //构建质检结果请求request
        QualityResultRequest qualityResultRequest = new QualityResultRequest();
        qualityResultRequest.setSource_id(sourceId);
        String reqJsonString = JSONObject.toJSONString(qualityResultRequest);
        CycleQualityResultInfoResp cycleQualityResultInfoResp = null;
        try {
            log.info("sourceId:{},get quality_1.0 result request:{}", sourceId,reqJsonString);
            cycleQualityResultInfoResp = collectionGatewayAdaptor.sendMsg("xunhuan", AiChannelApiEnum.QUALITY_RESULT_INFO, reqJsonString, CycleQualityResultInfoResp.class);
            log.info("sourceId:{},get quality_1.0 result response:{}", sourceId,JSONObject.toJSONString(cycleQualityResultInfoResp));
        } catch (Exception e) {
            log.error("sourceId:{},查询循环质检结果接口异常", sourceId, e);
        }
        return cycleQualityResultInfoResp;
    }


    /**
     *以下三个查询接口为1.0版本的质检查询接口循环在2.0版本后拆分为三个查询接口
     */
    /**
     * 查询质检结果
     * @param checkListId 查询循环质检结果流水号
     * @param sourceId  该参数主要是为了记录日志，sourceId与checkList对应关系，方便排查问题
     * @return
     */
    public CycleQualityResultResp qualityResultInfoInvoke(String checkListId, String sourceId) {
        //构建质检结果请求request
        QualityResultInfoRequest qualityResultInfoRequest = new QualityResultInfoRequest();
        qualityResultInfoRequest.setChecklist_id(checkListId);
        String reqJsonString = JSONObject.toJSONString(qualityResultInfoRequest);
        CycleQualityResultResp cycleQualityResultResp = null;
        try {
            log.info("sourceId:{},get quality result request:{}", sourceId,reqJsonString);
            cycleQualityResultResp = collectionGatewayAdaptor.sendMsg("xunhuan", AiChannelApiEnum.QUALITY_RESULT, reqJsonString, CycleQualityResultResp.class);
            log.info("sourceId:{},checkListId:{},get quality result response:{}",sourceId,checkListId, JSONObject.toJSONString(cycleQualityResultResp));
        } catch (Exception e) {
            log.error("sourceId:{},checkListId:{},循环质检单结果查询接口异常",sourceId, checkListId, e);
        }
        return cycleQualityResultResp;
    }
    /**
     * 查询质检结果明细
     */
    public CycleQualityResultDetailResp qualityResultInfoDetailInvoke(String checkListId, String sourceId) {
        //构建质检结果请求request
        QualityResultInfoRequest qualityResultInfoRequest = new QualityResultInfoRequest();
        qualityResultInfoRequest.setChecklist_id(checkListId);
        String reqJsonString = JSONObject.toJSONString(qualityResultInfoRequest);
        CycleQualityResultDetailResp qualityResultDetailResp = null;
        try {
            log.info("sourceId:{},get quality detail request:{}", sourceId,reqJsonString);
            qualityResultDetailResp = collectionGatewayAdaptor.sendMsg("xunhuan", AiChannelApiEnum.QUALITY_RESULT_DETAIL, reqJsonString, CycleQualityResultDetailResp.class);
            log.info("sourceId:{},checkListId:{},get quality detail response:{}",sourceId,checkListId, JSONObject.toJSONString(qualityResultDetailResp));
        } catch (Exception e) {
            log.error("sourceId:{},checkListId:{},循环质检单结果明细查询接口异常",sourceId, checkListId, e);
        }
        return qualityResultDetailResp;
    }
    /**
     * 查询流程质检项
     */
    public ProcessQualityItemResp processQualityItemInvoke(String checkListId, String sourceId) {
        //构建质检结果请求request
        QualityResultInfoRequest qualityResultInfoRequest = new QualityResultInfoRequest();
        qualityResultInfoRequest.setChecklist_id(checkListId);
        String reqJsonString = JSONObject.toJSONString(qualityResultInfoRequest);
        ProcessQualityItemResp processQualityItemResp = null;
        try {
            log.info("sourceId:{},get quality processQualityItem request:{}",sourceId, reqJsonString);
            processQualityItemResp = collectionGatewayAdaptor.sendMsg("xunhuan", AiChannelApiEnum.PROCESS_QUALITY_ITEM, reqJsonString, ProcessQualityItemResp.class);
            log.info("sourceId:{},checkListId:{},get quality processQualityItem response:{}", sourceId,checkListId,JSONObject.toJSONString(processQualityItemResp));
        } catch (Exception e) {
            log.error("sourceId:{},checkListId:{},循环质检单命中流程质检项明细查询接口异常", sourceId,checkListId, e);
        }
        return processQualityItemResp;
    }
}
