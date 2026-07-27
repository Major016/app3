package cn.caijiajia.collectionmeasure.application.service.measure.write.impl;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.service.measure.write.AbstractWriter;
import cn.caijiajia.collectionmeasure.application.service.perform.IndicatorService;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureWriterInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureWriterOutput;
import cn.caijiajia.collectionmeasure.dto.resp.QueryUserInfoResp;
import cn.caijiajia.collectionmeasure.infrastructure.dao.*;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * DbWriter
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class DbWriter extends AbstractWriter {
    @Resource
    private Configs configs;
    @Resource
    private IndicatorService indicatorService;
    @Resource
    private MeasurePlanTrialResultDAO measurePlanTrialResultDAO;
    @Resource
    private MeasurePlanTaskResultDAO measurePlanTaskResultDAO;
    @Resource
    private MeasureReportTaskResultDAO measureReportTaskResultDAO;
    @Resource
    private MeasurePlanTaskResultDetailDAO measurePlanTaskResultDetailDAO;
    @Resource
    private MeasurePlanTrialResultDetailDAO measurePlanTrialResultDetailDAO;
    @Resource
    private MeasureReportTaskDetailDAO measureReportTaskDetailDAO;
    @Resource
    private DistributedLock distributedLock;

    /**
     * 是否支持
     *
     * @param writerInput writerInput
     * @return boolean true 是 false 否
     */
    @Override
    public boolean isSupport(MeasureWriterInput writerInput) {
        return true;
    }

    /**
     * 写入指标计算结果
     *
     * @param writerInput writerInput
     * @return MeasureWriterOutput output
     */
    @Override
    public MeasureWriterOutput write(MeasureWriterInput writerInput) {
        log.info("write taskId:{}", NpeUtil.getTaskId(writerInput));
        // 返回结果
        MeasureWriterOutput writerOutput = new MeasureWriterOutput();
        writerOutput.setSuccess(this.tryWriteData(writerInput));
        return writerOutput;
    }

    /**
     * 写入计算数据
     *
     * @param writerInput input
     * @return boolean true 成功 false 失败
     */
    private boolean tryWriteData(MeasureWriterInput writerInput) {
        // 任务
        MeasureTask measureTask = writerInput.getMeasureTask();
        // 计算主体
        MeasureSubjectType measureSubjectType = measureTask.getSubjectType();
        // 计算类型
        MeasureType measureType = measureTask.getMeasureType();
        // 任务id
        String taskId = measureTask.getTaskId();
        // 当前指标
        MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        // 当前指标代码
        String indexCode = currentMeasureIndex.getIndexCode();
        // 获取结果表写入锁:key + measureSubjectType + measureType + taskId + indexCode
        String key = String.join(Constants.COLON_EN, RedisLockKey.READ_PROCESS_RESULT_WRITE.getCode(),
                measureSubjectType.name(), measureType.getCode(), taskId, indexCode);
        boolean isLock = distributedLock.tryLock(key);
        if (!isLock) {
            log.info("write result tryLock fail,measureSubjectType:{},measureType:{},taskId:{},indexCode:{}",
                    measureSubjectType, measureType, taskId, indexCode);
            return false;
        }
        try {
            if (MeasureSubjectType.PlAN.equals(measureSubjectType)) {
                // 计算主体是方案
                if (MeasureType.TRIAL.equals(measureType)) {
                    // 试算
                    // 写入读取明细
                    this.writePlanTrialTaskDetailForReader(writerInput);
                    // 写入计算结果
                    if (MeasureIndexCode.PLAN_VIRTUAL_INDEX.getCode().equals(indexCode)) {
                        // 写入计算结果：方案虚拟指标
                        // 试算
                        this.writePlanTrailTaskResult(writerInput);
                        return true;
                    }
                    // 写入计算明细
                    this.writePlanTrailTaskDetailForProcess(writerInput);
                    return true;
                }
                // 非试算
                // 写入读取明细
                this.writePlanTaskDetailForReader(writerInput);
                // 写入计算结果
                if (MeasureIndexCode.PLAN_VIRTUAL_INDEX.getCode().equals(indexCode)) {
                    // 写入计算结果：方案虚拟指标
                    this.writePlanTaskResult(writerInput);
                    return true;
                }
                // 写入计算明细
                this.writePlanTaskDetailForProcess(writerInput);
                return true;
            }
            if (MeasureSubjectType.REPORT.equals(measureSubjectType)) {
                // 计算主体是详单
                // 写入计算结果：详单虚拟指标
                this.writeReportTaskResult(writerInput);
                // 写入计算明细
                this.writeReportTaskDetailForReader(writerInput);
                return true;
            }
            return false;
        } catch (Exception e) {
            log.error("write result error,taskId:{},writerInput:{}", taskId, writerInput, e);
            return false;
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 方案试跑结果写入
     *
     * @param writerInput input
     */
    private void writePlanTrailTaskResult(MeasureWriterInput writerInput) {
        final List<String> employeeList = writerInput.getEmployeeList();
        final MeasureTask measureTask = writerInput.getMeasureTask();
        final String taskId = measureTask.getTaskId();
        final MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        final MeasureProcessorOutput processorOutput = writerInput.getProcessorOutput();
        if (processorOutput == null) {
            log.info("processorOutput is null,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        List<MeasureIndexValue> measureIndexTargetValueList = processorOutput.getMeasureIndexTargetValueList();
        if (CollectionUtils.isEmpty(measureIndexTargetValueList)) {
            log.info("measureIndexTargetValueList is empty,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        // 读取任务下，存在的数据
        List<MeasurePlanTrialResult> measurePlanTaskResultDbList = measurePlanTrialResultDAO.selectByTaskId(taskId);
        // 组装员工工号、id的map，用于判断是否是更新数据
        Map<String, Long> employeeNumberAndIdDbMap = measurePlanTaskResultDbList.stream()
                .collect(Collectors.toMap(MeasurePlanTrialResult::getEmployeeNumber, MeasurePlanTrialResult::getId, (k1, k2) -> k2));
        // 新增List
        List<MeasurePlanTrialResult> insertList = new ArrayList<>();
        // 更新List
        List<MeasurePlanTrialResult> updateList = new ArrayList<>();
        // 计算出得工号
        List<String> outputEmployeeNumberList = measureIndexTargetValueList.stream().map(MeasureIndexValue::getEmployeeNumber).collect(Collectors.toList());
        // 选择的全部工号
        List<String> chooseEmployeeNumberList = new ArrayList<>(employeeList);
        // 选择的全部工号 去除 计算出得工号
        chooseEmployeeNumberList.removeAll(outputEmployeeNumberList);
        // 汇总工号：对于未计算出来结果的工号，补充进入最后结果
        List<String> allEmployeeNumberList = new ArrayList<>();
        allEmployeeNumberList.addAll(outputEmployeeNumberList);
        allEmployeeNumberList.addAll(chooseEmployeeNumberList);
        // 固定取列
        Date measureDate = measureTask.getMeasureDate();
        Map<String, QueryUserInfoResp> queryUserInfoRespMap = indicatorService.getAllEmployeeIndicatorList(measureDate,
                new ArrayList<>(allEmployeeNumberList), IndicatorService.SIMPLE_BASE_INFO_KEYS);
        // 在方案中的用户入库
        measureIndexTargetValueList.forEach(measureIndexValue -> {
            String employeeNumber = measureIndexValue.getEmployeeNumber();
            QueryUserInfoResp queryUserInfoResp = queryUserInfoRespMap.get(employeeNumber);
            MeasurePlanTrialResult result = new MeasurePlanTrialResult();
            result.setId(employeeNumberAndIdDbMap.get(employeeNumber));
            result.setTaskId(taskId);
            result.setUserName(queryUserInfoResp.getUserName());
            result.setRealName(queryUserInfoResp.getRealName());
            result.setEmployeeNumber(employeeNumber);
            result.setCity(queryUserInfoResp.getJobMarket());
            result.setDirector(queryUserInfoResp.getDirector());
            result.setSupervisor(queryUserInfoResp.getSupervisor());
            result.setQueueName(queryUserInfoResp.getQueueName());
            result.setJobLabel(queryUserInfoResp.getJobLabel());
            // 判断成功失败
            boolean success = measureIndexValue.getSuccess();
            if (success) {
                result.setResult(measureIndexValue.getFieldValue());
            } else {
                result.setResultMsg(measureIndexValue.getFieldValue());
            }
            if (result.getId() == null) {
                insertList.add(result);
            } else {
                updateList.add(result);
            }
        });
        // 未在方案中的用户入库
        chooseEmployeeNumberList.forEach(employeeNumber -> {
            QueryUserInfoResp queryUserInfoResp = queryUserInfoRespMap.get(employeeNumber);
            if (queryUserInfoResp == null) {
                log.info("queryUserInfoResp is null,taskId:{},measureDate:{},employeeNumber:{}", taskId, measureDate, employeeNumber);
                return;
            }
            MeasurePlanTrialResult result = new MeasurePlanTrialResult();
            result.setId(employeeNumberAndIdDbMap.get(employeeNumber));
            result.setTaskId(taskId);
            result.setUserName(queryUserInfoResp.getUserName());
            result.setRealName(queryUserInfoResp.getRealName());
            result.setEmployeeNumber(employeeNumber);
            result.setCity(queryUserInfoResp.getJobMarket());
            result.setDirector(queryUserInfoResp.getDirector());
            result.setSupervisor(queryUserInfoResp.getSupervisor());
            result.setQueueName(queryUserInfoResp.getQueueName());
            result.setJobLabel(queryUserInfoResp.getJobLabel());
            if (result.getId() == null) {
                insertList.add(result);
            } else {
                updateList.add(result);
            }
        });
        Lists.partition(insertList, configs.getBatchCount())
                .forEach(list -> measurePlanTrialResultDAO.batchInsertSelective(list));
        Lists.partition(updateList, configs.getBatchCount())
                .forEach(list -> measurePlanTrialResultDAO.batchUpdateSelective(list));
        log.info("plan trial result save,taskId:{},insert:{},update:{}", taskId, insertList.size(), updateList.size());
    }

    /**
     * 方案实跑结果写入
     *
     * @param writerInput input
     */
    private void writePlanTaskResult(MeasureWriterInput writerInput) {
        final MeasureTask measureTask = writerInput.getMeasureTask();
        final String taskId = measureTask.getTaskId();
        final MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        final MeasureProcessorOutput processorOutput = writerInput.getProcessorOutput();
        if (processorOutput == null) {
            log.info("processorOutput is null,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        List<MeasureIndexValue> measureIndexTargetValueList = processorOutput.getMeasureIndexTargetValueList();
        if (CollectionUtils.isEmpty(measureIndexTargetValueList)) {
            log.info("measureIndexTargetValueList is empty,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        // 读取任务下，存在的数据
        List<MeasurePlanTaskResult> measurePlanTaskResultDbList = measurePlanTaskResultDAO.selectSimpleByTaskId(taskId);
        // 组装员工工号、id的map，用于判断是否是更新数据
        Map<String, Long> employeeNumberAndIdDbMap = measurePlanTaskResultDbList.stream()
                .collect(Collectors.toMap(MeasurePlanTaskResult::getEmployeeNumber, MeasurePlanTaskResult::getId, (k1, k2) -> k2));
        // 新增List
        List<MeasurePlanTaskResult> insertList = new ArrayList<>();
        // 更新List
        List<MeasurePlanTaskResult> updateList = new ArrayList<>();
        // 固定取列
        Date measureDate = measureTask.getMeasureDate();
        Map<String, QueryUserInfoResp> queryUserInfoRespMap = indicatorService.getAllEmployeeIndicatorList(measureDate,
                new ArrayList<>(employeeNumberAndIdDbMap.keySet()), IndicatorService.SIMPLE_BASE_INFO_KEYS);
        // 在方案中的用户入库
        measureIndexTargetValueList.forEach(measureIndexValue -> {
            String employeeNumber = measureIndexValue.getEmployeeNumber();
            QueryUserInfoResp queryUserInfoResp = queryUserInfoRespMap.get(employeeNumber);
            MeasurePlanTaskResult result = new MeasurePlanTaskResult();
            result.setId(employeeNumberAndIdDbMap.get(employeeNumber));
            result.setTaskId(taskId);
            result.setUserName(queryUserInfoResp.getUserName());
            result.setRealName(queryUserInfoResp.getRealName());
            result.setEmployeeNumber(employeeNumber);
            result.setCity(queryUserInfoResp.getJobMarket());
            result.setDirector(queryUserInfoResp.getDirector());
            result.setSupervisor(queryUserInfoResp.getSupervisor());
            result.setQueueName(queryUserInfoResp.getQueueName());
            result.setJobLabel(queryUserInfoResp.getJobLabel());
            // 判断成功失败
            boolean success = measureIndexValue.getSuccess();
            if (success) {
                result.setResult(measureIndexValue.getFieldValue());
            } else {
                result.setResultMsg(measureIndexValue.getFieldValue());
            }
            if (result.getId() == null) {
                insertList.add(result);
            } else {
                updateList.add(result);
            }
        });
        Lists.partition(insertList, configs.getBatchCount())
                .forEach(list -> measurePlanTaskResultDAO.batchInsertSelective(list));
        Lists.partition(updateList, configs.getBatchCount())
                .forEach(list -> measurePlanTaskResultDAO.batchUpdateSelective(list));
        log.info("plan result save,taskId:{},insert:{},update:{}", taskId, insertList.size(), updateList.size());
    }

    /**
     * 详单结果写入
     *
     * @param writerInput writerInput
     */
    private void writeReportTaskResult(MeasureWriterInput writerInput) {
        final MeasureTask measureTask = writerInput.getMeasureTask();
        final String taskId = measureTask.getTaskId();
        final MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        final MeasureProcessorOutput processorOutput = writerInput.getProcessorOutput();
        if (processorOutput == null) {
            // 计算无输出
            log.info("processorOutput is null,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        List<MeasureIndexValue> processMeasureIndexValueList = processorOutput.getMeasureIndexTargetValueList();
        if (CollectionUtils.isEmpty(processMeasureIndexValueList)) {
            // 计算输出空结果
            log.info("processMeasureIndexValueList is empty,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        // 读取任务下，存在的数据
        List<MeasureReportTaskResult> measurePlanTaskResultDbList = measureReportTaskResultDAO.selectSimpleByTaskId(taskId);
        // 组装员工工号、id的map，用于判断是否是更新数据
        Map<String, Long> employeeNumberAndIdDbMap = measurePlanTaskResultDbList.stream()
                .collect(Collectors.toMap(MeasureReportTaskResult::getEmployeeNumber, MeasureReportTaskResult::getId, (k1, k2) -> k2));
        // 新增List: 大部分情况都是新增
        List<MeasureReportTaskResult> insertList = new ArrayList<>(processMeasureIndexValueList.size());
        // 更新List
        List<MeasureReportTaskResult> updateList = new ArrayList<>();
        // 固定取列，查询员工基本信息
        Date measureDate = measureTask.getMeasureDate();
        Map<String, QueryUserInfoResp> queryUserInfoRespMap = indicatorService.getAllEmployeeIndicatorList(measureDate,
                new ArrayList<>(employeeNumberAndIdDbMap.keySet()), IndicatorService.SIMPLE_BASE_INFO_KEYS);
        // 遍历
        processMeasureIndexValueList.forEach(processMeasureIndexValue -> {
            String employeeNumber = processMeasureIndexValue.getEmployeeNumber();
            // 获取员工基本信息
            QueryUserInfoResp user = queryUserInfoRespMap.get(employeeNumber);
            // 组装详单结果
            MeasureReportTaskResult result = new MeasureReportTaskResult();
            result.setId(employeeNumberAndIdDbMap.get(employeeNumber));
            result.setTaskId(taskId);
            result.setUserName(user.getUserName());
            result.setRealName(user.getRealName());
            result.setEmployeeNumber(employeeNumber);
            result.setCity(user.getJobMarket());
            result.setDirector(user.getDirector());
            result.setSupervisor(user.getSupervisor());
            result.setQueueName(user.getQueueName());
            result.setJobLabel(user.getJobLabel());
            result.setUserType(user.getUserType());
            // 判断成功失败
            boolean success = processMeasureIndexValue.getSuccess();
            if (success) {
                result.setResult(processMeasureIndexValue.getFieldValue());
            } else {
                result.setResultMsg(processMeasureIndexValue.getFieldValue());
            }
            // 判断插入或更新
            if (result.getId() == null) {
                insertList.add(result);
            } else {
                updateList.add(result);
            }
        });
        // 批量操作
        Lists.partition(insertList, configs.getBatchCount())
                .forEach(list -> measureReportTaskResultDAO.batchInsertSelective(list));
        Lists.partition(updateList, configs.getBatchCount())
                .forEach(list -> measureReportTaskResultDAO.batchUpdateSelective(list));
        log.info("report result save,taskId:{},insert:{},update:{}", taskId, insertList.size(), updateList.size());
    }

    /**
     * 试跑明细写入--计算结果
     *
     * @param writerInput input
     */
    private void writePlanTrailTaskDetailForProcess(MeasureWriterInput writerInput) {
        final MeasureTask measureTask = writerInput.getMeasureTask();
        String taskId = measureTask.getTaskId();
        final MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        final MeasureProcessorOutput processorOutput = writerInput.getProcessorOutput();
        if (processorOutput == null) {
            log.info("processorOutput is null,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        List<MeasureIndexValue> measureIndexTargetValueList = processorOutput.getMeasureIndexTargetValueList();
        if (CollectionUtils.isEmpty(measureIndexTargetValueList)) {
            log.info("measureIndexTargetValueList is empty,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        String indexCode = currentMeasureIndex.getIndexCode();
        String indexName = currentMeasureIndex.getIndexName();
        // 读取本地存在的值
        List<MeasurePlanTrialResultDetail> measurePlanTaskResultDetailList = measurePlanTrialResultDetailDAO.selectSimpleByTaskIdAndIndexCode(taskId, indexCode);
        Map<String, Long> employeeNumberAndIdMap = measurePlanTaskResultDetailList.stream()
                .collect(Collectors.toMap(MeasurePlanTrialResultDetail::getEmployeeNumber, MeasurePlanTrialResultDetail::getId, (k1, k2) -> k2));
        // 新增
        List<MeasurePlanTrialResultDetail> insertList = new ArrayList<>();
        // 更新
        List<MeasurePlanTrialResultDetail> updateList = new ArrayList<>();
        measureIndexTargetValueList.forEach(measureIndexValue -> {
            String employeeNumber = measureIndexValue.getEmployeeNumber();
            MeasurePlanTrialResultDetail detail = new MeasurePlanTrialResultDetail();
            detail.setId(employeeNumberAndIdMap.get(employeeNumber));
            detail.setTaskId(taskId);
            detail.setEmployeeNumber(employeeNumber);
            detail.setIndexCode(indexCode);
            detail.setIndexName(indexName);
            // 判断成功失败
            boolean success = measureIndexValue.getSuccess();
            if (success) {
                detail.setIndexResult(measureIndexValue.getFieldValue());
            } else {
                detail.setIndexMsg(measureIndexValue.getFieldValue());
            }
            if (detail.getId() == null) {
                insertList.add(detail);
            } else {
                updateList.add(detail);
            }
        });
        Lists.partition(insertList, configs.getBatchCount())
                .forEach(list -> measurePlanTrialResultDetailDAO.batchInsertSelective(list));
        Lists.partition(updateList, configs.getBatchCount())
                .forEach(list -> measurePlanTrialResultDetailDAO.batchUpdateSelective(list));
        log.info("plan trial detail save,taskId:{},insert:{},update:{}", taskId, insertList.size(), updateList.size());
    }

    /**
     * 实跑明细写入--计算结果
     *
     * @param writerInput input
     */
    private void writePlanTaskDetailForProcess(MeasureWriterInput writerInput) {
        final MeasureTask measureTask = writerInput.getMeasureTask();
        final String taskId = measureTask.getTaskId();
        final MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        final MeasureProcessorOutput processorOutput = writerInput.getProcessorOutput();
        if (processorOutput == null) {
            log.info("processorOutput is null,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        List<MeasureIndexValue> measureIndexTargetValueList = processorOutput.getMeasureIndexTargetValueList();
        if (CollectionUtils.isEmpty(measureIndexTargetValueList)) {
            log.info("measureIndexTargetValueList is empty,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        String indexCode = currentMeasureIndex.getIndexCode();
        String indexName = currentMeasureIndex.getIndexName();
        // 读取本地存在的值
        List<MeasurePlanTaskResultDetail> measurePlanTaskResultDetailList = measurePlanTaskResultDetailDAO.selectSimpleByTaskIdAndIndexCode(taskId, indexCode);
        Map<String, Long> employeeNumberAndIdMap = measurePlanTaskResultDetailList.stream()
                .collect(Collectors.toMap(MeasurePlanTaskResultDetail::getEmployeeNumber, MeasurePlanTaskResultDetail::getId, (k1, k2) -> k2));
        // 新增
        List<MeasurePlanTaskResultDetail> insertList = new ArrayList<>();
        // 更新
        List<MeasurePlanTaskResultDetail> updateList = new ArrayList<>();
        measureIndexTargetValueList.forEach(measureIndexValue -> {
            String employeeNumber = measureIndexValue.getEmployeeNumber();
            MeasurePlanTaskResultDetail detail = new MeasurePlanTaskResultDetail();
            detail.setId(employeeNumberAndIdMap.get(employeeNumber));
            detail.setTaskId(taskId);
            detail.setEmployeeNumber(employeeNumber);
            detail.setIndexCode(indexCode);
            detail.setIndexName(indexName);
            // 判断成功失败
            boolean success = measureIndexValue.getSuccess();
            if (success) {
                detail.setIndexResult(measureIndexValue.getFieldValue());
            } else {
                detail.setIndexMsg(measureIndexValue.getFieldValue());
            }
            if (detail.getId() == null) {
                insertList.add(detail);
            } else {
                updateList.add(detail);
            }
        });
        Lists.partition(insertList, configs.getBatchCount())
                .forEach(list -> measurePlanTaskResultDetailDAO.batchInsertSelective(list));
        Lists.partition(updateList, configs.getBatchCount())
                .forEach(list -> measurePlanTaskResultDetailDAO.batchUpdateSelective(list));
        log.info("plan detail save,taskId:{},insert:{},update:{}", taskId, insertList.size(), updateList.size());
    }

    /**
     * 试跑明细写入--读取结果
     *
     * @param writerInput input
     */
    public void writePlanTrialTaskDetailForReader(MeasureWriterInput writerInput) {
        final MeasureTask measureTask = writerInput.getMeasureTask();
        final String taskId = measureTask.getTaskId();
        final MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        final List<MeasureReaderOutput> readerOutputList = writerInput.getReaderOutputList();
        if (CollectionUtils.isEmpty(readerOutputList)) {
            log.info("readerOutputList is empty,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        // 获取原子指标，读取值
        List<MeasureIndexTreeVo> subChildren = currentMeasureIndex.getSubChildren();
        Map<String, String> indexCodeAndNameMap = subChildren.stream()
                // 排除衍生指标
                .filter(child -> !IndexSourceEnum.SYSTEM.getCode().equals(child.getIndexSource()))
                .collect(Collectors.toMap(MeasureIndexTreeVo::getIndexCode, MeasureIndexTreeVo::getIndexName, (k1, k2) -> k2));
        List<MeasureReaderOutput> measureReaderOutputList = readerOutputList.stream()
                .filter(readerOutput -> indexCodeAndNameMap.containsKey(readerOutput.getIndexCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(measureReaderOutputList)) {
            log.info("no atom index info,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        Date measureDate = measureTask.getMeasureDate();
        measureReaderOutputList.forEach(measureReaderOutput -> {
            String indexCode = measureReaderOutput.getIndexCode();
            List<MeasureIndexValue> measureIndexSucSourceValueList = measureReaderOutput.getMeasureIndexSucSourceValueList();
            if (CollectionUtils.isEmpty(measureIndexSucSourceValueList)) {
                log.info("atom index info read empty,taskId:{},currentMeasureIndex:{},indexCode:{}", taskId, currentMeasureIndex, indexCode);
                return;
            }
            String indexName = indexCodeAndNameMap.get(indexCode);
            // 读取本地存在的值
            List<MeasurePlanTrialResultDetail> insertList = new ArrayList<>();
            List<MeasurePlanTrialResultDetail> updateList = new ArrayList<>();
            List<MeasurePlanTrialResultDetail> measurePlanTaskResultDetailList = measurePlanTrialResultDetailDAO.selectSimpleByTaskIdAndIndexCode(taskId, indexCode);
            Map<String, Long> employeeNumberAndIdMap = measurePlanTaskResultDetailList.stream()
                    .collect(Collectors.toMap(MeasurePlanTrialResultDetail::getEmployeeNumber, MeasurePlanTrialResultDetail::getId, (k1, k2) -> k2));
            measureIndexSucSourceValueList.stream()
                    // 仅入库测算日期当天的数据
                    .filter(measureIndexValue -> measureDate.compareTo(measureIndexValue.getAttendanceDate()) == 0)
                    .forEach(measureIndexValue -> {
                        String employeeNumber = measureIndexValue.getEmployeeNumber();
                        MeasurePlanTrialResultDetail detail = new MeasurePlanTrialResultDetail();
                        detail.setId(employeeNumberAndIdMap.get(employeeNumber));
                        detail.setTaskId(taskId);
                        detail.setEmployeeNumber(employeeNumber);
                        detail.setIndexCode(indexCode);
                        detail.setIndexName(indexName);
                        detail.setIndexResult(measureIndexValue.getFieldValue());
                        if (detail.getId() == null) {
                            insertList.add(detail);
                        } else {
                            updateList.add(detail);
                        }
                    });
            Lists.partition(insertList, configs.getBatchCount())
                    .forEach(list -> measurePlanTrialResultDetailDAO.batchInsertSelective(list));
            Lists.partition(updateList, configs.getBatchCount())
                    .forEach(list -> measurePlanTrialResultDetailDAO.batchUpdateSelective(list));
            log.info("plan trial detail save,taskId:{},insert:{},update:{}", taskId, insertList.size(), updateList.size());
        });
    }

    /**
     * 方案明细写入--读取结果
     *
     * @param writerInput input
     */
    public void writePlanTaskDetailForReader(MeasureWriterInput writerInput) {
        final MeasureTask measureTask = writerInput.getMeasureTask();
        final String taskId = measureTask.getTaskId();
        final MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        final List<MeasureReaderOutput> readerOutputList = writerInput.getReaderOutputList();
        if (CollectionUtils.isEmpty(readerOutputList)) {
            log.info("readerOutputList is empty,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        // 获取原子指标，读取值
        List<MeasureIndexTreeVo> subChildren = currentMeasureIndex.getSubChildren();
        Map<String, String> indexCodeAndNameMap = subChildren.stream()
                // 排除衍生指标
                .filter(child -> !IndexSourceEnum.SYSTEM.getCode().equals(child.getIndexSource()))
                .collect(Collectors.toMap(MeasureIndexTreeVo::getIndexCode, MeasureIndexTreeVo::getIndexName, (k1, k2) -> k2));
        List<MeasureReaderOutput> measureReaderOutputList = readerOutputList.stream()
                .filter(readerOutput -> indexCodeAndNameMap.containsKey(readerOutput.getIndexCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(measureReaderOutputList)) {
            log.info("no atom index info,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        Date measureDate = measureTask.getMeasureDate();
        measureReaderOutputList.forEach(measureReaderOutput -> {
            String indexCode = measureReaderOutput.getIndexCode();
            List<MeasureIndexValue> measureIndexSucSourceValueList = measureReaderOutput.getMeasureIndexSucSourceValueList();
            if (CollectionUtils.isEmpty(measureIndexSucSourceValueList)) {
                log.info("atom index info read empty,measureTask:{},currentMeasureIndex:{},indexCode:{}", measureTask, currentMeasureIndex, indexCode);
                return;
            }
            String indexName = indexCodeAndNameMap.get(indexCode);
            List<MeasurePlanTaskResultDetail> insertList = new ArrayList<>();
            List<MeasurePlanTaskResultDetail> updateList = new ArrayList<>();
            // 读取本地存在的值
            List<MeasurePlanTaskResultDetail> measurePlanTaskResultDetailList = measurePlanTaskResultDetailDAO.selectSimpleByTaskIdAndIndexCode(taskId, indexCode);
            Map<String, Long> employeeNumberAndIdMap = measurePlanTaskResultDetailList.stream()
                    .collect(Collectors.toMap(MeasurePlanTaskResultDetail::getEmployeeNumber, MeasurePlanTaskResultDetail::getId, (k1, k2) -> k2));
            measureIndexSucSourceValueList.stream()
                    // 仅入库测算日期当天的数据
                    .filter(measureIndexValue -> measureDate.compareTo(measureIndexValue.getAttendanceDate()) == 0)
                    .forEach(measureIndexValue -> {
                        String employeeNumber = measureIndexValue.getEmployeeNumber();
                        MeasurePlanTaskResultDetail detail = new MeasurePlanTaskResultDetail();
                        detail.setId(employeeNumberAndIdMap.get(employeeNumber));
                        detail.setTaskId(taskId);
                        detail.setEmployeeNumber(employeeNumber);
                        detail.setIndexCode(indexCode);
                        detail.setIndexName(indexName);
                        detail.setIndexResult(measureIndexValue.getFieldValue());
                        if (detail.getId() == null) {
                            insertList.add(detail);
                        } else {
                            updateList.add(detail);
                        }
                    });
            Lists.partition(insertList, configs.getBatchCount())
                    .forEach(list -> measurePlanTaskResultDetailDAO.batchInsertSelective(list));
            Lists.partition(updateList, configs.getBatchCount())
                    .forEach(list -> measurePlanTaskResultDetailDAO.batchUpdateSelective(list));
            log.info("plan detail save,taskId:{},insert:{},update:{}", taskId, insertList.size(), updateList.size());
        });
    }

    /**
     * 详单明细写入--读取结果
     *
     * @param writerInput writerInput
     */
    private void writeReportTaskDetailForReader(MeasureWriterInput writerInput) {
        final MeasureTask measureTask = writerInput.getMeasureTask();
        final String taskId = measureTask.getTaskId();
        final MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
        final List<MeasureReaderOutput> readerOutputList = writerInput.getReaderOutputList();
        if (CollectionUtils.isEmpty(readerOutputList)) {
            log.info("readerOutputList is empty,taskId:{},currentMeasureIndex:{}", taskId, currentMeasureIndex);
            return;
        }
        List<MeasureIndexTreeVo> subChildren = currentMeasureIndex.getSubChildren();
        // 获取方案Code和名称
        Map<String, String> planCodeAndNameMap = subChildren.stream()
                .collect(Collectors.toMap(MeasureIndexTreeVo::getIndexCode, MeasureIndexTreeVo::getIndexName, (k1, k2) -> k2));
        // 遍历
        readerOutputList.forEach(measureReaderOutput -> {
            String planCode = measureReaderOutput.getIndexCode();
            List<MeasureIndexValue> measureIndexSucSourceValueList = measureReaderOutput.getMeasureIndexSucSourceValueList();
            if (CollectionUtils.isEmpty(measureIndexSucSourceValueList)) {
                log.info("plan result read empty,taskId:{},currentMeasureIndex:{},planCode:{}", taskId, currentMeasureIndex, planCode);
                return;
            }
            String planName = planCodeAndNameMap.get(planCode);
            // 新增
            List<MeasureReportTaskDetail> insertList = new ArrayList<>();
            // 更新
            List<MeasureReportTaskDetail> updateList = new ArrayList<>();
            // 读取任务下，存在的数据
            List<MeasureReportTaskDetail> measurePlanTaskResultDetailDbList = measureReportTaskDetailDAO.selectSimpleByTaskIdAndPlanCode(taskId, planCode);
            // 组装员工工号、id的map，用于判断是否是更新数据
            Map<String, Long> employeeNumberAndIdDbMap = measurePlanTaskResultDetailDbList.stream()
                    .collect(Collectors.toMap(MeasureReportTaskDetail::getEmployeeNumber, MeasureReportTaskDetail::getId, (k1, k2) -> k2));
            // 遍历
            measureIndexSucSourceValueList.forEach(measureIndexValue -> {
                String employeeNumber = measureIndexValue.getEmployeeNumber();
                // 组装明细
                MeasureReportTaskDetail detail = new MeasureReportTaskDetail();
                detail.setId(employeeNumberAndIdDbMap.get(employeeNumber));
                detail.setTaskId(taskId);
                detail.setMeasureDate(measureIndexValue.getAttendanceDate());
                detail.setEmployeeNumber(employeeNumber);
                detail.setPlanCode(planCode);
                detail.setPlanName(planName);
                // 判断成功失败
                boolean success = measureIndexValue.getSuccess();
                if (success) {
                    // 结果
                    detail.setResult(measureIndexValue.getFieldValue());
                } else {
                    detail.setMsg(measureIndexValue.getFieldValue());
                }
                // 判断是否是更新
                if (detail.getId() == null) {
                    insertList.add(detail);
                } else {
                    updateList.add(detail);
                }
            });
            Lists.partition(insertList, configs.getBatchCount())
                    .forEach(list -> measureReportTaskDetailDAO.batchInsertSelective(list));
            Lists.partition(updateList, configs.getBatchCount())
                    .forEach(list -> measureReportTaskDetailDAO.batchUpdateSelective(list));
            log.info("report detail save,taskId:{},insert:{},update:{}", taskId, insertList.size(), updateList.size());
        });
    }

}
