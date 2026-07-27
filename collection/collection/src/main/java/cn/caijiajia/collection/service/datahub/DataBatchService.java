package cn.caijiajia.collection.service.datahub;

import cn.caijiajia.collection.amque.domain.MtBatchInfo;
import cn.caijiajia.collection.amque.domain.MtBatchInfoExample;
import cn.caijiajia.collection.amque.mapper.MtBatchInfoMapper;
import cn.caijiajia.collection.bo.CollectionDailyBO;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.constant.JobStatus;
import cn.caijiajia.collection.common.constant.JobTypes;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.ColDBatchResultExample;
import cn.caijiajia.collection.datahub.mapper.ColDBatchResultMapper;
import cn.caijiajia.collection.domain.BatchJobStatus;
import cn.caijiajia.collection.mapper.DbDateMapper;
import cn.caijiajia.collection.service.batch.BatchJobStatusService;
import cn.caijiajia.collection.service.datahub.task.*;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;

import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

/**
 * Created by xuhualong on 2017/2/24.
 */
@Service
@Slf4j
public class DataBatchService {
    @Autowired
    private DbDateMapper dbDateMapper;
    @Autowired
    private BatchJobStatusService batchJobStatusService;
    @Autowired
    private ColDBatchResultMapper colDBatchResultMapper;
    @Autowired
    private CustInfoTaskImpl custInfoTask;
    @Autowired
    private OrderInfoTaskImpl orderInfoTask;
    @Autowired
    private ContactTaskImpl contactTask;
    @Autowired
    private DailerResultTaskImpl dailerResultTask;
    @Autowired
    private OutCollectionTaskImpl outCollectionTask;
    @Autowired
    private ModelScoreTaskImpl modelScoreTask;
    @Autowired
    private CustLabelTaskImpl custLabelTask;
    @Autowired
    private LabelTaskImpl labelTask;
    @Autowired
    private OutboundNoRespDetailTaskImpl outboundNoRespDetailTask;
    @Autowired
    private PunctualityOrderInfoTaskImpl punctualityOrderInfoTask;
    @Autowired
    private MtBatchInfoMapper mtBatchInfoMapper;
    @Autowired
    private Configs configs;

    public void run(Date date) {

        Date cutDate = getCutDate(date);
        if (isAmqueDataReady(cutDate)) {
            log.info("amque数据没准备好");
            return;
        }
        validateProcessDate(cutDate);


        if (!dataReady(cutDate)) {
            log.info("colDBatch数据没准备好");
            return;
        }

        BatchJobStatus batchJobStatus = batchJobStatusService.getBatchJobStatus(cutDate, JobTypes.DATA_PROCESS);
        log.info("job结果{}",batchJobStatus);
        log.info("是否job结果{}",batchJobStatusService.canStart(batchJobStatus));

        if (batchJobStatusService.canStart(batchJobStatus)) {
            batchJobStatusService.updateStatus(JobStatus.RUNNING, cutDate, JobTypes.DATA_PROCESS, 0);
            try {

                CollectionDailyBO collectionDailyBO=configs.getCollectionDailyBO();
                collectionDailyBO.setRunDate(cutDate);
                collectionDailyBO.setBatchNo(CommonUtils.getBatchNo(cutDate));
                /**
                 * 客户信息
                 */
                custInfoTask.run(collectionDailyBO);

                /**
                 * 订单信息
                 */
                orderInfoTask.run(collectionDailyBO);

                /**
                 * 联系人信息
                 */
                contactTask.run(collectionDailyBO);

                /**
                 * 拨打结果
                 */
                if (null != configs.getDialerResultSwitch() && 1 == configs.getDialerResultSwitch()) {
                    dailerResultTask.run(collectionDailyBO );
                }

                /**
                 * 出催信息
                 */
                outCollectionTask.run(collectionDailyBO);

                /**
                 * 模型评分信息
                 */
                try {
                    modelScoreTask.run(collectionDailyBO);
                } catch (Exception e) {
                    log.error("collectionDatahub 处理模型评分信息异常", e);
                }

                /**
                 * 客户状态码
                 */
                custLabelTask.run(collectionDailyBO);

                // 催收集市预测外呼未接通明细表
                outboundNoRespDetailTask.run(collectionDailyBO);

                //未逾期订单汇总数据
                punctualityOrderInfoTask.run(collectionDailyBO);

                /**
                 * 码表
                 */
                labelTask.run(collectionDailyBO);

                // 该步骤表示数据迁移完成，通知amque可以做跑批处理数据
                // 所以这个地方需要在最后执行，判断状态是为了做测试处理，具体看生产confplus配置
                if(!collectionDailyBO.getTestFlag()) {
                    saveBatchInfo(cutDate);
                }

                batchJobStatusService.updateStatus(JobStatus.DONE, cutDate, JobTypes.DATA_PROCESS, 0);
            } catch (Exception e) {
                log.error("collectionDatahub 处理异常",e);
                Map<String, Object> map = Maps.newHashMap();
                map.put("jobName", "CollectionDataHub");
                throw e;
            }
        }

    }

