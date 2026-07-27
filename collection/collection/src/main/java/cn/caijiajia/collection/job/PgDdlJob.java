package cn.caijiajia.collection.job;

import cn.caijiajia.collection.service.pgsql.PartitionTableService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * The type Asr push job.
 */
@JobInfo
public class PgDdlJob extends JobExecutor {

    @Autowired
    private PartitionTableService partitionTableService;
    @Override
    public JobResult execute(String externalData) {
        Date now =new Date();
        if(StringUtils.isNotEmpty(externalData)){
            JSONObject jsonObject = JSONObject.parseObject(externalData);
            String type = jsonObject.getString("type");
            if("num".equals(type)){
                int num = jsonObject.getInteger("num");
                now = DateUtil.offsetDay(new Date(), num);
            }else if("fixed".equals(type)){
                now = DateUtil.parse(jsonObject.getString("day"), "yyyy-MM-dd");
            }
        }
        partitionTableService.initPartitionTablesRangeForWeek(now);
        partitionTableService.initPartitionTablesRangeForMonth(now);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

    }
}