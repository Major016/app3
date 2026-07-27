package cn.caijiajia.collectionmeasure.application.job.perform.impl;

import cn.caijiajia.collectionmeasure.application.job.AbstractDpOssHandler;
import cn.caijiajia.collectionmeasure.application.job.context.DpOssContext;
import cn.caijiajia.collectionmeasure.application.job.perform.config.DpOssConfigDTO;
import cn.caijiajia.collectionmeasure.application.service.measure.IndexInfoMgrService;
import cn.caijiajia.collectionmeasure.application.utils.INameConvertEnumUtils;
import cn.caijiajia.collectionmeasure.application.utils.NewDateUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBaseIndicatorDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBaseIndicator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 绩效宽表基础指标导入Job
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class BaseIndicatorsImportService extends AbstractDpOssHandler<DpOssContext, List<PerformBaseIndicator>> {
    @Resource
    private IndexInfoMgrService indexInfoMgrService;
    @Resource
    private PerformBaseIndicatorDAO performBaseIndicatorDAO;

    /**
     * 初始化上下文
     *
     * @param context context
     */
    @Override
    public void prepareContext(DpOssContext context) {
        context.setJobType(JobType.BASE_INDICATORS_IMPORT_JOB);
        context.setRedisLockKey(RedisLockKey.BASE_INDICATORS_IMPORT_JOB);
        // dp
        context.setFlagTable(super.configs.getDpOssConfigDTO().getPerformancePushResultDf());
        context.setFlagTableId(DpFlagTableId.performance_report);
        context.setDataTable(super.configs.getDpOssConfigDTO().getPerformanceReportDf());
        // ds and batchNo
        super.prepareDsAndBatchNo(context);
    }

    /**
     * 解析行数据
     *
     * @param context     context
     * @param lineContent Dp单行数据
     * @return List<PerformBaseIndicator>
     */
    @Override
    protected List<PerformBaseIndicator> parseLineContent(DpOssContext context, String lineContent) {
        // dp config
        DpOssConfigDTO.DpTableConfig dataTable = context.getDataTable();
        // 行数据分割
        String[] fields = lineContent.split(Constants.COMMA_EN);
        // 获取字段数量
        Integer columnNum = dataTable.getColumnNum();
        // 字段数量校验
        if (fields.length < columnNum) {
            log.info("column mismatch,length:{},columnNum:{}", fields.length, columnNum);
            return null;
        }
        // 解析字段
        Map<String, String> fieldMap = super.parseLineContentFields(fields, dataTable);
        // 获取约定必传字段
        String attendanceDateStr = fieldMap.get(DpTableColumn.attendanceDate.name());
        String queueName = fieldMap.get(DpTableColumn.queueName.name());
        String employeeNumber = fieldMap.get(DpTableColumn.employeeNumber.name());
        String tenantCode = fieldMap.get(DpTableColumn.tenantCode.name());
        // 必传字段校验
        if (StringUtils.isBlank(attendanceDateStr) || StringUtils.isBlank(queueName) || StringUtils.isBlank(employeeNumber) || StringUtils.isBlank(tenantCode)) {
            log.info("isBlank or isNull,attendanceDate:{},queueName:{},employeeNumber:{}, tenantCode:{}", attendanceDateStr, queueName, employeeNumber, tenantCode);
            return null;
        }
        // 场景默认值
        String scene = StringUtils.isBlank(fieldMap.get(DpTableColumn.scene.name())) ? Scene.dhjx1.getCode() : fieldMap.get(DpTableColumn.scene.name());
        // 日期转换
        Date attendanceDate = NewDateUtil.localDate2Date(LocalDate.parse(attendanceDateStr, NewDateUtil.UUUU_MM_DD_FORMATTER_STRICT));
        // 查询当前日期下，当前员工，当前队列，当前场景下，当前字段
        List<PerformBaseIndicator> performBaseIndicatorList = performBaseIndicatorDAO.selectSimpleByParam(attendanceDate, employeeNumber, queueName, scene,
                fieldMap.keySet());
        // 按照fieldKey分组
        Map<String, Long> fieldKeyAndIdMap = performBaseIndicatorList.stream()
                .collect(Collectors.toMap(PerformBaseIndicator::getFieldKey, PerformBaseIndicator::getId, (key1, key2) -> key2));
        // 数据
        List<PerformBaseIndicator> list = new ArrayList<>(fieldMap.size());
        // 遍历字段
        fieldMap.forEach((fieldKey, fieldValue) -> {
            // 组装数据
            PerformBaseIndicator performBaseIndicator = new PerformBaseIndicator();
            performBaseIndicator.setAttendanceDate(attendanceDate);
            performBaseIndicator.setEmployeeNumber(employeeNumber);
            performBaseIndicator.setQueueName(queueName);
            performBaseIndicator.setFieldKey(fieldKey);
            performBaseIndicator.setFieldValue(fieldValue);
            performBaseIndicator.setScene(scene);
            performBaseIndicator.setTenantCode(tenantCode);
            // 获取存在的id
            Long id = fieldKeyAndIdMap.get(fieldKey);
            performBaseIndicator.setId(id);
            // 添加
            list.add(performBaseIndicator);
        });
        return list;
    }

    /**
     * 保存单个文件数据
     *
     * @param context  context
     * @param dataList 数据
     */
    @Override
    protected void saveSingleFileContent(DpOssContext context, List<List<PerformBaseIndicator>> dataList) {
        int currentPageTotalSize = dataList.size();
        // 新增分组
        List<PerformBaseIndicator> insertList = new ArrayList<>(currentPageTotalSize);
        // 更新分组
        List<PerformBaseIndicator> updateList = new ArrayList<>(currentPageTotalSize);
        // 遍历
        dataList.forEach(subList ->
                subList.forEach(item -> {
                    if (item.getId() == null) {
                        insertList.add(item);
                        return;
                    }
                    updateList.add(item);
                }));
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

    /**
     * job后置处理
     *
     * @param context 上下文对象
     */
    @Override
    protected void postExecute(DpOssContext context) {
        // 父类执行
        super.postExecute(context);
        // 分片第一片跑
        Integer shardingItem = context.getShardingItem();
        if (shardingItem == 0) {
            // 自动创建指标配置
            this.autoCreateMeasureIndex(context);
        }
    }

    /**
     * 自动创建指标配置
     *
     * @param context context
     */
    private void autoCreateMeasureIndex(DpOssContext context) {
        DpOssConfigDTO.DpTableConfig dataTable = context.getDataTable();
        List<DpOssConfigDTO.DpTableColumnConfig> dpTableColumnConfigs = dataTable.getDpTableColumnConfigs();
        // 遍历
        dpTableColumnConfigs.forEach(dpTableColumnConfig -> {
            // dp字段名称
            String name = dpTableColumnConfig.getName();
            // 是否需要创建
            Boolean isNeedAutoCreate = dpTableColumnConfig.getIsNeedAutoCreate();
            if (null == isNeedAutoCreate || !isNeedAutoCreate) {
                log.debug("auto create measure index skip,indexCode:{}", name);
                return;
            }
            // 数据类型
            String dataType = dpTableColumnConfig.getDataType();
            // 转换&校验
            IndexTypeEnum indexType = INameConvertEnumUtils.convertToEnum(IndexTypeEnum.class, dataType);
            if (indexType == null) {
                log.info("auto create measure index fail:dataType unKnown,indexCode:{},dataType:{}", name, dataType);
                return;
            }
            String comment = dpTableColumnConfig.getComment();
            indexInfoMgrService.createMeasureIndexInfo(name, comment, indexType);
            log.info("auto create measure index suc,indexCode:{}", name);
        });
    }

}