    private boolean isAmqueDataReady(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);

        MtBatchInfoExample example = new MtBatchInfoExample();
        example.createCriteria().andBatchNoEqualTo(batchNo).andBatchTypeEqualTo("1");


        return CollectionUtils.isNotEmpty(mtBatchInfoMapper.selectByExample(example));

    }

    private void saveBatchInfo(Date cutDate) {

        MtBatchInfo mtBatchInfo = new MtBatchInfo();
        mtBatchInfo.setBatchNo(CommonUtils.getBatchNo(cutDate));
        mtBatchInfo.setBatchStatus("0");
        mtBatchInfo.setBatchType("1");
        mtBatchInfoMapper.insertSelective(mtBatchInfo);


    }

    private boolean dataReady(Date cutDate) {
        String batchNo = CommonUtils.getBatchNo(cutDate);

        ColDBatchResultExample example = new ColDBatchResultExample();
        example.createCriteria().andBatNoEqualTo(batchNo).andBatTypEqualTo("1").andBatSttEqualTo("0");


        return CollectionUtils.isNotEmpty(colDBatchResultMapper.selectByExample(example));


    }

    private Date getCutDate(Date date) {
        if (date != null) {
            return date;
        }

        return dbDateMapper.getDate();
    }


    private void validateProcessDate(Date cutDate) {
        Date latestDoneDate = batchJobStatusService.getLatestDoneDate(JobTypes.DATA_PROCESS);
        if (dateNotNextToLatestDoneDate(cutDate, latestDoneDate)) {
            throw new CjjServerException(ErrorResponseConstants.COMMON_ERROR_CODE,
                    "奥信中间表跑批参数应该为最近跑批成功的后一天");
        }

        Date now = dbDateMapper.getDate();
        if (dateIsAfterNow(cutDate, now)) {
            throw new CjjServerException(ErrorResponseConstants.COMMON_ERROR_CODE,
                    "奥信中间表日期不能超过系统日期");
        }
    }

    private boolean dateNotNextToLatestDoneDate(Date date, Date latestDoneDate) {
        // 如果传参为 null，或者是第一次跑日切值，那么允许日切 job 继续往下跑下去
        if (date == null || latestDoneDate == null) {
            return false;
        }

        DateTime expectedDate = new DateTime(latestDoneDate).withTimeAtStartOfDay().plusDays(1);
        DateTime actualDate = new DateTime(date).withTimeAtStartOfDay();
        return !expectedDate.equals(actualDate);
    }

    private boolean dateIsAfterNow(Date cutDate, Date now) {
        return new DateTime(cutDate)
                .withTimeAtStartOfDay()
                .isAfter(new DateTime(now).withTimeAtStartOfDay());
    }

    public void runV2(Date date) {

        Date cutDate = getCutDate(date);
        if (isAmqueDataReady(cutDate)) {
            return;
        }
        validateProcessDate(cutDate);


        if (!dataReady(cutDate)) {
            return;
        }

        BatchJobStatus batchJobStatus = batchJobStatusService.getBatchJobStatus(cutDate, JobTypes.DATA_PROCESS);

        if (batchJobStatusService.canStart(batchJobStatus)) {
            batchJobStatusService.updateStatus(JobStatus.RUNNING, cutDate, JobTypes.DATA_PROCESS, 0);
            try {

                CollectionDailyBO collectionDailyBO=configs.getCollectionDailyBO();
                collectionDailyBO.setRunDate(cutDate);
                collectionDailyBO.setBatchNo(CommonUtils.getBatchNo(cutDate));
                /**
                 //             * 客户信息
                 //             */
                custInfoTask.run(collectionDailyBO);
                /**
                 * 订单信息
                 */
                orderInfoTask.run(collectionDailyBO);

                /**
                 * 联系人信息
                 */
                contactTask.run(collectionDailyBO);

                /**
                 * 拨打结果
                 */
                if (null != configs.getDialerResultSwitch() && 1 == configs.getDialerResultSwitch()) {
                    dailerResultTask.run(collectionDailyBO );
                }
                /**
                 * 出催信息
                 */
                outCollectionTask.run(collectionDailyBO);
                /**
                 * 客户状态码
                 */
                custLabelTask.run(collectionDailyBO);
                /**
                 * 码表
                 */
                labelTask.run(collectionDailyBO);
                if(!collectionDailyBO.getTestFlag()) {
                    saveBatchInfo(cutDate);
                }


                batchJobStatusService.updateStatus(JobStatus.DONE, cutDate, JobTypes.DATA_PROCESS, 0);
            } catch (Exception e) {
                log.error("collectionDatahub 处理异常",e);
                Map<String, Object> map = Maps.newHashMap();
                map.put("jobName", "CollectionDataHub");
                throw e;
            }
        }

    }

}
