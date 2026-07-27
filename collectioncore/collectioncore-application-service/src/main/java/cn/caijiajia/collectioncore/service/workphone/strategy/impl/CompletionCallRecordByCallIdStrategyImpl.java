package cn.caijiajia.collectioncore.service.workphone.strategy.impl;

import cn.caijiajia.collectioncore.common.req.WorkPhoneCallRecordQueryReq;
import cn.caijiajia.collectioncore.common.resp.WorkPhoneCallRecordQueryResp;
import cn.caijiajia.collectioncore.common.vo.WorkPhoneCallRecordVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.service.workphone.strategy.CompletionCallRecordStrategy;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

import static cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum.WORK_PHONE_CALL_RECORD_QUERY;
import static cn.caijiajia.collectioncore.domain.enums.ChannelEnum.AO_CHUANG;

/**
 * @author sukailiang
 * @date 2025/06/18
 * description: 奥创话务回调补偿byDate
 */
@Service("completionCallRecordByCallIdStrategyImpl")
@Slf4j
public class CompletionCallRecordByCallIdStrategyImpl implements CompletionCallRecordStrategy<WorkPhoneCallRecordQueryReq> {


    @Resource(name = "workPhoneTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private WorkPhoneProducer workPhoneProducer;

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Resource
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Autowired
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;

    @Resource
    private WorkPhoneCallRecordStructMapper workPhoneCallRecordStructMapper;

    @Autowired
    private Configs configs;


    @Override
    public void execute(String executeData) {
        if (StringUtils.isNotEmpty(executeData) && TenantEnum.TENANT_DX.getCode().equals(executeData)) {
            ParameterThreadLocal.setTenantCode(executeData);
        }
        List<String> callIds = preCompletion();
        callIds.forEach(callId -> taskExecutor.execute(() -> completion(WorkPhoneCallRecordQueryReq.builder().callId(callId).tenant(executeData).build())));

    }


    private List<String> preCompletion() {
        return workPhoneCallRecordMapper.selectCallIdNotBlankAndExternalCallIdBlank();
    }


    @Override
    public void completion(WorkPhoneCallRecordQueryReq req) {
        String tenant = req.getTenant();
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            ParameterThreadLocal.setTenantCode(TenantEnum.TENANT_DX.getCode());
            String dxAppSecret = configs.getTenantSecretConf().get(tenant).getAppSecret();
            if (StringUtils.isEmpty(dxAppSecret)) {
                log.warn("dxAppSecret is null");
                return;
            }
            String dxAccountName = configs.getTenantSecretConf().get(tenant).getAccountName();
            if (StringUtils.isEmpty(dxAccountName)) {
                log.warn("dxAccountName is null");
                return;
            }
            req.setAppSecret(dxAppSecret);
            req.setAccountName(dxAccountName);
        }
        //查询电话流水
        List<WorkPhoneCallRecordVo> workPhoneCallRecordVos = listWorkPhoneCallRecordVo(req);
        if (CollectionUtils.isEmpty(workPhoneCallRecordVos)) {
            return;
        }
        WorkPhoneCallRecordVo workPhoneCallRecordVo = workPhoneCallRecordVos.get(0);
        WorkPhoneCallRecord workPhoneCallRecord = workPhoneCallRecordStructMapper.mapCallRecord(workPhoneCallRecordVo);
        // 更新数据库
        WorkPhoneCallRecord sourceCallRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecord(workPhoneCallRecord.getExternalCallId());
        if (sourceCallRecord != null && StringUtils.isBlank(sourceCallRecord.getCallId())) {
            workPhoneCallRecordMapper.deleteByPrimaryKey(sourceCallRecord.getId());
        }
        workPhoneCallRecordBoRepository.updateByCallId(workPhoneCallRecord);
        // 发送消息
        WorkPhoneCallRecordResultMsg callRecordResultMsg = workPhoneCallRecordStructMapper.mapCallRecordResultMsg(workPhoneCallRecord);
        callRecordResultMsg.setRecordFileUrl(null);
        //如果是电销发送电销话务回调消息
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            WorkPhoneCallRecord existWorkPhoneCallRecord = workPhoneCallRecordBoRepository.getWorkPhoneCallRecordByCallId(callRecordResultMsg.getCallId());
            if ("已接通".equals(existWorkPhoneCallRecord.getRingingResult()) && (existWorkPhoneCallRecord.getCallType() == null || existWorkPhoneCallRecord.getCallTime() == null || existWorkPhoneCallRecord.getAnswerTime() == null ||
                    existWorkPhoneCallRecord.getEndTime() == null || StringUtils.isAnyBlank(existWorkPhoneCallRecord.getCallId(), existWorkPhoneCallRecord.getRingingResult(), existWorkPhoneCallRecord.getTalkLength()))) {
                log.warn("已接通工作手机回调数据缺失不发送消息[{}]", JSON.toJSONString(existWorkPhoneCallRecord));
                return;
            }
            workPhoneProducer.sendDxWorkPhoneCallbackMsg(existWorkPhoneCallRecord);
        } else {
            workPhoneProducer.sendCallRecordResultMsg(callRecordResultMsg);
        }
    }

    /**
     * 根据callId查询电话流水
     *
     * @param req
     * @return
     */
    private List<WorkPhoneCallRecordVo> listWorkPhoneCallRecordVo(WorkPhoneCallRecordQueryReq req) {
        // 通过报文网关去供应商处查询电话流水
        WorkPhoneCallRecordQueryResp resp = null;
        try {
            resp = collectionGatewayAdaptor.sendMsg(AO_CHUANG.getDesc(), WORK_PHONE_CALL_RECORD_QUERY, JSON.toJSONString(req), WorkPhoneCallRecordQueryResp.class);
        } catch (Exception e) {
            log.warn("通过报文网关查询电话流水异常，callId:{}", req.getCallId(), e);
        }
        if (resp == null || CollectionUtils.isEmpty(resp.getResult())) {
            log.warn("通过报文网关查询电话流水返回为空，callId:{}", req.getCallId());
            return null;
        }
        return resp.getResult();
    }


}
