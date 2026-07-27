package cn.caijiajia.collectionmeasure.application.service.measure;

import cn.caijiajia.collectionmeasure.application.manager.measure.MeasureIndexManager;
import cn.caijiajia.collectionmeasure.application.service.measure.context.MeasureCalculateInput;
import cn.caijiajia.collectionmeasure.application.service.measure.process.AbstractProcessor;
import cn.caijiajia.collectionmeasure.application.service.measure.read.AbstractReader;
import cn.caijiajia.collectionmeasure.application.service.measure.write.AbstractWriter;
import cn.caijiajia.collectionmeasure.application.service.perform.QueueService;
import cn.caijiajia.collectionmeasure.application.utils.NpeUtil;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasurePlanBO;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureProcessorInput;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureReaderInput;
import cn.caijiajia.collectionmeasure.domain.measure.input.MeasureWriterInput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureCalculateOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureWriterOutput;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanTaskResultDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanTrialResultDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureReportTaskResultDAO;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

/**
 * MeasureCalculateService
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MeasureCalculateService {
    @Resource
    private MeasurePlanDAO measurePlanDAO;
    @Resource
    private QueueService queueService;
    @Resource
    private MeasureIndexManager measureIndexManager;
    @Resource
    private MeasurePlanTaskResultDAO measurePlanTaskResultDAO;
    @Resource
    private MeasurePlanTrialResultDAO measurePlanTrialResultDAO;
    @Resource
    private MeasureReportTaskResultDAO measureReportTaskResultDAO;
    @Resource
    private List<AbstractReader> abstractReaderList;
    @Resource
    private List<AbstractProcessor> abstractProcessList;
    @Resource
    private List<AbstractWriter> abstractWriterList;
    @Lazy
    @Resource(name = "realTaskExecutor")
    private ThreadPoolTaskExecutor realTaskExecutor;

    /**
     * 方案发起的任务计算执行入口
     *
     * @param input 输入
     * @return outPut 输出
     */
    public MeasureCalculateOutput tryCalculatePlan(MeasureCalculateInput input) {
        try {
            this.expressionCalculate(input);
        } catch (CjjClientException e) {
            log.warn("calculate fail,input:{}", input, e);
            return MeasureCalculateOutput.builder()
                    .result(false)
                    .msg(e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("calculate error,input:{}", input, e);
            return MeasureCalculateOutput.builder()
                    .result(false)
                    .msg(MeasureExecError.PROCESS_UNKNOWN_ERROR.getDesc())
                    .build();
        }
        return MeasureCalculateOutput.builder()
                .result(true)
                .build();
    }

    /**
     * 详单发起的任务计算执行入口
     *
     * @param input 输入
     * @return outPut 输出
     */
    public MeasureCalculateOutput tryCalculateReport(MeasureCalculateInput input) {
        try {
            // 1、解析表达式为指标
            MeasureTask measureTask = input.getMeasureTask();
            String taskId = measureTask.getTaskId();
            String expression = measureTask.getExpression();
            List<MeasurePlanBO> measurePlans = input.getMeasurePlans();
            // 拆解表达式
            List<String> planCodes = StringConvertUtil.expressionSplit(expression);
            if (CollectionUtils.isEmpty(planCodes)) {
                log.info("measure plan not find,taskId:{},expression:{}", taskId, expression);
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PLAN_MISS_ERROR.getDesc());
            }
            // 查询方案信息
            Map<String, MeasurePlanBO> planCodeAndMeasurePlanMap = measurePlans.stream()
                    .collect(Collectors.toMap(MeasurePlanBO::getPlanCode, measurePlanBO -> measurePlanBO, (k1, k2) -> k2));
            List<MeasureIndexTreeVo> subChildren = planCodes.stream()
                    .map(planCode -> {
                        MeasurePlanBO measurePlanBO = planCodeAndMeasurePlanMap.get(planCode);
                        MeasureIndexTreeVo measureIndexTreeVo = new MeasureIndexTreeVo();
                        measureIndexTreeVo.setIndexType(IndexTypeEnum.NUMBER.getCode());
                        measureIndexTreeVo.setIndexName(measurePlanBO.getPlanName());
                        measureIndexTreeVo.setIndexCode(planCode);
                        return measureIndexTreeVo;
                    })
                    .collect(Collectors.toList());
            // 2、将详单公式伪造成虚拟指标，进行公式计算，并方案计算结果保存
            MeasureIndexTreeVo virtualReportIndex = new MeasureIndexTreeVo();
            virtualReportIndex.setIndexType(IndexTypeEnum.NUMBER.getCode());
            virtualReportIndex.setIndexName(MeasureIndexCode.REPORT_VIRTUAL_INDEX.getDesc());
            virtualReportIndex.setIndexCode(MeasureIndexCode.REPORT_VIRTUAL_INDEX.getCode());
            virtualReportIndex.setLevel(1);
            virtualReportIndex.setSubIndexCodes(String.join(Constants.COMMA_EN, planCodes));
            virtualReportIndex.setSubChildren(subChildren);
            virtualReportIndex.setProcessType(IndexProcessTypeEnum.CUSTOM_GC.name());
            virtualReportIndex.setExpression(expression);
            input.setCurrentMeasureIndex(virtualReportIndex);
            // 3、执行计算
            this.tryExecuteMeasureIndex(input);
            // 4、任务计算是否成功
            this.isTaskRunSuccess(measureTask);
        } catch (CjjClientException e) {
            log.warn("calculate fail,input:{}", input, e);
            return MeasureCalculateOutput.builder()
                    .result(false)
                    .msg(e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("calculate error,input:{}", input, e);
            return MeasureCalculateOutput.builder()
                    .result(false)
                    .msg(MeasureExecError.PROCESS_UNKNOWN_ERROR.getDesc())
                    .build();
        }
        return MeasureCalculateOutput.builder()
                .result(true)
                .build();
    }

    /**
     * 方案发起的任务计算执行入口
     *
     * @param input input
     */
    private void expressionCalculate(MeasureCalculateInput input) {
        // 1、解析表达式为指标
        MeasureTask measureTask = input.getMeasureTask();
        String taskId = measureTask.getTaskId();
        String expression = measureTask.getExpression();
        List<String> indexCodes = StringConvertUtil.expressionSplit(expression);
        Set<MeasureIndexTreeVo> indexTreeVoSet = measureIndexManager.querySingleIndexTreeByIndexCodes(indexCodes);
        if (CollectionUtils.isEmpty(indexTreeVoSet)) {
            log.info("measure index tree not find,taskId:{},indexCodes:{}", taskId, indexCodes);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PLAN_INDEX_MISS_ERROR.getDesc());
        }
        // 2.1 获取指标的最大层级数
        Integer maxLevel = indexTreeVoSet.stream()
                .max(Comparator.comparing(MeasureIndexTreeVo::getLevel))
                .orElseThrow(() -> new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PLAN_INDEX_MISS_LEVEL_ERROR.getDesc()))
                .getLevel();
        // 2.2 从1(0层为原子指标，无需计算)开始向上层进行遍历，每一层均从tree上获取所有本层的指标
        List<MeasureIndexTreeVo> currentExecuteIndexList;
        for (int i = 1; i <= maxLevel; i++) {
            currentExecuteIndexList = measureIndexManager.getIndexTreeVosByLevel(indexTreeVoSet, i);
            log.info("wait execute,taskId:{},level:[{}],measure index:{}", taskId, i, JSON.toJSONString(currentExecuteIndexList));
            // 2.3 调用单个指标的计算单元
            List<Future<?>> futureList = this.executeMeasureIndex(input, currentExecuteIndexList);
            // 2.4 等待当前层所有指标计算完毕
            this.waitAllTaskFuture(taskId, futureList);
        }
        // 3、将方案公式伪造成虚拟指标，进行公式计算，并方案计算结果保存
        MeasureIndexTreeVo virtualPlanIndex = new MeasureIndexTreeVo();
        virtualPlanIndex.setIndexType(IndexProcessTypeEnum.CUSTOM_GC.getCode());
        virtualPlanIndex.setIndexName(MeasureIndexCode.PLAN_VIRTUAL_INDEX.getDesc());
        virtualPlanIndex.setIndexCode(MeasureIndexCode.PLAN_VIRTUAL_INDEX.getCode());
        virtualPlanIndex.setLevel(maxLevel + 1);
        virtualPlanIndex.setSubIndexCodes(String.join(Constants.COMMA_EN, indexCodes));
        virtualPlanIndex.setSubChildren(new ArrayList<>(indexTreeVoSet));
        virtualPlanIndex.setProcessType(IndexProcessTypeEnum.CUSTOM_GC.name());
        virtualPlanIndex.setExpression(expression);
        input.setCurrentMeasureIndex(virtualPlanIndex);
        this.tryExecuteMeasureIndex(input);
        // 4、方案任务计算是否成功
        this.isTaskRunSuccess(measureTask);
    }

    /**
     * 执行指标计算任务
     *
     * @param input            input
     * @param measureIndexList measureIndexList
     * @return List<Future < ?>>
     */
    private List<Future<?>> executeMeasureIndex(MeasureCalculateInput input, List<MeasureIndexTreeVo> measureIndexList) {
        MeasureTask measureTask = input.getMeasureTask();
        List<String> employees = input.getEmployees();
        String taskId = measureTask.getTaskId();
        List<Future<?>> futureList = new ArrayList<>();
        measureIndexList.forEach(measureIndexTreeVo -> {
            Future<?> future = realTaskExecutor.submit(() -> {
                // 2.3.1 单元计算过程单元内负责
                MeasureCalculateInput currentInput = new MeasureCalculateInput();
                currentInput.setMeasureTask(measureTask);
                currentInput.setEmployees(employees);
                currentInput.setCurrentMeasureIndex(measureIndexTreeVo);
                log.info("measure index start execute,taskId:{},indexTree:{}", taskId, JSON.toJSONString(measureIndexTreeVo));
                this.tryExecuteMeasureIndex(currentInput);
                log.info("measure index end execute,taskId:{},indexTree:{}", taskId, JSON.toJSONString(measureIndexTreeVo));
            });
            futureList.add(future);
        });
        return futureList;
    }

    /**
     * 等待所有任务完成
     *
     * @param taskId     任务Id
     * @param futureList futureList
     */
    private void waitAllTaskFuture(String taskId, List<Future<?>> futureList) {
        futureList.forEach(future -> {
            try {
                future.get();
            } catch (InterruptedException e) {
                log.error("calculate error,taskId:{}", taskId, e);
                throw new CjjClientException(ResponseCode.INTERRUPTED_EXCEPTION_ERROR.getCode(), ResponseCode.INTERRUPTED_EXCEPTION_ERROR.getMsg());
            } catch (ExecutionException e) {
                if (e.getCause() instanceof CjjClientException) {
                    log.warn("calculate fail,taskId:{}", taskId, e);
                    throw (CjjClientException) e.getCause();
                }
                log.error("calculate error,taskId:{}", taskId, e);
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PROCESS_UNKNOWN_ERROR.getDesc());
            }
        });
    }

    /**
     * 任务计算是否成功
     *
     * @param measureTask measureTask
     */
    private void isTaskRunSuccess(MeasureTask measureTask) {
        String taskId = measureTask.getTaskId();
        MeasureSubjectType subjectType = measureTask.getSubjectType();
        if (MeasureSubjectType.REPORT.equals(subjectType)) {
            // 校验详单是否计算成功
            int count = measureReportTaskResultDAO.countByTaskId(taskId);
            if (count == 0) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.REPORT_USER_RANGE_ERROR.getDesc());
            }
            return;
        }
        MeasureType measureType = measureTask.getMeasureType();
        int count;
        switch (measureType) {
            case TRIAL:
                // 校验方案试算是否计算成功
                count = measurePlanTrialResultDAO.countByTaskId(taskId);
                if (count == 0) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PLAN_USER_RANGE_ERROR.getDesc());
                }
                break;
            case PRODUCTION:
                // 校验方案实跑是否计算成功
                count = measurePlanTaskResultDAO.countByTaskId(taskId);
                if (count == 0) {
                    throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PLAN_USER_RANGE_ERROR.getDesc());
                }
                break;
            default:
                throw new CjjClientException(ResponseCode.UN_SUPPORT_ERROR.getCode(), ResponseCode.UN_SUPPORT_ERROR.getMsg());
        }
    }

    /**
     * 尝试加工当前指标
     *
     * @param input input
     */
    private void tryExecuteMeasureIndex(MeasureCalculateInput input) {
        try {
            this.executeMeasureIndex(input);
        } catch (CjjClientException e) {
            log.warn("calculate fail,input:{}", input, e);
            throw e;
        } catch (Exception e) {
            log.error("calculate error,input:{}", input, e);
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PROCESS_UNKNOWN_ERROR.getDesc());
        }
    }

    /**
     * 加工当前指标
     *
     * @param input input
     */
    private void executeMeasureIndex(MeasureCalculateInput input) {
        List<String> employees = input.getEmployees();
        MeasureTask measureTask = input.getMeasureTask();
        MeasureIndexTreeVo currentMeasureIndex = input.getCurrentMeasureIndex();
        // read
        List<MeasureReaderOutput> readerOutputList = this.readSubMeasureIndex(measureTask, currentMeasureIndex, employees);
        log.debug("measureTask:{},currentMeasureIndex:{},readerOutputList:{}", measureTask, currentMeasureIndex, readerOutputList);
        // process
        MeasureProcessorOutput processorOutput = this.processMeasureIndex(measureTask, currentMeasureIndex, readerOutputList);
        log.debug("measureTask:{},currentMeasureIndex:{},processorOutput:{}", measureTask, currentMeasureIndex, processorOutput);
        // write
        MeasureWriterInput writerInput = new MeasureWriterInput();
        writerInput.setMeasureTask(measureTask);
        writerInput.setCurrentMeasureIndex(currentMeasureIndex);
        writerInput.setEmployeeList(employees);
        writerInput.setReaderOutputList(readerOutputList);
        writerInput.setProcessorOutput(processorOutput);
        List<MeasureWriterOutput> writerOutputList = this.writeMeasureIndex(writerInput);
        log.info("measureTask:{},currentMeasureIndex:{},writerOutputList:{}", measureTask, currentMeasureIndex, writerOutputList);
    }

    /**
     * 读取子集指标值
     *
     * @param measureTask         任务
     * @param currentMeasureIndex 当前层指标
     * @param employeeNumbers     指定员工号
     * @return List<MeasureReaderOutput>
     */
    private List<MeasureReaderOutput> readSubMeasureIndex(MeasureTask measureTask,
                                                          MeasureIndexTreeVo currentMeasureIndex,
                                                          List<String> employeeNumbers) {
        List<MeasureIndexTreeVo> childrenMeasureIndex = currentMeasureIndex.getSubChildren();
        // 检查子指标是否存在，若不存在则抛出异常
        if (CollectionUtils.isEmpty(childrenMeasureIndex)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(),
                    MeasureExecError.CHILD_INDEX_MISS_ERROR.getDesc().replace(Constants.VALUE_PLACEHOLDER, currentMeasureIndex.getIndexName()));
        }
        // 初始化指标读取器的输入参数
        MeasureReaderInput readerInput = new MeasureReaderInput();
        readerInput.setMeasureTask(measureTask);
        readerInput.setEmployeeNumbers(employeeNumbers);
        readerInput.setAttendanceDateLimit(measureTask.getMeasureDate());
        // 处理日期范围限制条件
        String dateRange = currentMeasureIndex.getDateRange();
        if (StringUtils.isNotBlank(dateRange)) {
            readerInput.setDateRangeLimit(dateRange);
        }
        // 处理队列限制条件
        String queueCode = currentMeasureIndex.getQueueName();
        if (StringUtils.isNotBlank(queueCode) && !queueCode.contains(Constants.ALL)) {
            Set<String> queueCodesLimit = new HashSet<>(Arrays.asList(queueCode.split(Constants.COMMA_EN)));
            Set<String> queueNamesLimit = queueService.transformQueueCode(queueCodesLimit);
            readerInput.setQueueNamesLimit(queueNamesLimit);
        } else {
            //特殊情况：队列为空或者是全部的时候，要取跟方案相同业务线的队列
            Set<String> queueNamesLimit = queueService.getQueueCodeByTenantCode(measureTask.getTenantCode());
            readerInput.setQueueNamesLimit(queueNamesLimit);
        }
        // 处理作业标签限制条件
        String jobLabel = currentMeasureIndex.getJobLabel();
        if (StringUtils.isNotBlank(jobLabel) && !jobLabel.contains(Constants.ALL)) {
            readerInput.setJobLabelsLimit(new HashSet<>(Arrays.asList(jobLabel.split(Constants.COMMA_EN))));
        }
        // 处理职场限制条件
        String jobMarket = currentMeasureIndex.getWorkplace();
        if (StringUtils.isNotBlank(jobMarket) && !jobMarket.contains(Constants.ALL)) {
            readerInput.setJobMarketsLimit(new HashSet<>(Arrays.asList(jobMarket.split(Constants.COMMA_EN))));
        }
        // 处理绩效标识限制条件
        String specialTag = currentMeasureIndex.getSpecialTag();
        if (StringUtils.isNotBlank(specialTag) && !specialTag.contains(Constants.ALL)) {
            readerInput.setSpecialTagsLimit(new HashSet<>(Arrays.asList(specialTag.split(Constants.COMMA_EN))));
        }
        // 读取所有指标值
        return childrenMeasureIndex.stream()
                .map(childMeasureIndex -> {
                    readerInput.setIndexCode(childMeasureIndex.getIndexCode());
                    readerInput.setIndexSource(childMeasureIndex.getIndexSource());
                    AbstractReader reader = this.getReader(readerInput);
                    return reader.read(readerInput);
                }).collect(Collectors.toList());
    }

    /**
     * 计算当前指标
     *
     * @param measureTask         任务
     * @param currentMeasureIndex 当前层指标
     * @param readerOutputList    readerOutputList
     * @return MeasureProcessorOutput
     */
    private MeasureProcessorOutput processMeasureIndex(MeasureTask measureTask, MeasureIndexTreeVo currentMeasureIndex, List<MeasureReaderOutput> readerOutputList) {
        MeasureProcessorInput processorInput = new MeasureProcessorInput();
        processorInput.setMeasureTask(measureTask);
        processorInput.setCurrentMeasureIndex(currentMeasureIndex);
        processorInput.setReaderOutputList(readerOutputList);
        // 处理分组计算逻辑
        String groping = currentMeasureIndex.getGrouping();
        if (StringUtils.isNotBlank(groping) && !groping.contains(Constants.ALL)) {
            processorInput.setGrouping(new HashSet<>(Arrays.asList(groping.split(Constants.COMMA_EN))));
        }
        AbstractProcessor processor = this.getProcessor(processorInput);
        return processor.process(processorInput);
    }

    /**
     * 写入指标计算结果值
     *
     * @param writerInput input
     * @return List<MeasureWriterOutput>
     */
    private List<MeasureWriterOutput> writeMeasureIndex(MeasureWriterInput writerInput) {
        List<AbstractWriter> writerList = this.getWriter(writerInput);
        return writerList.parallelStream().map(writer -> writer.write(writerInput)).collect(Collectors.toList());
    }

    /**
     * 获取读取实现
     *
     * @param readerInput input
     * @return AbstractReader
     */
    private AbstractReader getReader(MeasureReaderInput readerInput) {
        Optional<AbstractReader> readerOptional = abstractReaderList.stream()
                .filter(reader -> reader.isSupport(readerInput))
                .findFirst();
        if (readerOptional.isPresent()) {
            return readerOptional.get();
        }
        log.info("cannot find reader,taskId:{},readerInput:{}", NpeUtil.getTaskId(readerInput), readerInput);
        throw new CjjClientException(ResponseCode.UN_SUPPORT_ERROR.getCode(), ResponseCode.UN_SUPPORT_ERROR.getMsg());
    }

    /**
     * 获取计算处理实现
     *
     * @param processorInput input
     * @return AbstractProcessor
     */
    private AbstractProcessor getProcessor(MeasureProcessorInput processorInput) {
        Optional<AbstractProcessor> processorOptional = abstractProcessList.stream()
                .filter(process -> process.isSupport(processorInput))
                .findFirst();
        if (processorOptional.isPresent()) {
            return processorOptional.get();
        }
        MeasureIndexTreeVo currentMeasureIndex = processorInput.getCurrentMeasureIndex();
        log.info("cannot find processor,taskId:{},currentMeasureIndex:{}", NpeUtil.getTaskId(processorInput), currentMeasureIndex);
        throw new CjjClientException(ResponseCode.UN_SUPPORT_ERROR.getCode(), ResponseCode.UN_SUPPORT_ERROR.getMsg());
    }

    /**
     * 获取写入实现
     *
     * @param writerInput input
     * @return List<AbstractWriter>
     */
    private List<AbstractWriter> getWriter(MeasureWriterInput writerInput) {
        List<AbstractWriter> writerList = abstractWriterList.stream()
                .filter(abstractWriter -> abstractWriter.isSupport(writerInput))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(writerList)) {
            MeasureIndexTreeVo currentMeasureIndex = writerInput.getCurrentMeasureIndex();
            log.info("cannot find writer,taskId:{},currentMeasureIndex:{}", NpeUtil.getTaskId(writerInput), currentMeasureIndex);
            return Collections.emptyList();
        }
        return writerList;
    }

}
