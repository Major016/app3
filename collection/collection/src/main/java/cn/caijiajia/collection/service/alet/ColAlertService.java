package cn.caijiajia.collection.service.alet;

import cn.caijiajia.collection.amque.domain.TDailyJobLog;
import cn.caijiajia.collection.amque.domain.TDailyJobLogExample;
import cn.caijiajia.collection.amque.mapper.AmqueMapper;
import cn.caijiajia.collection.amque.mapper.TDailyJobLogMapper;
import cn.caijiajia.collection.bo.alert.daily.report.*;
import cn.caijiajia.collection.configuration.AlertPushEmailConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.*;
import cn.caijiajia.collection.datahub.mapper.*;
import cn.caijiajia.collection.domain.BatchJobStatus;
import cn.caijiajia.collection.domain.BatchJobStatusExample;
import cn.caijiajia.collection.domain.BatchJobStatusKey;
import cn.caijiajia.collection.mapper.BatchJobStatusMapper;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 *
 * @author changyong
 * @date 2020/3/30 | 3:31 PM
 *
 * @Description:
 */
@Component
public class ColAlertService {

    @Autowired
    private TDailyJobLogMapper tDailyJobLogMapper;
    @Autowired
    private BatchJobStatusMapper batchJobStatusMapper;
    @Autowired
    private ColDBatchResultMapper colDBatchResultMapper;

    @Autowired
    private ColFContactInfoMapper colFContactInfoMapper;

    @Autowired
    private ColFOverdueCustomerInfoMapper colFOverdueCustomerInfoMapper;

    private static final String DATETIME_NORMAL = "yyyy-MM-dd HH:mm:ss";

    @Autowired
    private ColFDialerResultMapper colFDialerResultMapper;

    @Autowired
    private ColFOverdueOrderInfoMapper colFOverdueOrderInfoMapper;

    @Autowired
    private ColFCollectionResultMapper colFCollectionResultMapper;
    @Autowired
    private AmqueMapper amqueMapper;

    private static final String DATETIME_DATE = "yyyyMMdd";

    @Autowired
    EmailService emailService;

    @Autowired
    private Configs configs;

