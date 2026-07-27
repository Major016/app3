package cn.caijiajia.collectioncore.service.workphone.strategy.impl;

import cn.caijiajia.collectioncore.common.req.WorkPhoneCallRecordQueryReq;
import cn.caijiajia.collectioncore.common.resp.WorkPhoneCallRecordQueryResp;
import cn.caijiajia.collectioncore.common.vo.TenantWorkPhoneCallRecordVo;
import cn.caijiajia.collectioncore.common.vo.WorkPhoneCallRecordVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.producer.WorkPhoneProducer;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.service.workphone.strategy.CompletionCallRecordStrategy;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum.WORK_PHONE_CALL_RECORD_QUERY;
import static cn.caijiajia.collectioncore.domain.enums.ChannelEnum.AO_CHUANG;


/**
 * @author sukailiang
 * @date 2025/06/18
 * description: 奥创话务回调补偿byDate
 */
@Service("completionCallRecordByDateStrategyImpl")
@Slf4j
public class CompletionCallRecordByDateStrategyImpl implements CompletionCallRecordStrategy<TenantWorkPhoneCallRecordVo> {


    @Resource(name = "workPhoneTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;


    @Autowired
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;

    @Resource
    private WorkPhoneCallRecordStructMapper workPhoneCallRecordStructMapper;

    @Autowired
    private WorkPhoneProducer workPhoneProducer;

    @Autowired
    private Configs configs;

    @Override
    public void execute(String executeData) {
        Date from = Date.from(LocalDate.now().minusDays(1L).atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date to = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        String tenant = "";
        if (StringUtils.isNotBlank(executeData)) {
            String[] dates = executeData.split(",");
            if (dates.length == 1 || dates.length == 3) {
                tenant = dates[0];
            }
            if (dates.length == 2) {
                from = DateUtils.parseDateTime(dates[0], DateUtils.YMDHMS2);
                to = DateUtils.parseDateTime(dates[1], DateUtils.YMDHMS2);
            }
            if (dates.length == 3) {
                from = DateUtils.parseDateTime(dates[1], DateUtils.YMDHMS2);
                to = DateUtils.parseDateTime(dates[2], DateUtils.YMDHMS2);
            }
        }
        // 查询工作手机电话流水
        WorkPhoneCallRecordQueryReq req = WorkPhoneCallRecordQueryReq.builder()
                .from(from)
                .to(to)
                .build();
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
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
        List<WorkPhoneCallRecordVo> workPhoneCallRecordVos = listWorkPhoneCallRecordVo(req);
        if (CollectionUtils.isEmpty(workPhoneCallRecordVos)) {
            return;
        }
        // 更新或保存数据库
        String finalTenant = tenant;
        workPhoneCallRecordVos.forEach(e -> taskExecutor.execute(() -> completion(TenantWorkPhoneCallRecordVo.builder().tenant(finalTenant).workPhoneCallRecordVo(e).build())));
    }


    @Override
    public void completion(TenantWorkPhoneCallRecordVo tenantWorkPhoneCallRecordVo) {
        String tenant = tenantWorkPhoneCallRecordVo.getTenant();
        if (TenantEnum.TENANT_DX.getCode().equals(tenant)) {
            ParameterThreadLocal.setTenantCode(TenantEnum.TENANT_DX.getCode());
        }
        WorkPhoneCallRecordVo workPhoneCallRecordVo = tenantWorkPhoneCallRecordVo.getWorkPhoneCallRecordVo();
        WorkPhoneCallRecord callRecord = workPhoneCallRecordStructMapper.mapCallRecord(workPhoneCallRecordVo);
        callRecord.setCallMode(2);
        // 更新或新增流水
        workPhoneCallRecordBoRepository.saveOrUpdateCallRecord(callRecord);
        //发电话流水结果消息
        if (StringUtils.isBlank(workPhoneCallRecordVo.getCallId())) {
            return;
        }
        WorkPhoneCallRecordResultMsg callRecordResultMsg = workPhoneCallRecordStructMapper.mapCallRecordResultMsg(callRecord);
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
     * 根据日期查询电话流水
     *
     * @param req
     * @return
     */
    private List<WorkPhoneCallRecordVo> listWorkPhoneCallRecordVo(WorkPhoneCallRecordQueryReq req) {
        WorkPhoneCallRecordQueryResp resp = null;
        try {
            resp = collectionGatewayAdaptor.sendMsg(AO_CHUANG.getDesc(), WORK_PHONE_CALL_RECORD_QUERY, JSON.toJSONString(req), WorkPhoneCallRecordQueryResp.class);
        } catch (Exception e) {
            log.error("通过报文网关查询电话流水异常，e", e);
        }
        if (resp == null || CollectionUtils.isEmpty(resp.getResult())) {
            log.warn("通过报文网关查询电话流水记录为空");
            return null;
        }
        return resp.getResult();
    }
    /**
     * 主方法 - 用于测试日期计算逻辑
     * <p>
     * 计算并打印昨天零点（包含）到今天零点（不包含）的时间范围。
     * 该方法主要用于验证时间边界计算的正确性。
     * </p>
     *
     * @param args 命令行参数数组（未使用）
     */
    public static void main(String[] args) {
        Date from = Date.from(LocalDate.now().minusDays(1L).atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date to = Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
        System.out.println(from);
        System.out.println(to);
    }
}
