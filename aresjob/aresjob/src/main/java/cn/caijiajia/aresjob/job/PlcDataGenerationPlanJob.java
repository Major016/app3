package cn.caijiajia.aresjob.job;

import cn.caijiajia.aresjob.ares.domain.PlcSyncData;
import cn.caijiajia.aresjob.ares.mapper.PlcSyncDataMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.util.DateCalculate;
import cn.caijiajia.aresjob.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

@JobInfo(jobName = "plcDataGenerationPlanJob")
@Slf4j
public class PlcDataGenerationPlanJob extends JobExecutor {

    @Autowired
    private Configs configs;
    @Autowired
    private PlcSyncDataMapper plcSyncDataMapper;
    @Override
    public JobResult execute(String externalData){
        JSONObject jsonObject = JSON.parseObject(externalData);
        String businessName = jsonObject.getString("businessName");
        Integer syncLevel=jsonObject.getInteger("syncLevel");
        //同步多久之前的数据
        Integer bigTableMinDay=jsonObject.getInteger("minDay");
        if(Objects.isNull(bigTableMinDay)){
            bigTableMinDay=configs.getAresJobBigTableMinDay();
        }
        String cuteType = jsonObject.getString("cuteType");
        if(StringUtils.isBlank(cuteType)){
            cuteType="H";
        }
        //获取前一天的时间
        String stime = DateUtil.convert2Str(DateUtil.addDays(DateUtil.currentDay(),(bigTableMinDay-1)),DateUtil.YMD000);
        //获取当前时间
        String etime = DateUtil.convert2Str(DateUtil.addDays(DateUtil.currentDay(),bigTableMinDay),DateUtil.YMD000);
        List<String> list = DateCalculate.cutDate(cuteType,stime,etime);
        String beginTime = null;
        for(int i=0;i<list.size();i++){
            if(i==0){
                beginTime=list.get(i);
            }else{
                String endTime=list.get(i);
                PlcSyncData plcSyncData = new PlcSyncData();
                plcSyncData.setBeginTime(beginTime);
                plcSyncData.setEndTime(endTime);
                plcSyncData.setSyncStatus("INIT");
                plcSyncData.setSyncLevel(syncLevel);
                plcSyncData.setBusinessName(businessName);
                plcSyncDataMapper.insertSelective(plcSyncData);
                beginTime=list.get(i);
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
