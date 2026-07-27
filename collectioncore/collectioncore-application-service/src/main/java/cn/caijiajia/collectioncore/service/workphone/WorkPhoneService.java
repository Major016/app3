package cn.caijiajia.collectioncore.service.workphone;

import cn.caijiajia.collectioncore.common.req.*;
import cn.caijiajia.collectioncore.common.resp.*;
import cn.caijiajia.collectioncore.config.configuration.AcTenantSecretConf;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.PcPhoneMsgStructMapper;
import cn.caijiajia.collectioncore.config.structmap.PcPhoneRecordingStructMapper;
import cn.caijiajia.collectioncore.config.structmap.WorkPhoneCallRecordStructMapper;
import cn.caijiajia.collectioncore.domain.constants.DistributedConstants;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.domain.enums.WorkPhoneShutdownOrRestartEnum;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.WorkPhoneShutdownOrRestartRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcAccountMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcCallRecordingMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pgsql.PcPhoneMsgMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneMsg;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.PcPhoneRecording;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.workphone.WorkPhoneShutdownOrRestartRecord;
import cn.caijiajia.collectioncore.repository.WorkPhoneCallRecordBoRepository;
import cn.caijiajia.collectioncore.service.gateway.CollectionGatewayAdaptor;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.contactinfrastructure.feignclient.CloudWorkPhoneFeignClient;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.domain.enums.AiChannelApiEnum.*;
import static cn.caijiajia.collectioncore.domain.enums.ChannelEnum.AO_CHUANG;

@Service
@Slf4j
public class WorkPhoneService {

    @Autowired
    private CollectionGatewayAdaptor collectionGatewayAdaptor;

    @Resource
    private WorkPhoneCallRecordStructMapper workPhoneCallRecordStructMapper;

    @Resource
    private WorkPhoneCallRecordMapper workPhoneCallRecordMapper;

    @Resource
    private DistributedLock distributedLock;

    @Resource
    private WorkPhoneCallRecordBoRepository workPhoneCallRecordBoRepository;

    @Resource
    private WorkPhoneShutdownOrRestartRecordMapper restartRecordMapper;

    @Autowired
    private PcPhoneMsgMapper pcPhoneMsgMapper;
    @Resource
    private PcAccountMapper pcAccountMapper;
    @Autowired
    private PcCallRecordingMapper pcCallRecordingMapper;

    @Autowired
    private PcPhoneMsgStructMapper pcPhoneMsgStructMapper;

    @Autowired
    private PcPhoneRecordingStructMapper pcPhoneRecordingStructMapper;

    @Autowired
    private CloudWorkPhoneFeignClient cloudWorkPhoneFeignClient;

    @Autowired
    private Configs configs;

    /**
     * 外呼发起
     *
     * @param workPhoneCallReq 请求体
     * @return 奥创taskId
     */
    public String call(WorkPhoneCallReq workPhoneCallReq) {
        distributedLock.lock(DistributedConstants.WORK_PHONE_CALL_LOCK + workPhoneCallReq.getCallId());
        try {
            if (TenantEnum.TENANT_DX.getCode().equals(workPhoneCallReq.getTenant())) {
                ParameterThreadLocal.setTenantCode(TenantEnum.TENANT_DX.getCode());
                String dxAppSecret = configs.getTenantSecretConf().get(workPhoneCallReq.getTenant()).getAppSecret();
                if (StringUtils.isEmpty(dxAppSecret)) {
                    log.warn("dxAppSecret is null");
                    return "";
                }
                String dxAccountName = configs.getTenantSecretConf().get(workPhoneCallReq.getTenant()).getAccountName();
                if (StringUtils.isEmpty(dxAccountName)) {
                    log.warn("dxAccountName is null");
                    return "";
                }
                workPhoneCallReq.setAppSecret(dxAppSecret);
                workPhoneCallReq.setAccountName(dxAccountName);
            }
            if (workPhoneCallRecordBoRepository.countByCallId(workPhoneCallReq.getCallId()) > 0) {
                return "";
            }
            // 调用接口外呼
            String channel = workPhoneCallReq.getChannel();
            // 转换 simSlot(1/2) 为 slotIndex(0/1) 以适配奥创 API
            Integer simSlot = workPhoneCallReq.getSimSlot();
            if (simSlot != null && simSlot >= 1 && simSlot <= 2) {
                workPhoneCallReq.setSimSlot(simSlot - 1);
            }
            String req = JSON.toJSONString(workPhoneCallReq);
            WorkPhoneCallResp callResp = collectionGatewayAdaptor.sendMsg(channel, WORK_PHONE_CALL_SEND, req, WorkPhoneCallResp.class);
            // 记录电话流水
            WorkPhoneCallRecord workPhoneCallRecord = workPhoneCallRecordStructMapper.mapCallRecord(workPhoneCallReq);
            workPhoneCallRecord.setCallMode(2);
            workPhoneCallRecord.setWorkPhoneTaskId(callResp.getTaskId());
            workPhoneCallRecordMapper.save(workPhoneCallRecord);
            return callResp.getTaskId();
        } catch (Exception e) {
            JSONObject messageObject = JSON.parseObject(e.getMessage());
            JSONObject developerMessage = messageObject.getJSONObject("developerMessage");
            if (Objects.isNull(developerMessage)) {
                throw new CjjClientException(500, "系统异常");
            }
            JSONObject childDeveloperMessage = developerMessage.getJSONObject("developerMessage");
            if (Objects.isNull(childDeveloperMessage)) {
                throw new CjjClientException(500, "系统异常");
            }
            throw new CjjClientException(childDeveloperMessage.getInteger("code"), childDeveloperMessage.getString("msg"));
        } finally {
            distributedLock.unlock(DistributedConstants.WORK_PHONE_CALL_LOCK + workPhoneCallReq.getCallId());
        }
    }


