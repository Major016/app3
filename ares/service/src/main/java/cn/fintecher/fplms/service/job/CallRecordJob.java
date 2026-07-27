package cn.fintecher.fplms.service.job;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.enums.CallRecordType;
import cn.fintecher.fplms.common.enums.CallServiceType;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.entity.domain.PlcCallRecord;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.config.SwitchConfigs;
import cn.fintecher.fplms.service.job.sendmessage.MoreInformation;
import cn.fintecher.fplms.service.job.sendmessage.PushQualityMsg;
import cn.fintecher.fplms.service.producer.CjjRabbitConstants;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.repository.PlcCallRecordReposittory;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.CallRecordService;
import cn.fintecher.fplms.service.utils.HttpUtil;
import cn.fintecher.fplms.service.utils.RecordingConversionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.netty.util.internal.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * The type Call record job.
 *
 * @Author tzl
 * @Date 2021 /7/23 13:38
 * @Desc
 */
@Slf4j
@JobInfo
@Component
public class CallRecordJob extends JobExecutor {

    private static final Logger logger = LoggerFactory.getLogger(CallRecordJob.class);

    @Autowired
    private PlcCallRecordReposittory plcCallRecordReposittory;

    @Value("${yixun.luyindiz}")
    private String luyingdiz;

    @Value("${ares.collection.record.file.ossDirectory}")
    private String ossDirectory;

    /**    @Value("${yixun_luyindiz_ivrhandletype}")
    private String ivrHandleType;*/

    @Autowired
    private Configs configs;

    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;



    @Autowired
    private CaseInfoRepository caseInfoRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private CallRecordService callRecordService;

    @Resource(name = "yixunRecordFileTaskExecutor")
    private ThreadPoolTaskExecutor yixunRecordFileTaskExecutor;
    @Override
    public JobResult execute(String externalData) {
        logger.info("开始拿取url,{}", ZwDateUtil.getDateTime());
        List<PlcCallRecord> plcCallRecords = new ArrayList<>();
        String[] typeArr = new String[]{"2","3","6","7","8","9","20","11"};
        List<String> findType = Arrays.asList(typeArr);
        Integer findNum = configs.getCallRecordFileNumber();
        Integer historyCallRecordDay = configs.getHistoryCallRecordDay();
        logger.info("FindType:{}", findType);
        String key = Constants.CALLRECORD_URL_REDIS + "-maxId-url";
        String oldMaxId = String.valueOf(jacksonObjectRedisTemplate.opsForValue().get(key));
        logger.info("录音地址-url当前缓存最大id:{}", oldMaxId);
        Integer redisDays = configs.getCallRecordCompensateRedisExpire();
        if (StringUtils.isBlank(oldMaxId)||"null".equals(oldMaxId)) {
            oldMaxId="0";
        }
        if("0".equals(oldMaxId)){
            plcCallRecords = plcCallRecordReposittory.calluuidsNoId(findType, findNum, historyCallRecordDay);
        }else{
            plcCallRecords = plcCallRecordReposittory.calluuids(findType, findNum, historyCallRecordDay, Long.parseLong(oldMaxId));
        }
//        plcCallRecords = plcCallRecordReposittory.calluuids(findType, findNum, historyCallRecordDay, Long.parseLong(oldMaxId));
        if(plcCallRecords.size() < findNum){
            jacksonObjectRedisTemplate.opsForValue().set(key, "0", redisDays, TimeUnit.DAYS);
        }else{
            Long maxId = plcCallRecords.stream().map(PlcCallRecord::getId).max(Long::compareTo).get();
            jacksonObjectRedisTemplate.opsForValue().set(key, String.valueOf(maxId), redisDays, TimeUnit.DAYS);
        }

        CountDownLatch latch = new CountDownLatch(plcCallRecords.size());
        logger.info("size:{}",plcCallRecords.size());
        for (PlcCallRecord plcCallRecord : plcCallRecords) {
            try{
                yixunRecordFileTaskExecutor.execute(() -> pullRecordFileUrl(plcCallRecord.getConnId()));
            }catch (Exception e){
                log.warn("录音地址补偿异常:{}",plcCallRecord,e);
            }finally {
                latch.countDown();
            }
        }
        try {
            latch.await();
        } catch (InterruptedException e) {
            log.error("录音地址补偿异常:{}",plcCallRecords,e);
        }
        logger.info("结束拿取url,{}", ZwDateUtil.getDateTime());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * Pull record file url.
     *
     * @param connId the conn id
     */
    public void pullRecordFileUrl(String connId) {
        PlcCallRecord plcCallRecord = plcCallRecordReposittory.findPlcCallRecordByConnId(connId);
        if(plcCallRecord==null){
            return;
        }
        logger.info("补偿前calluuid:{}",plcCallRecord.getCallUuid());
        String s = HttpUtil.httpGet(luyingdiz+ plcCallRecord.getCallUuid(), "ops", "ops");
        logger.info("录音地址补偿后数据:{}",s);
        JSONObject jsonObject = JSON.parseObject(s);
        // 保存URL
        try{
            extracted(plcCallRecord, s, jsonObject);
        }catch (Exception e){
            log.warn("录音地址补偿异常:{}",plcCallRecord,e);
        }
    }

    private void extracted( PlcCallRecord plcCallRecord, String s, JSONObject jsonObject) {
        if (!StringUtil.isNullOrEmpty(s) && jsonObject.getIntValue("statusCode") == 0) {
            JSONArray mediaJson = jsonObject.getJSONObject("recording").getJSONArray("mediaFiles");
            for (int i = 0; i < mediaJson.size(); i++) {
                JSONObject jsonObject1 = mediaJson.getJSONObject(i);
                JSONObject jsonObject2 = jsonObject1.getJSONObject("originalMediaDescriptor");
                logger.info("ivrHandleType:{}", jsonObject1.getString("ivrprofile"));
                // 指定某种类型的保存
                String ivrHandleType = configs.getIvrHandleType();
                if (ivrHandleType.equals(jsonObject1.getString("ivrprofile"))){
                    String url = jsonObject2.getString("path");
                    if (url.length()>0) {
                        plcCallRecord.setRecordFileUrl(ossDirectory + RecordingConversionUtil.ossDirectoryToOSSPath(url.trim()));
                        plcCallRecord.setUpdatedAt(new Date());
                        plcCallRecordReposittory.save(plcCallRecord);
                        callRecordService.sendMqByRecordFileUrlCallBack(plcCallRecord, CallServiceType.GENESYS.getCode());
                    }
                }
            }
        }
    }



}
