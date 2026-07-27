package cn.fintecher.fplms.service.job;

import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.model.request.YiXunCallRecordReq;
import cn.fintecher.fplms.common.model.response.YiXunCallRecordResp;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.common.vo.YiXunCallRecordVo;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.QPlcCallRecord;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.feign.YiXunFeignClient;
import cn.fintecher.fplms.service.model.request.ModifyCallRecordRequest;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.service.PlcCallRecordServer;
import cn.fintecher.fplms.service.utils.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;
import net.minidev.json.JSONArray;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @Author tzl
 * @Date 2021/7/27 13:57
 * @Desc
 */
@Slf4j
@JobInfo
@Component
public class CallRecordConnIdJob extends JobExecutor {
    private static Logger logger = LoggerFactory.getLogger(CallRecordConnIdJob.class);
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Autowired
    private PlcCallRecordServer plcCallRecordServer;
    @Value("${yixun.bucangdiz}")
    private String buchangdiz;

    @Resource
    private YiXunFeignClient yiXunFeignClient;

    @Autowired
    private Configs configs;

    @Value("${yixun.bucangurl}")
    private String bucangurl;

    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;

    @Override
    public JobResult execute(String externalData) {
        if (configs.getExecuteV2Switch() == 1) {
            return executeV2(externalData);
        }
        logger.info("开始补偿connid,{}", ZwDateUtil.getDateTime());
        List<PlcCallRecord> callids = new ArrayList<>();
        Integer findNum = configs.getCallRecordInfoNumber();
        Integer callUuidRecordDay = configs.getCallUuidRecordDay();

        String key = Constants.CALLRECORD_IUTCALL_REDIS + "-maxId-call-connId";
        Integer redisDays = configs.getCallRecordCompensateRedisExpire();
        //获取id
        String oldMaxId = String.valueOf(jacksonObjectRedisTemplate.opsForValue().get(key));
        logger.info("connid-当前缓存最大id:{}", oldMaxId);
        if (StringUtils.isBlank(oldMaxId)||"null".equals(oldMaxId)) {
            oldMaxId="0";

        }
        callids = plcCallRecordReposittory.plcConnRecords(Long.parseLong(oldMaxId),findNum,callUuidRecordDay);

        if(callids.size() < findNum){
            jacksonObjectRedisTemplate.opsForValue().set(key, "0", redisDays, TimeUnit.DAYS);
        }else{
            Long maxId = callids.stream().map(PlcCallRecord::getId).max(Long::compareTo).get();
            jacksonObjectRedisTemplate.opsForValue().set(key, String.valueOf(maxId), redisDays, TimeUnit.DAYS);
        }

        JSONObject jsonObject = new JSONObject();
        JSONArray list = new JSONArray();
        for (PlcCallRecord plcCallRecord : callids) {
            list.add(plcCallRecord.getConnId());
        }
        jsonObject.put("verifyType", "connid");
        jsonObject.put("verifyList", list);
        logger.info("connid请求前,{}", jsonObject);
        String s = HttpUtil.doPostJson(buchangdiz, jsonObject.toJSONString());
        logger.info("connid请求后,{}", s);
        JSONObject jsonObjectt = JSON.parseObject(s);
        if (!StringUtil.isNullOrEmpty(s) && "0".equals(jsonObjectt.get("status"))) {
            for (int i = 0; i < jsonObjectt.getJSONArray("result").size(); i++) {
                String ani = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("ani");
                String callAnswerTime = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callAnswerTime");
                String callDialTime = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callDialTime");
                String callDuration = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callDuration");
                String callEndTime = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callEndTime");
                String callId = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callId");
                String callType = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callType");
                String callResult = ("2".equals(callType)||"4".equals(callType)) && !jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callResult").equals("-3") ?
                        null : jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callResult");
                if("2".equals(callType)&&StringUtils.isNotBlank(callDuration)){
                    callResult="0";
                }
//                String callResult = null;
                String callStartTime = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callStartTime");

                String callUUID = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callUUID");
                String caseNumber = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("caseNumber");
                String connId = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("connId");
                String contId = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("contId");
                String dnis = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("dnis");
                String ringDuration = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("ringDuration");
                String userData = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("userData");
                String lostCall = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("lostCall");
                String businessCode = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("inboundBusinessCode");

                list.remove(connId);
                Date callDialTime1 = null;
                Date callAnswerTime2 = null;
                Date callEndTime3 = null;
                try {
                    callDialTime1 = ZwDateUtil.getUtilDate(callDialTime, null);
                    callAnswerTime2 = ZwDateUtil.getUtilDate(callAnswerTime, null);
                    callEndTime3 = ZwDateUtil.getUtilDate(callEndTime, null);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                Optional<PlcCallRecord> one = plcCallRecordReposittory.findOne(QPlcCallRecord.plcCallRecord.connId.eq(connId));
                PlcCallRecord plcCallRecord = one.get();
                if (null != plcCallRecord) {
                    ModifyCallRecordRequest modifyCal = new ModifyCallRecordRequest();
                    //流水id
                    modifyCal.setCallId(callId);
                    //亿讯uuid
                    modifyCal.setCallUUID(callUUID);
                    //亿讯connid
                    modifyCal.setConnId(connId);
                    //呼叫类型
                    modifyCal.setCallType(callType);
                    //主叫号码
                    if(StringUtils.isNotBlank(ani)&&ani.length()>11){
                        ani = ani.substring(ani.length()-11);
                    }
                    modifyCal.setAni(ani);
                    //被叫号码
                    modifyCal.setDnis(dnis);
                    modifyCal.setCaseNumber(caseNumber);
                    //外呼结果(0:接通 1：振铃未接 2、关机等
                    modifyCal.setCallResult(callResult);
                    //拨打时间
                    modifyCal.setCallDialTime(callDialTime1);
                    //应答时间
                    modifyCal.setCallAnswerTime(callAnswerTime2);
                    //结束时间+
                    modifyCal.setCallEndTime(callEndTime3);
                    //振铃时长
                    modifyCal.setRingDuration(ringDuration);
                    //通话时长
                    modifyCal.setCallDuration(callDuration);
                    //联系人id
                    modifyCal.setContId("".equals(contId) ? null : Long.parseLong(contId));
                    modifyCal.setUserData(userData);
                    modifyCal.setLostCall(lostCall);
                    modifyCal.setBusinessCode(businessCode);
                    try{
                        plcCallRecordServer.callinfo(modifyCal);
                    }catch (Exception e){
                        log.warn("话务数据补偿:{}",modifyCal,e);
                    }

                }
            }

        }
        logger.info("结束补偿connid,{}", ZwDateUtil.getDateTime());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private JobResult executeV2(String externalData) {
        HttpClientThreadLocal.setRequestUrl(bucangurl);
        // 查询通话记录表call_uuid为空的connId
        List<String> connIds = plcCallRecordReposittory.plcConnRecords();
        // 调用亿讯接口
        YiXunCallRecordReq req = YiXunCallRecordReq.builder().verifyType("connid").verifyList(connIds).build();
        YiXunCallRecordResp yiXunCallRecordResp = null;
        try {
            logger.info("/api/ocs/verify接口请求前,{}", req);
            yiXunCallRecordResp = yiXunFeignClient.listYiXunCallRecords(req);
            logger.info("/api/ocs/verify接口请求后,{}", yiXunCallRecordResp);
        } catch (Exception e) {
            log.error("call yixun error,resp:{}", yiXunCallRecordResp);
        }
        if (yiXunCallRecordResp == null || !"0".equals(yiXunCallRecordResp.getStatus())) {
            log.error("yixun return error,resp:{}", yiXunCallRecordResp);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        // 根据查询回的数据更新通话记录
        List<YiXunCallRecordVo> callRecordVos = yiXunCallRecordResp.getResult();
        callRecordVos.forEach(callRecordVo -> {
            Optional<PlcCallRecord> one = plcCallRecordReposittory.findOne(QPlcCallRecord.plcCallRecord.connId.eq(callRecordVo.getConnId()));
            if (one.isPresent()) {
                ModifyCallRecordRequest modifyCal = new ModifyCallRecordRequest();
                BeanUtils.copyProperties(callRecordVo, modifyCal);
                modifyCal.setContId("".equals(callRecordVo.getContId()) ? null : Long.parseLong(callRecordVo.getContId()));
                plcCallRecordServer.callinfo(modifyCal);
            }
        });
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