    public void msg(WorkPhoneMsgReq workPhoneMsgReq) {
        //迁移到新接口
        cn.caijiajia.contactinfrastructure.common.req.WorkPhoneMsgReq req = cn.caijiajia.contactinfrastructure.common.req.WorkPhoneMsgReq.builder()
                .msgId(workPhoneMsgReq.getMsgId())
                .msgContent(workPhoneMsgReq.getMsgContent())
                .phones(workPhoneMsgReq.getPhones())
                .deviceId(workPhoneMsgReq.getDeviceId())
                .uid(workPhoneMsgReq.getUid())
                .simSlot(workPhoneMsgReq.getSimSlot())
                .build();
        cloudWorkPhoneFeignClient.workPhoneMsgSend(req);
    }

    public ResultDto shutdownOrRestart(WorkPhoneShutdownOrRestartReq shutdownOrRestartReq) {
        String req = JSON.toJSONString(shutdownOrRestartReq);
        //关机
        if (shutdownOrRestartReq.getType().equals(WorkPhoneShutdownOrRestartEnum.SHUTDOWN.name())) {
            String taskId = null;
            try {
                taskId = collectionGatewayAdaptor.sendMsg(AO_CHUANG.getDesc(), WORK_PHONE_SHUTDOWN, req, String.class);
            } catch (Exception e) {
                //失败了不落taskid 需发消息给ares状态视为失败
                WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder().
                        bizId(shutdownOrRestartReq.getBizId()).type(shutdownOrRestartReq.getType()).build();
                restartRecordMapper.save(workPhoneShutdownOrRestartRecord);
                log.warn("调用供应商异常", e);
                return new ResultDto(201, "FAIL");
            }
            WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder().
                    bizId(shutdownOrRestartReq.getBizId()).taskId(taskId)
                    .type(shutdownOrRestartReq.getType()).build();
            restartRecordMapper.save(workPhoneShutdownOrRestartRecord);
        } else {
            String taskId;
            try {
                taskId = collectionGatewayAdaptor.sendMsg(AO_CHUANG.getDesc(), WORK_PHONE_RESTART, req, String.class);
            } catch (Exception e) {
                //失败了不落taskid 需发消息给ares状态视为失败
                WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder().
                        bizId(shutdownOrRestartReq.getBizId()).type(shutdownOrRestartReq.getType()).build();
                restartRecordMapper.save(workPhoneShutdownOrRestartRecord);
                log.warn("调用供应商异常", e);
                return new ResultDto(201, "FAIL");
            }
            WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder().
                    bizId(shutdownOrRestartReq.getBizId()).taskId(taskId)
                    .type(shutdownOrRestartReq.getType()).build();
            restartRecordMapper.save(workPhoneShutdownOrRestartRecord);
        }
        return new ResultDto();
    }