    public void collectionAlert() {

        String title = "【监控】催收系统日批报告";

        AlertPushEmailConf alertPushEmailConf = configs.getAlertPushEmail();

        ColReport collectionReport = new ColReport();
        //1、数据流程时间
        List<ColReportTime> reportTimes = Lists.newArrayList();
        //1_1日切完成时间
        Date cutDate = new Date();
        List<String> alertMsgList = Lists.newArrayList();
        String alertMsg = "";

        //1_2数仓数据完成时间
        ColDBatchResultExample example = new ColDBatchResultExample();
        example.createCriteria().andBatNoEqualTo(getBatchNo(cutDate)).andBatTypEqualTo("1").andBatSttEqualTo("0");
        List<ColDBatchResult> colDBatchResults = colDBatchResultMapper.selectByExample(example);
        ColReportTime dataHubTime = new ColReportTime();
        dataHubTime.setType("数仓处理");
        if (CollectionUtils.isEmpty(colDBatchResults)) {
            alertMsg = "数仓数据未完成";
            alertMsgList.add(alertMsg);

        } else {
            dataHubTime.setBeginDate(null);
            dataHubTime.setEndDate(colDBatchResults.get(0).getEtlUpdTim());
        }
        reportTimes.add(dataHubTime);
        //1_3中间表完成时间
        ColReportTime collectionTime = new ColReportTime();
        BatchJobStatusKey batchJobStatusKey = new BatchJobStatusKey(cutDate, "DATA_PROCESS");
        BatchJobStatus collectionJobStatus = batchJobStatusMapper.selectByPrimaryKey(batchJobStatusKey);
        collectionTime.setType("Collection应用处理");
        if (null == collectionJobStatus || !collectionJobStatus.getStatus().equals("DONE")) {
            alertMsg = "collection中间表未完成";
            alertMsgList.add(alertMsg);
        } else {
            collectionTime.setBeginDate(collectionJobStatus.getCreatedAt());
            collectionTime.setEndDate(collectionJobStatus.getUpdatedAt());

        }
        reportTimes.add(collectionTime);
        //1_4奥信日批完成时间

        TDailyJobLogExample tDailyJobLogExample = new TDailyJobLogExample();
        String cutDateString = new DateTime(cutDate).toString(DATETIME_DATE);
        tDailyJobLogExample.createCriteria().andJobBeginDateNumEqualTo(Integer.parseInt(cutDateString)).andJobTypeEqualTo(536L);
        List<TDailyJobLog> beginTDailyJobLogs = tDailyJobLogMapper.selectByExample(tDailyJobLogExample);
        tDailyJobLogExample.clear();
        tDailyJobLogExample.createCriteria().andJobBeginDateNumEqualTo(Integer.parseInt(cutDateString)).andJobTypeEqualTo(538L);
        List<TDailyJobLog> endTDailyJobLogs = tDailyJobLogMapper.selectByExample(tDailyJobLogExample);
        ColReportTime amqueTime = new ColReportTime();
        amqueTime.setType("amque日批处理");
        if (CollectionUtils.isEmpty(beginTDailyJobLogs)) {
            alertMsg = "amque日批未开始";
            alertMsgList.add(alertMsg);
        } else if (CollectionUtils.isEmpty(endTDailyJobLogs)) {
            alertMsg = "amque日批未完成";
            alertMsgList.add(alertMsg);
        } else {
            amqueTime.setBeginDate(beginTDailyJobLogs.get(0).getJobBeginTime());
            amqueTime.setEndDate(endTDailyJobLogs.get(0).getJobFinishedTime());
        }
        reportTimes.add(amqueTime);
        collectionReport.setCollectionReportTimeList(reportTimes);
        //处理数据核对

        String batchNo = getBatchNo(cutDate);
        List<ColReportSum> sumList = Lists.newArrayList();

        ColReportSum customerSum = new ColReportSum();
        customerSum.setType("逾期客户数");
        ColFOverdueCustomerInfoExample customerInfoExample = new ColFOverdueCustomerInfoExample();
        customerInfoExample.createCriteria().andBatNoEqualTo(batchNo);
        int customerInfoCount = colFOverdueCustomerInfoMapper.countByExample(customerInfoExample);
        customerSum.setDatahubSum(customerInfoCount);

        ColReportSum orderSum = new ColReportSum();
        orderSum.setType("逾期订单数");
        ColFOverdueOrderInfoExample orderInfoExample = new ColFOverdueOrderInfoExample();
        orderInfoExample.createCriteria().andBatNoEqualTo(batchNo).andOrdNoIsNotNull();
        int orderInfoCount = colFOverdueOrderInfoMapper.countByExample(orderInfoExample);
        orderSum.setDatahubSum(orderInfoCount);

        ColReportSum contactSum = new ColReportSum();
        contactSum.setType("逾期联系人数");
        ColFContactInfoExample contactInfoExample = new ColFContactInfoExample();
        contactInfoExample.createCriteria().andBatNoEqualTo(batchNo);
        int contactInfoCount = colFContactInfoMapper.countByExample(contactInfoExample);
        contactSum.setDatahubSum(contactInfoCount);

        ColReportSum outColSum = new ColReportSum();
        outColSum.setType("出催订单数");
        ColFCollectionResultExample collectionResultExample = new ColFCollectionResultExample();
        collectionResultExample.createCriteria().andBatNoEqualTo(batchNo);
        int collectionResultCount = colFCollectionResultMapper.countByExample(collectionResultExample);
        outColSum.setDatahubSum(collectionResultCount);

        ColReportSum dialerResultSum = new ColReportSum();
        dialerResultSum.setType("拨打结果数");
        ColFDialerResultExample dialerResultExample = new ColFDialerResultExample();
        dialerResultExample.createCriteria().andBatNoEqualTo(batchNo);
        int dialerResultCount = colFDialerResultMapper.countByExample(dialerResultExample);
        dialerResultSum.setDatahubSum(dialerResultCount);

        BatchJobStatusExample example1 = new BatchJobStatusExample();
        example1.createCriteria().andDateEqualTo(cutDate).andJobTypeNotEqualTo("DATA_PROCESS");
        List<BatchJobStatus> collectionJobStatusList = batchJobStatusMapper.selectByExample(example1);
        for (BatchJobStatus jobStatus : collectionJobStatusList) {
            if ("PROCESS_CONTACT".equals(jobStatus.getJobType())) {
                contactSum.setCollectionSum(jobStatus.getBatchSum());
            }
            if ("PROCESS_CUST_INFO".equals(jobStatus.getJobType())) {
                customerSum.setCollectionSum(jobStatus.getBatchSum());
            }
            if ("PROCESS_DIALER_RESULT".equals(jobStatus.getJobType())) {
                dialerResultSum.setCollectionSum(jobStatus.getBatchSum());
            }
            if ("PROCESS_ORDER_INFO".equals(jobStatus.getJobType())) {
                orderSum.setCollectionSum(jobStatus.getBatchSum());
            }
            if ("PROCESS_OUT_COLLECTION".equals(jobStatus.getJobType())) {
                outColSum.setCollectionSum(jobStatus.getBatchSum());
            }
        }
        tDailyJobLogExample.clear();
        sumList.add(customerSum);
        sumList.add(orderSum);
        sumList.add(contactSum);
        sumList.add(outColSum);
        sumList.add(dialerResultSum);
        collectionReport.setCollectionReportSumList(sumList);

        //业务统计
        //1.每个队列中任务数
        List<ColReportTask> reportTasks = amqueMapper.selectTask(Integer.parseInt(cutDateString));
        collectionReport.setCollectionReportTaskList(reportTasks);
        //2.每个催收员下面绑定的任务数
        List<ColReportUser> reportUsers = amqueMapper.selectUser(Integer.parseInt(cutDateString));
        collectionReport.setCollectionReportUserList(reportUsers);
        collectionReport.setAlertMsgList(alertMsgList);
        //3.入催客户逾期状态金额统计

        String emailContent = buildEmailContent(collectionReport);

        emailService.sendEmail(alertPushEmailConf.getSenderAccount()
                , alertPushEmailConf.getSenderPwd()
                , title
                , alertPushEmailConf.getDailyRevEmails()
                , emailContent
                , alertPushEmailConf.getHost()
                , alertPushEmailConf.getPort());

    }


