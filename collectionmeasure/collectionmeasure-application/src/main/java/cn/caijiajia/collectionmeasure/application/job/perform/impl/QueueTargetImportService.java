package cn.caijiajia.collectionmeasure.application.job.perform.impl;

import cn.caijiajia.collectionmeasure.application.job.AbstractDpOssHandler;
import cn.caijiajia.collectionmeasure.application.job.context.DpOssContext;
import cn.caijiajia.collectionmeasure.application.job.perform.config.DpOssConfigDTO;
import cn.caijiajia.collectionmeasure.application.utils.NewDateUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.DpFlagTableId;
import cn.caijiajia.collectionmeasure.domain.enums.DpTableColumn;
import cn.caijiajia.collectionmeasure.domain.enums.JobType;
import cn.caijiajia.collectionmeasure.domain.enums.RedisLockKey;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformQueueTargetDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformQueueTarget;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 绩效目标导入Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class QueueTargetImportService extends AbstractDpOssHandler<DpOssContext, PerformQueueTarget> {
    @Resource
    private PerformQueueTargetDAO performQueueTargetDAO;

    /**
     * 初始化上下文
     *
     * @param context context
     */
    @Override
    public void prepareContext(DpOssContext context) {
        context.setJobType(JobType.QUEUE_TARGET_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.QUEUE_TARGET_IMPORT_JOB);
        // dp
        context.setFlagTable(super.configs.getDpOssConfigDTO().getPerformancePushResultDf());
        context.setFlagTableId(DpFlagTableId.performance_queue);
        context.setDataTable(super.configs.getDpOssConfigDTO().getPerformanceQueueTargetDf());
        // ds and batchNo
        super.prepareDsAndBatchNo(context);
    }

    /**
     * 解析行数据
     *
     * @param context     context
     * @param lineContent Dp单行数据
     * @return PerformQueueTarget
     */
    @Override
    protected PerformQueueTarget parseLineContent(DpOssContext context, String lineContent) {
        // dp config
        DpOssConfigDTO.DpTableConfig dataTable = context.getDataTable();
        // 获取字段数量
        Integer columnNum = dataTable.getColumnNum();
        // demo: 20230714001,20230401,M1_S1AI队列,0.676722,2023-07-14 09:00:07.326
        String[] fields = lineContent.split(Constants.COMMA_EN);
        if (fields.length < columnNum) {
            log.info("column mismatch,length:{},columnNum:{}", fields.length, columnNum);
            return null;
        }
        // 解析字段
        Map<String, String> fieldMap = super.parseLineContentFields(fields, dataTable);
        // 获取约定必传字段
        String attendanceDateStr = fieldMap.get(DpTableColumn.attendanceDate.name());
        String queueName = fieldMap.get(DpTableColumn.queueName.name());
        String targetValueStr = fieldMap.get(DpTableColumn.targetValue.name());
        // 日期转换
        Date attendanceDate = NewDateUtil.localDate2Date(LocalDate.parse(attendanceDateStr, NewDateUtil.UUUUMMDD_FORMATTER_STRICT));
        BigDecimal targetValue = new BigDecimal(targetValueStr);
        Long id = performQueueTargetDAO.selectIdByAttendanceDateAndQueueName(attendanceDate, queueName);
        PerformQueueTarget performQueueTarget = new PerformQueueTarget();
        performQueueTarget.setId(id);
        performQueueTarget.setAttendanceDate(attendanceDate);
        performQueueTarget.setQueueName(queueName);
        performQueueTarget.setTargetValue(targetValue);
        return performQueueTarget;
    }

    /**
     * 保存单个文件数据
     *
     * @param context  context
     * @param dataList 数据
     */
    @Override
    protected void saveSingleFileContent(DpOssContext context, List<PerformQueueTarget> dataList) {
        // 新增分组
        List<PerformQueueTarget> insertList = new ArrayList<>();
        // 更新分组
        List<PerformQueueTarget> updateList = new ArrayList<>();
        // 遍历
        dataList.forEach(item -> {
            if (item.getId() == null) {
                insertList.add(item);
                return;
            }
            updateList.add(item);
        });
        // 批量操作
        if (CollectionUtils.isNotEmpty(insertList)) {
            // 批量插入DB
            performQueueTargetDAO.batchInsertSelective(insertList);
        }
        if (CollectionUtils.isNotEmpty(updateList)) {
            // 批量当前小批次更新DB
            performQueueTargetDAO.batchUpdateSelective(updateList);
        }
    }

}