    public void shutdownOrRestart(List<String> deviceIds, String shutdownOrRestartType) {
        for (String deviceId : deviceIds) {
            //关机
            if (shutdownOrRestartType.equals(WorkPhoneShutdownOrRestartEnum.SHUTDOWN.name())) {
                WorkPhoneDeviceIdReq workPhoneDeviceIdReq = WorkPhoneDeviceIdReq.builder().deviceId(deviceId).build();
                String req = JSON.toJSONString(workPhoneDeviceIdReq);
                String taskId = null;
                try {
                    taskId = collectionGatewayAdaptor.sendMsg(AO_CHUANG.getDesc(), WORK_PHONE_SHUTDOWN, req, String.class);
                } catch (Exception e) {
                    WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder().
                            type(shutdownOrRestartType).deviceId(deviceId).build();
                    restartRecordMapper.save(workPhoneShutdownOrRestartRecord);
                    log.warn("调用供应商异常", e);
                    continue;
                }
                WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder()
                        .taskId(taskId).deviceId(deviceId).type(shutdownOrRestartType).build();
                restartRecordMapper.save(workPhoneShutdownOrRestartRecord);
            } else {
                WorkPhoneDeviceIdReq workPhoneDeviceIdReq = WorkPhoneDeviceIdReq.builder().deviceId(deviceId).build();
                String req = JSON.toJSONString(workPhoneDeviceIdReq);
                String restartTaskId = null;
                try {
                    restartTaskId = collectionGatewayAdaptor.sendMsg(AO_CHUANG.getDesc(), WORK_PHONE_RESTART, req, String.class);
                } catch (Exception e) {
                    WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder().
                            type(shutdownOrRestartType).deviceId(deviceId).build();
                    restartRecordMapper.save(workPhoneShutdownOrRestartRecord);
                    log.warn("调用供应商异常", e);
                    continue;
                }
                WorkPhoneShutdownOrRestartRecord workPhoneShutdownOrRestartRecord = WorkPhoneShutdownOrRestartRecord.builder().taskId(restartTaskId)
                        .type(shutdownOrRestartType).deviceId(deviceId).build();
                restartRecordMapper.save(workPhoneShutdownOrRestartRecord);
            }
        }
    }

    /**
     * http://wiki.caijj.net/pages/viewpage.action?pageId=267798043
     *
     * @param phone
     * @return
     */
    public String replyCount(String phone) {
        Date date = new Date();
        Date startOfDay = DateUtil.getStartOfDay(date);
        Date endOfDay = DateUtil.getEndOfDay(date);
        List<PcPhoneMsg> phoneMsgList = pcPhoneMsgMapper.listByPhoneAndTime(startOfDay.getTime(), endOfDay.getTime(), phone);
        log.info("phoneMsgList:{}", JSON.toJSONString(phoneMsgList));
        if (CollectionUtils.isEmpty(phoneMsgList)) {
            log.info("date：{}日无phone:{}短信沟通记录", DateUtil.convertDateToStr(date, DateUtil.DATE_FORMAT), phone);
            return "-1";
        }
        long lastRepayTime = 0;
        for (PcPhoneMsg phoneMsg : phoneMsgList) {
            //已经降序排序的，取第一个
            if (!phoneMsg.isSend()) {
                lastRepayTime = phoneMsg.getSendOrReceiveDate();
                break;
            }
        }
        if (lastRepayTime == 0) {
            log.info("date：{}日phone:{}没有客户回复的短信", DateUtil.convertDateToStr(date, DateUtil.DATE_FORMAT), phone);
            return "-1";
        }
        long finalLastRepayTime = lastRepayTime;
        long count = phoneMsgList.stream().filter(record -> finalLastRepayTime < record.getSendOrReceiveDate() && record.isSend()).count();
        return String.valueOf(count);

    }

    /**
     * 根据当前日期和指定的主叫号码、被叫号码，查询今日的通话记录。
     *
     * @param anis dnis 主叫号码列表，用于筛选通话记录。
     * @return 返回今日符合条件的通话记录列表。
     */
    public List<PcPhoneMsgResp> getPhoneMsgList(List<String> anis, List<String> dnis) {
        // 获取当前日期和时间
        Date date = new Date();
        // 获取今天的零点，用于确定查询的起始时间
        Date startOfDay = DateUtil.getStartOfDay(date);
        // 根据今天的零点、主叫号码列表和被叫号码列表，查询通话记录
        List<PcPhoneMsg> phoneMsgList = pcPhoneMsgMapper.listByPhoneAndNow(startOfDay.getTime(), anis, dnis);
        // 返回查询结果
        if (CollectionUtils.isEmpty(phoneMsgList)) {
            return null;
        }
        return phoneMsgList.stream().map(item -> pcPhoneMsgStructMapper.mapToResp(item)
        ).collect(Collectors.toList());
    }

