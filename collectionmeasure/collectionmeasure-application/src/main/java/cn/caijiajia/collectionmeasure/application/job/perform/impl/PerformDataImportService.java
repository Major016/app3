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
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBaseIndicatorDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBaseIndicator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 绩效指标中心数据导入Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class PerformDataImportService extends AbstractDpOssHandler<DpOssContext, PerformBaseIndicator> {
    @Resource
    private PerformBaseIndicatorDAO performBaseIndicatorDAO;

    @Override
    public void prepareContext(DpOssContext context) {
        context.setJobType(JobType.PERFORM_DATA_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.PERFORM_DATA_IMPORT_JOB);
        // dp
        context.setFlagTable(super.configs.getDpOssConfigDTO().getPerformancePushResultDf());
        context.setFlagTableId(DpFlagTableId.performance_data);
        context.setDataTable(super.configs.getDpOssConfigDTO().getPerformanceDataDf());
        // ds and batchNo
        super.prepareDsAndBatchNo(context);
    }

    @Override
    protected PerformBaseIndicator parseLineContent(DpOssContext context, String lineContent) {
        // dp config
        DpOssConfigDTO.DpTableConfig dataTable = context.getDataTable();
        // 行数据分割
        String[] fields = lineContent.split(Constants.COMMA_EN);
        // 获取字段数量
        Integer columnNum = dataTable.getColumnNum();
        // 字段数量校验
        if (fields.length < columnNum) {
            log.info("column mismatch,length:{},columnNum:{},lineContent:{}", fields.length, columnNum, lineContent);
            return null;
        }
        // 解析字段
        Map<String, String> fieldMap = super.parseLineContentFields(fields, dataTable);
        // 获取约定必传字段
        String attendanceDateStr = fieldMap.get(DpTableColumn.attendanceDate.name());
        String employeeNumber = fieldMap.get(DpTableColumn.employeeNumber.name());
        String scene = fieldMap.get(DpTableColumn.scene.name());
        String queueName = fieldMap.get(DpTableColumn.queueName.name());
        String fieldKey = fieldMap.get(DpTableColumn.fieldKey.name());
        String fieldValue = fieldMap.get(DpTableColumn.fieldValue.name());
        String tenantCode = fieldMap.get(DpTableColumn.tenantCode.name());
        // 必传字段校验
        if (StringUtils.isBlank(attendanceDateStr) || StringUtils.isBlank(employeeNumber)
                || StringUtils.isBlank(scene) || StringUtils.isBlank(queueName)
                || StringUtils.isBlank(fieldKey)
                || StringUtils.isBlank(tenantCode)) {
            log.info("isBlank or isNull,lineContent:{}", lineContent);
            return null;
        }
        // 日期转换
        Date attendanceDate = NewDateUtil.localDate2Date(LocalDate.parse(attendanceDateStr, NewDateUtil.UUUU_MM_DD_FORMATTER_STRICT));
        // 组装数据
        PerformBaseIndicator performBaseIndicator = new PerformBaseIndicator();
        performBaseIndicator.setAttendanceDate(attendanceDate);
        performBaseIndicator.setEmployeeNumber(employeeNumber);
        performBaseIndicator.setQueueName(queueName);
        performBaseIndicator.setFieldKey(fieldKey);
        performBaseIndicator.setFieldValue(fieldValue);
        performBaseIndicator.setScene(scene);
        performBaseIndicator.setTenantCode(tenantCode);
        return performBaseIndicator;
    }

    @Override
    protected void saveSingleFileContent(DpOssContext context, List<PerformBaseIndicator> dataList) {
        int currentPageTotalSize = dataList.size();
        // 新增分组
        List<PerformBaseIndicator> insertList = new ArrayList<>(currentPageTotalSize);
        // 更新分组
        List<PerformBaseIndicator> updateList = new ArrayList<>(currentPageTotalSize);
        // 按照出勤日期，员工，队列，场景分组
        Map<Long, Map<String, Map<String, Map<String, List<PerformBaseIndicator>>>>> groupList =
                dataList.stream()
                        .collect(Collectors.groupingBy(performBaseIndicator -> performBaseIndicator.getAttendanceDate().getTime(),
                                Collectors.groupingBy(PerformBaseIndicator::getEmployeeNumber,
                                        Collectors.groupingBy(PerformBaseIndicator::getQueueName,
                                                Collectors.groupingBy(PerformBaseIndicator::getScene
                                                )))));
        // 遍历
        groupList.forEach((attendanceDate, employeeNumberMap) -> {
            employeeNumberMap.forEach((employeeNumber, queueNameMap) -> {
                queueNameMap.forEach((queueName, sceneMap) -> {
                    sceneMap.forEach((scene, performBaseIndicatorList) -> {
                        // 获取当前字段
                        Set<String> fieldKeySet = performBaseIndicatorList.stream().map(PerformBaseIndicator::getFieldKey).collect(Collectors.toSet());
                        // 查询当前日期下，当前员工，当前队列，当前场景下，当前字段
                        List<PerformBaseIndicator> performBaseIndicatorDbList = performBaseIndicatorDAO.selectSimpleByParam(new Date(attendanceDate), employeeNumber, queueName, scene,
                                fieldKeySet);
                        // 按照fieldKey分组
                        Map<String, Long> fieldKeyAndIdMap = performBaseIndicatorDbList.stream()
                                .collect(Collectors.toMap(PerformBaseIndicator::getFieldKey, PerformBaseIndicator::getId, (key1, key2) -> key2));
                        // 遍历
                        performBaseIndicatorList.forEach(performBaseIndicator -> {
                            // 获取存在的id
                            Long id = fieldKeyAndIdMap.get(performBaseIndicator.getFieldKey());
                            if (id == null) {
                                insertList.add(performBaseIndicator);
                                return;
                            }
                            performBaseIndicator.setId(id);
                            updateList.add(performBaseIndicator);
                        });
                    });
                });
            });
        });
        // 批量操作
        if (CollectionUtils.isNotEmpty(insertList)) {
            // 批量插入DB
            performBaseIndicatorDAO.batchInsertSelective(insertList);
        }
        if (CollectionUtils.isNotEmpty(updateList)) {
            // 批量当前小批次更新DB
            performBaseIndicatorDAO.batchUpdateSelective(updateList);
        }
    }
}
