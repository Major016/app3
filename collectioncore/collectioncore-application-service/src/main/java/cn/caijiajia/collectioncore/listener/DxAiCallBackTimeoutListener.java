package cn.caijiajia.collectioncore.listener;

import cn.caijiajia.collectioncore.common.req.AiCallQueryResultRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallQueryResultResp;
import cn.caijiajia.collectioncore.config.structmap.AiCallRecordStructMapper;
import cn.caijiajia.collectioncore.config.structmap.RobotDispatcherMapper;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallRecordRepository;
import cn.caijiajia.collectioncore.service.callback.AiCallCallBackService;
import cn.caijiajia.collectioncore.service.supplier.client.JieTongSupplierClient;
import cn.caijiajia.robotdispatcher.common.req.QueryCallResultReq;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 电销ai外呼任务话务结果回调超时监听
 * @author liuxiang2640
 * @date 2024/9/9
 */
@Component
@Slf4j
public class DxAiCallBackTimeoutListener {

    @Resource
    private DxAiCallRecordRepository dxAiCallRecordRepository;
    @Resource
    private JieTongSupplierClient jieTongSupplierClient;
    @Resource
    private AiCallCallBackService aiCallBackService;
    @Resource
    private AiCallRecordStructMapper aiCallRecordStructMapper;
    @Resource
    private cn.caijiajia.robotdispatcher.feignclient.AiCallFeignClient robotdispatcherAiCallFeignClient;
    @Resource
    private RobotDispatcherMapper robotDispatcherMapper;

    /**
     * 电销ai外呼话务结果回调超时延时监听
     * @param aiCallQueryResultRequest 消息实体
     */
    public void consume(@Payload AiCallQueryResultRequest aiCallQueryResultRequest) {
        try{
            log.info("DxAiCallBackTimeoutListener,aiCallQueryResultRequest,{}", JSON.toJSONString(aiCallQueryResultRequest));
            DxAiCallRecord dxAiCallRecord = dxAiCallRecordRepository.queryRecordByBizSerial(aiCallQueryResultRequest.getBizSerial());
            if (dxAiCallRecord == null || !ExecStatus.PROCESSING.name().equals(dxAiCallRecord.getExecStatus())) {
                log.info("电销，供应商话务结果回调超时监听，bizSerial:{},案件话务结果已回调，忽略", aiCallQueryResultRequest.getBizSerial());
                return;
            }

            // 根据 channelCode 路由到自研供应商或捷通
            AiCallQueryResultResp aiCallResult;
            String channelCode = dxAiCallRecord.getChannelCode();

            if (StringUtils.isNotBlank(channelCode) && channelCode.startsWith("shuhe")) {
                // 数禾自研供应商：调用 queryCallResult 接口查询外呼结果
                QueryCallResultReq queryCallResultReq = new QueryCallResultReq();
                queryCallResultReq.setBizSerial(aiCallQueryResultRequest.getBizSerial());
                queryCallResultReq.setTemplateCode(aiCallQueryResultRequest.getTemplateCode());

                cn.caijiajia.robotdispatcher.common.resp.QueryCallResultResp robotDispatcherResp =
                        robotdispatcherAiCallFeignClient.queryCallResult(queryCallResultReq);

                log.info("数禾自研供应商查询结果,bizSerial:{},resp:{}",
                        aiCallQueryResultRequest.getBizSerial(), JSON.toJSONString(robotDispatcherResp));

                aiCallResult = new AiCallQueryResultResp();
                aiCallResult.setCode(robotDispatcherResp.getCode());
                aiCallResult.setMessage(robotDispatcherResp.getMessage());
                if (robotDispatcherResp.getAiCallRecord() != null) {
                    cn.caijiajia.collectioncore.common.vo.AiCallRecordVo localVo =
                            robotDispatcherMapper.toAiCallRecordVo(robotDispatcherResp.getAiCallRecord());
                    aiCallResult.setAiCallRecord(localVo);
                }
            } else {
                // 原捷通逻辑
                aiCallResult = jieTongSupplierClient.getAiCallResult(aiCallQueryResultRequest, AiCallTenantEnum.DX.name());
            }

            if (aiCallResult != null && aiCallResult.getCode() != null && aiCallResult.getCode() == 200 && Objects.nonNull(aiCallResult.getAiCallRecord()) && Objects.nonNull(aiCallResult.getAiCallRecord().getStatus())  && aiCallResult.getAiCallRecord().getStatus() == 3) {
                //查到结果是外呼完成时,当作回调处理,落地话务结果
                aiCallBackService.dxAiCallBackProcess(aiCallRecordStructMapper.mapCallBackRequest(aiCallResult.getAiCallRecord()),dxAiCallRecord);
            }else{
                //更新话务结果回调为超时状态
                DxAiCallRecord updateRecord=new DxAiCallRecord();
                updateRecord.setId(dxAiCallRecord.getId());
                updateRecord.setCallStatus(CallStatus.CALLING.name());
                updateRecord.setStatusDetail(StatusDetail.TIMEOUT.name());
                dxAiCallRecordRepository.updateByPrimaryKey(updateRecord);
                //超时视为外呼成功，发送外呼成功消息。但任然要同步结果,发送回调超时事件
                dxAiCallRecord.setExecStatus(ExecStatus.SUCCESS.name());
                aiCallBackService.sendDxCallResultMessage(dxAiCallRecord);
            }
        } catch (Exception e){
            log.warn("DxAiCallBackTimeoutListener Exception,bizSerial,{}",aiCallQueryResultRequest.getBizSerial(),e);
        }

    }




}