    /**
     * 根据电话号码列表获取电话信息列表。
     *
     * @param anis 主叫号码列表，用于筛选通话记录。
     * @param dnis 被叫号码列表，用于筛选通话记录。
     * @return 返回查询到的电话信息列表，列表中每个元素包含特定电话号码的相关信息。
     */
    public List<PcPhoneRecordingResp> getPhoneCallList(List<String> anis, List<String> dnis) {
        // 获取当前日期和时间
        Date date = new Date();
        // 获取今天的零点，用于确定查询的起始时间
        Date startOfDay = DateUtil.getStartOfDay(date);
        // 根据今天的零点、主叫号码列表和被叫号码列表，查询通话记录
        List<PcPhoneRecording> phoneList = pcCallRecordingMapper.getRecordingByPhone(startOfDay.getTime(), anis, dnis);
        // 返回查询结果
        // 返回查询结果
        if (CollectionUtils.isEmpty(phoneList)) {
            return null;
        }
        return phoneList.stream().map(item -> pcPhoneRecordingStructMapper.mapToResp(item)
        ).collect(Collectors.toList());
    }

    /**
     * 查询工作手机通话记录
     *
     * @param uid       uid
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 列表<工作电话记录>
     */
    public List<WorkPhoneCallRecordResp> queryCallRecords(String uid, Date startDate, Date endDate) {
        if (StringUtils.isBlank(uid)) {
            throw new CjjClientException(422, "uid不能为空");
        }
        Condition<WorkPhoneCallRecord> condition = new Condition<>(WorkPhoneCallRecord.class);
        if (StringUtils.isNotBlank(uid)) {
            condition.and().andEqual(WorkPhoneCallRecord::getUid, uid);
        }
        if (Objects.nonNull(startDate)) {
            condition.and().andGreaterThanEqual(WorkPhoneCallRecord::getUpdatedAt, startDate);
        }
        if (Objects.nonNull(endDate)) {
            condition.and().andLessThanEqual(WorkPhoneCallRecord::getUpdatedAt, endDate);
        }
        List<WorkPhoneCallRecord> workPhoneCallRecordList = workPhoneCallRecordMapper.findAllByConditionHints(condition, new Hints().addSort("updated_at", Direction.DESC));
        if (CollectionUtils.isEmpty(workPhoneCallRecordList)) {
            return Lists.newArrayList();
        }
        return workPhoneCallRecordList.stream().map(item -> workPhoneCallRecordStructMapper.mapWorkPhoneCallRecordResp(item)).collect(Collectors.toList());
    }

    public String loadTenantByTenantId(String tenantId) {
        String tenant = "";
        Map<String, AcTenantSecretConf> tenantSecretConf = configs.getTenantSecretConf();
        if (tenantSecretConf != null) {
            for (Map.Entry<String, AcTenantSecretConf> entry : tenantSecretConf.entrySet()) {
                AcTenantSecretConf tenantInfo = entry.getValue();
                if (tenantId.equals(tenantInfo.getTenantId())) {
                    tenant = entry.getKey();
                    break;
                }
            }
        }
        return tenant;
    }

    /**
     * 统计当日工作手机发送的短信计费
     *
     * @param req req
     * @return long
     */
    public WorkPhoneSmsCountResp getWorkPhoneSmsTodayCount(WorkPhoneSmsCountReq req) {
        String devicePhone = req.getDevicePhone();
        String userName = req.getUserName();
        // 查询账号
        String accountId = null;
        if (StringUtils.isNotBlank(userName)) {
            accountId = pcAccountMapper.selectAccountIdByUserName(userName);
        }
        // 今日
        Date date = new Date();
        long startOfDay = DateUtil.getStartOfDay(date).getTime();
        Long count;
        if (StringUtils.isBlank(accountId)) {
            // 仅通过SIM卡号查询
            count = pcPhoneMsgMapper.countByDevicePhone(startOfDay, devicePhone);
        } else {
            // 通过SIM卡号、账号查询
            count = pcPhoneMsgMapper.countByDevicePhoneOrCreateBy(startOfDay, devicePhone, accountId);
        }
        // 返回
        WorkPhoneSmsCountResp resp = new WorkPhoneSmsCountResp();
        resp.setCount(count == null ? "0" : count.toString());
        return resp;
    }
}
