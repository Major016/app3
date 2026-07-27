package cn.fintecher.fplms.service.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.domain.QPlcCallRecord;
import cn.fintecher.fplms.service.config.Configs;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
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
public class CallRecordCompensatorJob extends JobExecutor{
    private static Logger logger = LoggerFactory.getLogger(CallRecordCompensatorJob.class);
    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;
    @Autowired
    private PlcCallRecordServer plcCallRecordServer;
    @Value("${yixun.bucangdiz}")
    private String buchangdiz;
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;
    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        logger.info("开始补偿,{}", ZwDateUtil.getDateTime());
        List<PlcCallRecord> callids = new ArrayList<>();
        Integer findNum = configs.getCallRecordCompensateNumber();

        /** String key = simpleDateFormat.format(new Date()) + "-maxId-call";
         SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
         */
        String key = Constants.CALLRECORD_OUTCALL_REDIS + "-maxId-call-callid";
        //获取id
        String oldMaxId = String.valueOf(jacksonObjectRedisTemplate.opsForValue().get(key));

        Integer callUuidRecordDay = configs.getCallUuidRecordDay();
        Integer redisDays = configs.getCallRecordCompensateRedisExpire();

        logger.info("callid-当前缓存最大id:{}", oldMaxId);
        if (StringUtils.isBlank(oldMaxId)||"null".equals(oldMaxId)) {
            oldMaxId="0";
            jacksonObjectRedisTemplate.opsForValue().set(key, "0", redisDays, TimeUnit.DAYS);
        }

        callids = plcCallRecordReposittory.plcCallRecords(Long.parseLong(oldMaxId),findNum,callUuidRecordDay);
        if(callids.size() < findNum){
            jacksonObjectRedisTemplate.opsForValue().set(key, "0", redisDays, TimeUnit.DAYS);
        }else{
            Long maxId = callids.stream().map(PlcCallRecord::getId).max(Long::compareTo).get();
            jacksonObjectRedisTemplate.opsForValue().set(key, String.valueOf(maxId), redisDays, TimeUnit.DAYS);
        }


        JSONObject jsonObject = new JSONObject();
        JSONArray list = new JSONArray();
        ModifyCallRecordRequest modifyCal;
        for (PlcCallRecord plcCallRecord : callids) {
            list.add(plcCallRecord.getCallId());
        }
        logger.info("补偿前callid:{}",list);
        jsonObject.put("verifyList", list);
        jsonObject.put("verifyType","callId");
        String s = HttpUtil.doPostJson(buchangdiz, jsonObject.toJSONString());
        logger.info("补偿后数据:{}",s);
        JSONObject jsonObjectt = JSON.parseObject(s);
        if (!StringUtil.isNullOrEmpty(s) &&  "0".equals(jsonObjectt.get("status"))) {
            for (int i = 0; i <jsonObjectt.getJSONArray("result").size() ; i++) {
                String ani = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("ani");
                String callAnswerTime = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callAnswerTime");
                String callDialTime = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callDialTime");
                String callDuration = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callDuration");
                String callEndTime = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callEndTime");
                String callId = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callId");
                String callResult = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callResult");
                String callStartTime = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callStartTime");
                String callType = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callType");
                String callUUID = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("callUUID");
                String connId = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("connId");
                String dnis = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("dnis");
                String contId = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("contId");
                String ringDuration = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("ringDuration");
                String userData = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("userData");
                String businessCode = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("inboundBusinessCode");
                String lostCall = jsonObjectt.getJSONArray("result").getJSONObject(i).getString("lostCall");


                list.remove(callId);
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
                Optional<PlcCallRecord> one = plcCallRecordReposittory.findOne(QPlcCallRecord.plcCallRecord.callId.eq(callId));
                PlcCallRecord plcCallRecord = one.get();
                if (null != plcCallRecord) {
                    modifyCal = new ModifyCallRecordRequest();
                    //流水id
                    modifyCal.setCallId(callId);
                    //亿讯uuid
                    modifyCal.setCallUUID(callUUID);
                    //亿讯connid
                    modifyCal.setConnId(connId);
                    //呼叫类型
                    modifyCal.setCallType(callType);
                    //主叫号码
                    modifyCal.setAni(ani);
                    //被叫号码
                    modifyCal.setDnis(dnis);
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
                    modifyCal.setContId("".equals(contId)?null:Long.parseLong(contId));
                    modifyCal.setUserData(userData);
                    modifyCal.setBusinessCode(businessCode);
                    modifyCal.setLostCall(lostCall);
                    logger.info("补偿callid:{}",modifyCal);
                    plcCallRecordServer.callinfo(modifyCal);
                }
            }

        }
        logger.info("结束补偿url,{}", ZwDateUtil.getDateTime());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
