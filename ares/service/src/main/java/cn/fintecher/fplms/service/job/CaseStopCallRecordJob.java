package cn.fintecher.fplms.service.job;


import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.service.utils.SFTPUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author admin
 */
@Slf4j
@JobInfo
@Component
public class CaseStopCallRecordJob extends JobExecutor {

    private static final Logger logger = LoggerFactory.getLogger(CaseStopCallRecordJob.class);

    @Autowired
    private SFTPUtils sFTPUtils;



    @Override
    public JobResult execute(String externalData) {
        logger.info("开始执行预测外呼未拨通补充流水job,{}", ZwDateUtil.getDateTime());
        //根据指定名称获取指定文件
        SimpleDateFormat telTime = new SimpleDateFormat("yyyyMMdd");
        // Sftp下载路径
        String sftpPath ;
        if (StringUtils.isNotBlank(externalData)) {
            JSONObject jsonObject = JSONObject.parseObject(externalData);
            sftpPath = String.format("/home/boshsftp/pds/nconrcds/%s/", jsonObject.get("date"));
        }else {
            sftpPath = String.format("/home/boshsftp/pds/nconrcds/%s/", telTime.format(new Date()));
        }
        try {
            sFTPUtils.connect();
            sFTPUtils.readFirstLoadFile(sftpPath);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("预测外呼未拨通补充流水job读取ftp文件异常,sftp地址:{} ", sftpPath, e);
        } finally {
            sFTPUtils.disconnect();
        }
        logger.info("结束预测外呼未拨通补充流水job,{}", ZwDateUtil.getDateTime());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
