package cn.caijiajia.collectioncore.service.workphone.strategy.impl;

import cn.caijiajia.collectioncore.common.req.WorkPhoneMsgRecordQueryReq;
import cn.caijiajia.collectioncore.common.resp.WorkPhoneMsgRecordQueryResp;
import cn.caijiajia.collectioncore.common.vo.WorkPhoneMsgRecordVo;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneMsgRecordResultMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneMsgRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneMsgRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneMsgRecordBoRepository;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.service.workphone.strategy.CompletionMsgRecordStrategy;
import cn.caijiajia.collectioncore.util.DateUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum.WORK_PHONE_MSG_RECORD_QUERY;
import static cn.caijiajia.collectioncore.domain.enums.ChannelEnum.AO_CHUANG;

@Service("completionMsgRecordByTaskIdStrategyImpl")
@Slf4j
public class CompletionMsgRecordByTaskIdStrategyImpl implements CompletionMsgRecordStrategy<String> {

    @Resource(name = "workPhoneMsgTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private WorkPhoneProducer workPhoneProducer;

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Autowired
    private WorkPhoneMsgRecordMapper workPhoneMsgRecordMapper;

    @Resource
    private WorkPhoneCallRecordStructMapper workPhoneCallRecordStructMapper;

    @Resource
    private WorkPhoneMsgRecordBoRepository workPhoneMsgRecordBoRepository;


    @Override
    public void execute() {
        List<String> callIds = preCompletion();
        callIds.forEach(taskId -> taskExecutor.execute(() -> completion(taskId)));
    }

    private List<String> preCompletion() {
        return workPhoneMsgRecordMapper.selectTaskIdNotBlankAndExternalMsgIdBlank();
    }

    @Override
    public void completion(String taskId) {
        List<WorkPhoneMsgRecordVo> workPhoneMsgRecordVos = listWorkPhoneMsgRecordVo(taskId);
        log.info("奥创短信流水返回workPhoneMsgRecordVos:{}",JSON.toJSONString(workPhoneMsgRecordVos));
        if(CollectionUtils.isEmpty(workPhoneMsgRecordVos)){
            return;
        }
        WorkPhoneMsgRecordVo phoneMsgRecordVo = workPhoneMsgRecordVos.get(0);
        WorkPhoneMsgRecord workPhoneMsgRecord = workPhoneCallRecordStructMapper.mapMsgRecord(phoneMsgRecordVo);
        workPhoneMsgRecord.setSendStatus(phoneMsgRecordVo.getIsSend().equals("1")?"SUCCESS":"FAIL");
        workPhoneMsgRecord.setIsSend(Integer.valueOf(phoneMsgRecordVo.getIsSend()));
        workPhoneMsgRecordBoRepository.updateMsgRecord(workPhoneMsgRecord);
        // 发送短信流水结果消息
        WorkPhoneMsgRecordResultMsg workPhoneMsgRecordResultMsg = workPhoneCallRecordStructMapper.mapMsgRecordResultMsg(workPhoneMsgRecord);
        String msgId= workPhoneMsgRecordBoRepository.findMsgRecord(workPhoneMsgRecord.getExternalMsgId());
        workPhoneMsgRecordResultMsg.setMsgId(msgId);
        workPhoneProducer.sendMsgRecordResultMsg(workPhoneMsgRecordResultMsg);
    }

    /**
     * 根据taskId查询短信流水
     * @param taskId
     * @return
     */
    private List<WorkPhoneMsgRecordVo> listWorkPhoneMsgRecordVo(String taskId) {
        Date from = DateUtil.getStartOfDay(new Date());
        Date to = DateUtil.getEndOfDay(new Date());
        // 通过报文网关去供应商处查询电话流水
        WorkPhoneMsgRecordQueryReq req = WorkPhoneMsgRecordQueryReq.builder().from(from).to(to).taskId(taskId).build();
        WorkPhoneMsgRecordQueryResp resp = null;
        try {
            resp = collectionGatewayAdaptor.sendMsg(AO_CHUANG.getDesc(), WORK_PHONE_MSG_RECORD_QUERY, JSON.toJSONString(req), WorkPhoneMsgRecordQueryResp.class);
        } catch (Exception e) {
            log.error("通过报文网关查询短信流水异常，taskId:{}", taskId, e);
        }
        if (resp == null || CollectionUtils.isEmpty(resp.getResult())) {
            log.warn("通过报文网关查询短信流水返回为空，taskId:{}", taskId);
            return null;
        }
        return resp.getResult();
    }
}
