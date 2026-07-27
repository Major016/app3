package cn.caijiajia.collectioncore.listener;

import cn.caijiajia.collectioncore.common.req.AiCallQueryResultRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallQueryResultResp;
import cn.caijiajia.collectioncore.common.vo.AiCallRecordVo;
import cn.caijiajia.collectioncore.config.structmap.AiCallRecordStructMapper;
import cn.caijiajia.collectioncore.config.structmap.RobotDispatcherMapper;
import cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.repository.AiCallRecordBORepository;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.callback.AiCallCallBackService;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.robotdispatcher.common.req.QueryCallResultReq;
import cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 贷后ai外呼任务话务结果回调超时30分钟监听
 * @author liuxiang2640
 * @date 2024/10/9
 */
@Component
@Slf4j
public class DhAiCallBackTimeoutListener {

    @Resource
    private AiCallRecordBORepository aiCallRecordBORepository;
    @Resource
    private CollectionGatewayAdaptor collectionGatewayAdaptor;
    @Resource
    private AiCallCallBackService aiCallBackService;
    @Resource
    private AiCallRecordStructMapper aiCallRecordStructMapper;
    @Resource
    private CollectionCoreService collectionCoreService;
    @Resource
    private AiCallFeignClient robotdispatcherAiCallFeignClient;
    @Resource
    private RobotDispatcherMapper robotDispatcherMapper;
    /**
     * 贷后ai外呼话务结果回调超时延时监听
     * @param aiCallQueryResultRequest 消息实体
     */
    public void consume(@Payload AiCallQueryResultRequest aiCallQueryResultRequest) {
        try{
            log.info("DhAiCallBackTimeoutListener,aiCallQueryResultRequest,{}", JSON.toJSONString(aiCallQueryResultRequest));
            AiCallRecord aiCallRecord = aiCallRecordBORepository.queryRecordByBizSerial(aiCallQueryResultRequest.getBizSerial());
            if (aiCallRecord == null || !ExecStatus.PROCESSING.name().equals(aiCallRecord.getExecStatus())) {
                log.info("贷后，供应商话务结果回调超时监听，bizSerial:{},案件话务结果已回调，忽略", aiCallQueryResultRequest.getBizSerial());
                return;
            }

            AiCallQueryResultResp aiCallResult;
            String channelCode = aiCallRecord.getChannelCode();

            // 数禾自研供应商直接调用 queryCallResult
            if (StringUtils.isNotBlank(channelCode) && channelCode.startsWith("shuhe")) {
                QueryCallResultReq queryCallResultReq = new QueryCallResultReq();
                queryCallResultReq.setBizSerial(aiCallQueryResultRequest.getBizSerial());
                queryCallResultReq.setTemplateCode(aiCallQueryResultRequest.getTemplateCode());

                cn.caijiajia.robotdispatcher.common.resp.QueryCallResultResp robotDispatcherResp =
                        robotdispatcherAiCallFeignClient.queryCallResult(queryCallResultReq);

                log.info("数禾自研供应商查询结果成功,bizSerial:{},resp:{}", aiCallQueryResultRequest.getBizSerial(), JSON.toJSONString(robotDispatcherResp));

                aiCallResult = new AiCallQueryResultResp();
                aiCallResult.setCode(robotDispatcherResp.getCode());
                aiCallResult.setMessage(robotDispatcherResp.getMessage());
                if (robotDispatcherResp.getAiCallRecord() != null) {
                    AiCallRecordVo localVo = robotDispatcherMapper.toAiCallRecordVo(robotDispatcherResp.getAiCallRecord());
                    aiCallResult.setAiCallRecord(localVo);
                }
            } else {
                // 原有网关逻辑
                aiCallResult = collectionGatewayAdaptor.sendMsg(channelCode,
                        AiChannelApiEnum.AI_CALL_RECORD_QUERY, JSON.toJSONString(aiCallQueryResultRequest), AiCallQueryResultResp.class);
            }
            if (aiCallResult != null && aiCallResult.getCode() != null && aiCallResult.getCode() == 200 && Objects.nonNull(aiCallResult.getAiCallRecord()) && Objects.nonNull(aiCallResult.getAiCallRecord().getStatus())  && aiCallResult.getAiCallRecord().getStatus() == 3) {
                aiCallBackService.dhAiCallBackProcess(aiCallRecordStructMapper.mapCallBackRequest(aiCallResult.getAiCallRecord()),aiCallRecord);
            }else{
                //更新话务结果回调为超时状态
                AiCallRecord updateRecord=new AiCallRecord();
                updateRecord.setId(aiCallRecord.getId());
                updateRecord.setCallStatus(CallStatus.CALLING.name());
                updateRecord.setStatusDetail(StatusDetail.TIMEOUT.name());
                aiCallRecordBORepository.updateByPrimaryKey(updateRecord);
                //超时视为外呼成功，发送外呼成功消息。但任然要同步结果,发送回调超时事件
                aiCallRecord.setExecStatus(ExecStatus.SUCCESS.name());
                collectionCoreService.sendCallResult(aiCallRecord);
            }
        } catch (Exception e){
            log.warn("DxAiCallBackTimeoutListener Exception,bizSerial,{}",aiCallQueryResultRequest.getBizSerial(),e);
        }

    }




}