    private static String toHtml(String title, Object... values) {
        String content = "<tr>";
        content += "<td>" + title + "</td>";
        for (Object obj : values) {
            content += "<td>" + String.valueOf(obj) + "</td>";
        }
        content += "</tr>";
        return content;
    }

    private static String addHeader(String title) {
        return "<p>" + title + "</p >";
    }

    private static String buildEmailContent(ColReport colReport) {
        String content = "";
        String tableStart = "<table border='1' cellpadding='5' cellspacing='0' bordercolor='#C1C1C1'>";
        String tableEnded = "</table></br></br>";
        if (CollectionUtils.isNotEmpty(colReport.getAlertMsgList())) {
            content += addHeader("预警日志");
            content += tableStart;
            for (String alertMsg : colReport.getAlertMsgList()) {
                content += toHtml("预警内容", alertMsg);
            }
            content += tableEnded;
        }
        if (CollectionUtils.isNotEmpty(colReport.getCollectionReportTimeList())) {
            content += addHeader("作业时间统计");
            content += tableStart;
            content += toHtml("作业类型", "开始时间", "结束时间");
            for (ColReportTime time : colReport.getCollectionReportTimeList()) {

                content += toHtml(time.getType(),null!=time.getBeginDate()?new DateTime(time.getBeginDate()).toString(DATETIME_NORMAL):"", new DateTime(time.getEndDate()).toString(DATETIME_NORMAL));

            }
            content += tableEnded;
        }

        if (CollectionUtils.isNotEmpty(colReport.getCollectionReportSumList())) {
            content += addHeader("业务表数量统计");
            content += tableStart;
            content += toHtml("业务类型", "数仓数量", "中间表数量", "催收系统处理数量");
            for (ColReportSum sum : colReport.getCollectionReportSumList()) {
                content += toHtml(sum.getType(), sum.getDatahubSum(), sum.getCollectionSum(), sum.getAmqueSum());

            }
            content += tableEnded;
        }


        if (CollectionUtils.isNotEmpty(colReport.getCollectionReportTaskList())) {
            content += addHeader("队列任务");
            content += tableStart;
            content += toHtml("队列名称", "数量");
            for (ColReportTask sum : colReport.getCollectionReportTaskList()) {
                content += toHtml(sum.getQueueName(), sum.getQueueSum());

            }
            content += tableEnded;
        }

        if (CollectionUtils.isNotEmpty(colReport.getCollectionReportTaskList())) {
            content += addHeader("催收员绑定任务数");
            content += tableStart;
            content += toHtml("队列名称", "数量");
            for (ColReportUser sum : colReport.getCollectionReportUserList()) {
                content += toHtml(sum.getUserName(), sum.getCount());

            }
            content += tableEnded;
        }

        return content;

    }


    public String getBatchNo(Date date) {

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd");
        String batchNo = simpleDateFormat.format(date) + "001";
        return batchNo;

    }



}
