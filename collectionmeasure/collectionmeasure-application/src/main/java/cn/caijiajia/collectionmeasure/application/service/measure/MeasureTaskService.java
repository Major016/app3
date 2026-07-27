package cn.caijiajia.collectionmeasure.application.service.measure;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.*;
import cn.caijiajia.collectionmeasure.application.manager.EmailManager;
import cn.caijiajia.collectionmeasure.application.manager.constantconfig.ConstantConfigManager;
import cn.caijiajia.collectionmeasure.application.producer.PerformanceProducer;
import cn.caijiajia.collectionmeasure.application.service.measure.context.MeasureCalculateInput;
import cn.caijiajia.collectionmeasure.application.utils.*;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureCalculateOutput;
import cn.caijiajia.collectionmeasure.domain.message.PerformanceTaskCompleteMsg;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.*;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 测算任务
 *
 * @author duanchengmin
 * @version 1.0
 */
@Slf4j
@Service
public class MeasureTaskService {
    @Resource
    private ConstantConfigManager constantConfigManager;
    @Resource
    private EmailManager emailManager;
    @Resource
    private MeasurePlanDAO measurePlanDAO;
    @Resource
    private MeasureIndexInfoDAO measureIndexInfoDao;
    @Resource
    private MeasurePlanTrialTaskDAO measurePlanTrialTaskDAO;
    @Resource
    private MeasurePlanTaskDAO measurePlanTaskDAO;
    @Resource
    private MeasurePlanHistoryTaskDAO measurePlanHistoryTaskDAO;
    @Resource
    private MeasurePlanTrialResultDAO measurePlanTrialResultDAO;
    @Resource
    private MeasurePlanTaskResultDAO measurePlanTaskResultDAO;
    @Resource
    private MeasurePlanHistoryTaskResultDAO measurePlanHistoryTaskResultDAO;
    @Resource
    private MeasurePlanTaskResultDetailDAO measurePlanTaskResultDetailDAO;
    @Resource
    private MeasurePlanTrialResultDetailDAO measurePlanTrialResultDetailDAO;
    @Resource
    private MeasurePlanHistoryTaskDetailDAO measurePlanHistoryTaskDetailDAO;
    @Resource
    private MeasurePlanTrialTaskConverter measurePlanTrialTaskConverter;
    @Resource
    private MeasurePlanTaskConverter measurePlanTaskConverter;
    @Resource
    private MeasurePlanTrialResultDetailConverter measurePlanTrialResultDetailConverter;
    @Resource
    private MeasurePlanTaskResultDetailConverter measurePlanTaskResultDetailConverter;
    @Resource
    private MeasurePlanHistoryTaskConverter measurePlanHistoryTaskConverter;
    @Resource
    private MeasurePlanHistoryTaskResultConverter measurePlanHistoryTaskResultConverter;
    @Resource
    private MeasurePlanHistoryTaskDetailConverter measurePlanHistoryTaskDetailConverter;
    @Resource
    private MeasureCalculateService measureCalculateService;
    @Resource
    private MeasureTransactionalService measureTransactionalService;
    @Resource
    private PerformanceProducer performanceProducer;
    @Resource
    private Configs configs;

    /**
     * 基础信息指标Code
     */
    private final List<MeasureIndexCode> BASE_MEASURE_INDEX = Arrays.asList(
            MeasureIndexCode.MEASURE_DATE,
            MeasureIndexCode.REAL_NAME,
            MeasureIndexCode.USER_NAME,
            MeasureIndexCode.EMPLOYEE_NUMBER,
            MeasureIndexCode.JOB_MARKET,
            MeasureIndexCode.DIRECTOR,
            MeasureIndexCode.SUPERVISOR,
            MeasureIndexCode.QUEUE_NAME,
            MeasureIndexCode.JOB_LABEL,
            MeasureIndexCode.PLAN_VIRTUAL_INDEX);

    /**
     * 实跑列表查询
     *
     * @param req req
     * @return PageResponse<TaskListResp>
     */
    public PageResponse<TaskListResp> getTaskList(TaskListQueryReq req) {
        String planCode = req.getPlanCode();
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(planCode, CommonFlag.NO.getCodeIntValue());
        if (measurePlan == null) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案不存在，请检查！");
        }
        MeasurePlanTaskExample example = new MeasurePlanTaskExample();
        MeasurePlanTaskExample.Criteria criteria = example.createCriteria();
        criteria.andPlanCodeEqualTo(planCode);
        if (StringUtils.isNotBlank(req.getTaskStatus())) {
            criteria.andStatusEqualTo(req.getTaskStatus());
        }
        if (Objects.nonNull(req.getTimeStart())) {
            criteria.andCreatedAtGreaterThanOrEqualTo(req.getTimeStart());
        }
        if (Objects.nonNull(req.getTimeEnd())) {
            criteria.andCreatedAtLessThanOrEqualTo(req.getTimeEnd());
        }
        example.setOrderByClause("created_at desc");
        try (Page<MeasurePlanTask> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            List<MeasurePlanTask> measurePlanTaskList = measurePlanTaskDAO.selectByExample(example);

            List<TaskListResp> respList = measurePlanTaskList.stream()
                    .map(measurePlanTask -> {
                        TaskListResp resp = measurePlanTaskConverter.planTask2TaskListResp(measurePlanTask);
                        resp.setScene(measurePlan.getScene());
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResponse.of(page.getTotal(), page.getPages(), respList);
        }
    }

    /**
     * 方案实跑任务删除
     *
     * @param req req
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(TaskDeleteReq req) {
        MeasurePlanTask task = measurePlanTaskDAO.selectByTaskId(req.getTaskId());
        if (task == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "任务不存在，请检查！");
        }
        if (!MeasureTaskStatus.SUCCESS.getCode().equals(task.getStatus())
                && !MeasureTaskStatus.FAIL.getCode().equals(task.getStatus())) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "仅允许删除成功、失败状态的任务！");
        }
        // move task
        MeasurePlanHistoryTask historyTask = measurePlanHistoryTaskConverter.toMeasurePlanHistoryTask(task);
        historyTask.setTaskType(MeasureTaskType.REAL.getCode());
        measurePlanHistoryTaskDAO.insertSelective(historyTask);
        // delete task
        measurePlanTaskDAO.deleteByPrimaryKey(task.getId());
        List<MeasurePlanTaskResult> taskResultList = measurePlanTaskResultDAO.selectByTaskId(task.getTaskId());
        if (CollectionUtils.isNotEmpty(taskResultList)) {
            // move result
            List<MeasurePlanHistoryTaskResult> historyTaskResultList = measurePlanHistoryTaskResultConverter.toMeasurePlanHistoryTaskResult(taskResultList);
            measurePlanHistoryTaskResultDAO.batchInsertSelective(historyTaskResultList);
            // delete result
            MeasurePlanTaskResultExample taskResultExample = new MeasurePlanTaskResultExample();
            taskResultExample.createCriteria().andIdIn(taskResultList.stream().map(MeasurePlanTaskResult::getId).collect(Collectors.toList()));
            measurePlanTaskResultDAO.deleteByExample(taskResultExample);
        }
        List<MeasurePlanTaskResultDetail> taskDetailList = measurePlanTaskResultDetailDAO.selectByTaskId(task.getTaskId());
        if (CollectionUtils.isNotEmpty(taskDetailList)) {
            // move detail
            List<MeasurePlanHistoryTaskDetail> historyTaskDetailList = measurePlanHistoryTaskDetailConverter.toMeasurePlanHistoryTaskDetail(taskDetailList);
            measurePlanHistoryTaskDetailDAO.batchInsertSelective(historyTaskDetailList);
            // delete detail
            MeasurePlanTaskResultDetailExample taskDetailExample = new MeasurePlanTaskResultDetailExample();
            taskDetailExample.createCriteria().andIdIn(taskDetailList.stream().map(MeasurePlanTaskResultDetail::getId).collect(Collectors.toList()));
            measurePlanTaskResultDetailDAO.deleteByExample(taskDetailExample);
        }
    }

    /**
     * 试跑列表查询
     *
     * @param req req
     * @return PageResponse<TaskListResp>
     */
    public PageResponse<TaskListResp> getTrialTaskList(TaskListQueryReq req) {
        String planCode = req.getPlanCode();
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(planCode, CommonFlag.NO.getCodeIntValue());
        if (measurePlan == null) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案不存在，请检查！");
        }
        MeasurePlanTrialTaskExample example = new MeasurePlanTrialTaskExample();
        MeasurePlanTrialTaskExample.Criteria criteria = example.createCriteria();
        criteria.andPlanCodeEqualTo(planCode);
        if (StringUtils.isNotBlank(req.getTaskStatus())) {
            criteria.andStatusEqualTo(req.getTaskStatus());
        }
        if (Objects.nonNull(req.getTimeStart())) {
            criteria.andCreatedAtGreaterThanOrEqualTo(req.getTimeStart());
        }
        if (Objects.nonNull(req.getTimeEnd())) {
            criteria.andCreatedAtLessThanOrEqualTo(req.getTimeEnd());
        }
        example.setOrderByClause("created_at desc");
        try (Page<MeasurePlanTrialTask> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            List<MeasurePlanTrialTask> measurePlanTrialTaskList = measurePlanTrialTaskDAO.selectByExample(example);
            List<TaskListResp> respList = measurePlanTrialTaskList.stream()
                    .map(measurePlanTrialTask -> {
                        TaskListResp resp = measurePlanTrialTaskConverter.planTrailTask2TaskListResp(measurePlanTrialTask);
                        resp.setScene(measurePlan.getScene());
                        return resp;
                    })
                    .collect(Collectors.toList());
            return PageResponse.of(page.getTotal(), page.getPages(), respList);
        }
    }

    /**
     * 方案试跑任务删除
     *
     * @param req req
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteTrialTask(TrialTaskDeleteReq req) {
        MeasurePlanTrialTask task = measurePlanTrialTaskDAO.selectByTaskId(req.getTaskId());
        if (task == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "任务不存在，请检查！");
        }
        if (!MeasureTaskStatus.SUCCESS.getCode().equals(task.getStatus())
                && !MeasureTaskStatus.FAIL.getCode().equals(task.getStatus())) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "仅允许删除成功、失败状态的任务！");
        }
        // move task
        MeasurePlanHistoryTask historyTask = measurePlanHistoryTaskConverter.trialToMeasurePlanHistoryTask(task);
        historyTask.setTaskType(MeasureTaskType.TRIAL.getCode());
        measurePlanHistoryTaskDAO.insertSelective(historyTask);
        // delete task
        measurePlanTrialTaskDAO.deleteByPrimaryKey(task.getId());
        List<MeasurePlanTrialResult> taskResultList = measurePlanTrialResultDAO.selectByTaskId(task.getTaskId());
        if (CollectionUtils.isNotEmpty(taskResultList)) {
            // move result
            List<MeasurePlanHistoryTaskResult> historyTaskResultList = measurePlanHistoryTaskResultConverter.trialToMeasurePlanHistoryTaskResult(taskResultList);
            measurePlanHistoryTaskResultDAO.batchInsertSelective(historyTaskResultList);
            // delete result
            MeasurePlanTrialResultExample taskResultExample = new MeasurePlanTrialResultExample();
            taskResultExample.createCriteria().andIdIn(taskResultList.stream().map(MeasurePlanTrialResult::getId).collect(Collectors.toList()));
            measurePlanTrialResultDAO.deleteByExample(taskResultExample);
        }
        List<MeasurePlanTrialResultDetail> taskDetailList = measurePlanTrialResultDetailDAO.selectByTaskId(task.getTaskId());
        if (CollectionUtils.isNotEmpty(taskDetailList)) {
            // move detail
            List<MeasurePlanHistoryTaskDetail> historyTaskDetailList = measurePlanHistoryTaskDetailConverter.trialToMeasurePlanHistoryTaskDetail(taskDetailList);
            measurePlanHistoryTaskDetailDAO.batchInsertSelective(historyTaskDetailList);
            // delete detail
            MeasurePlanTrialResultDetailExample taskDetailExample = new MeasurePlanTrialResultDetailExample();
            taskDetailExample.createCriteria().andIdIn(taskDetailList.stream().map(MeasurePlanTrialResultDetail::getId).collect(Collectors.toList()));
            measurePlanTrialResultDetailDAO.deleteByExample(taskDetailExample);
        }
    }

    /**
     * 实跑任务明细-下载
     *
     * @param req req
     * @return TaskResultDetailPageResp<List < String>>
     */
    public TaskResultDetailPageResp<List<String>> getTaskDetailForDownload(TaskDetailQueryReq req) {
        String taskId = req.getTaskId();
        Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap = this.getAllIndexCodeMapByTaskId(taskId);
        MeasurePlanTaskResultExample example = this.buildMeasurePlanTaskResultExample(req);
        try (Page<MeasurePlanTrialResult> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            List<MeasurePlanTaskResult> measurePlanTaskResultList = measurePlanTaskResultDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(measurePlanTaskResultList)) {
                return this.assembleTaskResultDetailPageResp(page, indexCodeAndTaskResultIndexRespMap, Collections.emptyList());
            }
            // 获取当前页员工工号集合
            List<String> employeeNumberList = measurePlanTaskResultList.stream().map(MeasurePlanTaskResult::getEmployeeNumber).collect(Collectors.toList());
            // 获取实跑任务
            MeasurePlanTask measurePlanTask = measurePlanTaskDAO.selectByTaskId(taskId);
            //获取plan的业务线
            String planCode = measurePlanTask.getPlanCode();
            MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(planCode, 0);
            String tenantCode = measurePlan.getTenantCode();
            String measureDateStr = DateUtils.convert2Str(measurePlanTask.getMeasureDate(), DateUtils.YMD2);
            // 获取指标明细
            List<MeasurePlanTaskResultDetail> measurePlanTaskResultDetailList = measurePlanTaskResultDetailDAO.selectByTaskIdAndEmployeeNumbers(req.getTaskId(), employeeNumberList);
            // 组装
            List<List<TaskResultDetailResp>> taskResultDetailRespList = this.assembleMeasureTaskResultResp(measureDateStr, indexCodeAndTaskResultIndexRespMap, measurePlanTaskResultList, measurePlanTaskResultDetailList, tenantCode);
            List<List<String>> resultList = this.fillEmptyResultDetail(indexCodeAndTaskResultIndexRespMap, taskResultDetailRespList);
            return this.assembleTaskResultDetailPageResp(page, indexCodeAndTaskResultIndexRespMap, resultList);
        }
    }

    /**
     * 试跑任务明细-页面
     *
     * @param req req
     * @return TaskResultDetailPageResp
     */
    public TaskResultDetailPageResp<Map<String, String>> getTrialTaskDetailForView(TaskDetailQueryReq req) {
        String taskId = req.getTaskId();
        MeasurePlanTrialTask task = measurePlanTrialTaskDAO.selectByTaskId(taskId);
        if (task == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "任务不存在，请检查！");
        }
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(task.getPlanCode(), CommonFlag.NO.getCodeIntValue());
        if (measurePlan == null) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案不存在，请检查！");
        }
        Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap = this.getAllIndexCodeMapByTrialTaskId(taskId);
        MeasurePlanTrialResultExample example = this.buildMeasurePlanTrialResultExample(req);
        try (Page<MeasurePlanTrialResult> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            List<MeasurePlanTrialResult> measurePlanTrialResultList = measurePlanTrialResultDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(measurePlanTrialResultList)) {
                return this.assembleTaskResultDetailPageRespMap(page, indexCodeAndTaskResultIndexRespMap, Collections.emptyList());
            }
            // 获取当前页员工工号集合
            List<String> employeeNumberList = measurePlanTrialResultList.stream().map(MeasurePlanTrialResult::getEmployeeNumber).collect(Collectors.toList());
            // 获取试跑任务
            MeasurePlanTrialTask measurePlanTrialTask = measurePlanTrialTaskDAO.selectByTaskId(taskId);
            //获取业务线
            String tenantCode = measurePlan.getTenantCode();
            String measureDateStr = DateUtils.convert2Str(measurePlanTrialTask.getMeasureDate(), DateUtils.YMD2);
            // 获取指标明细
            List<MeasurePlanTrialResultDetail> measurePlanTrialResultDetailList = measurePlanTrialResultDetailDAO.selectByTaskIdAndEmployeeNumbers(taskId, employeeNumberList);
            // 组装
            List<List<TaskResultDetailResp>> taskResultDetailRespList = this.assembleMeasureTrialTaskResultResp(measureDateStr, indexCodeAndTaskResultIndexRespMap, measurePlanTrialResultList, measurePlanTrialResultDetailList, tenantCode);
            return this.assembleTaskResultDetailPageRespMap(page, indexCodeAndTaskResultIndexRespMap, taskResultDetailRespList);
        }
    }

    /**
     * 试跑任务明细-下载
     *
     * @param req req
     * @return TaskResultDetailPageResp<List < String>>
     */
    private TaskResultDetailPageResp<List<String>> getTrialTaskDetailForDownload(TaskDetailQueryReq req) {
        String taskId = req.getTaskId();
        Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap = this.getAllIndexCodeMapByTrialTaskId(taskId);
        MeasurePlanTrialResultExample example = this.buildMeasurePlanTrialResultExample(req);
        try (Page<MeasurePlanTrialResult> page = PageHelper.startPage(req.getPageNum(), req.getPageSize())) {
            List<MeasurePlanTrialResult> measurePlanTrialResultList = measurePlanTrialResultDAO.selectByExample(example);
            if (CollectionUtils.isEmpty(measurePlanTrialResultList)) {
                return this.assembleTaskResultDetailPageResp(page, indexCodeAndTaskResultIndexRespMap, Collections.emptyList());
            }
            // 获取当前页员工工号集合
            List<String> employeeNumberList = measurePlanTrialResultList.stream().map(MeasurePlanTrialResult::getEmployeeNumber).collect(Collectors.toList());
            // 获取试跑任务
            MeasurePlanTrialTask measurePlanTrialTask = measurePlanTrialTaskDAO.selectByTaskId(taskId);
            String measureDateStr = DateUtils.convert2Str(measurePlanTrialTask.getMeasureDate(), DateUtils.YMD2);
            //业务线
            MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(measurePlanTrialTask.getPlanCode(), CommonFlag.NO.getCodeIntValue());
            String tenantCode = measurePlan.getTenantCode();
            // 获取指标明细
            List<MeasurePlanTrialResultDetail> measurePlanTrialResultDetailList = measurePlanTrialResultDetailDAO.selectByTaskIdAndEmployeeNumbers(req.getTaskId(), employeeNumberList);
            // 组装
            List<List<TaskResultDetailResp>> taskResultDetailRespList = this.assembleMeasureTrialTaskResultResp(measureDateStr, indexCodeAndTaskResultIndexRespMap, measurePlanTrialResultList, measurePlanTrialResultDetailList, tenantCode);
            List<List<String>> resultList = this.fillEmptyResultDetail(indexCodeAndTaskResultIndexRespMap, taskResultDetailRespList);
            return this.assembleTaskResultDetailPageResp(page, indexCodeAndTaskResultIndexRespMap, resultList);
        }
    }

    /**
     * 方案实跑任务明细下载
     *
     * @param req req
     * @return TaskResultDownloadResp
     */
    public TaskResultDownloadResp downloadTaskDetail(TaskResultDownloadReq req) {
        String taskId = req.getTaskId();
        MeasurePlanTask measurePlanTask = measurePlanTaskDAO.selectByTaskId(taskId);
        if (measurePlanTask == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "任务不存在，请检查！");
        }
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(measurePlanTask.getPlanCode(), CommonFlag.NO.getCodeIntValue());
        if (measurePlan == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "方案不存在，请检查！");
        }
        // 任务执行失败
        String status = measurePlanTask.getStatus();
        if (MeasureTaskStatus.FAIL.getCode().equals(status)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), measurePlanTask.getFailReason());
        }
        TaskDetailQueryReq taskDetailQueryReq = new TaskDetailQueryReq();
        taskDetailQueryReq.setTaskId(taskId);
        int total = measurePlanTaskResultDAO.countByExample(this.buildMeasurePlanTaskResultExample(taskDetailQueryReq));
        taskDetailQueryReq.setPageNum(1);
        taskDetailQueryReq.setPageSize(total);
        TaskResultDetailPageResp<List<String>> measureResultPageResp = this.getTaskDetailForDownload(taskDetailQueryReq);
        if (measureResultPageResp == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PLAN_USER_RANGE_ERROR.getDesc());
        }
        List<TaskResultIndexResp> tableTitle = measureResultPageResp.getTableTitle();
        PageResponse<List<String>> tableBody = measureResultPageResp.getTableBody();
        if (CollectionUtils.isEmpty(tableTitle) || tableBody == null || CollectionUtils.isEmpty(tableBody.getList())) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PLAN_USER_RANGE_ERROR.getDesc());
        }
        List<List<String>> head = tableTitle.stream()
                .map(TaskResultIndexResp::getIndexName)
                .map(Collections::singletonList)
                .collect(Collectors.toList());
        List<List<String>> data = tableBody.getList();
        List<ConstantConfig> constantConfigList = constantConfigManager.queryByParentParamCode(ConstantConfigCode.USE_SCENE.getCode());
        String scene = constantConfigManager.getTargetParamName(constantConfigList, measurePlan.getScene());
        TaskResultDownloadResp resp = new TaskResultDownloadResp();
        resp.setFileName(this.generateTrialTaskDetailFileName(measurePlan.getPlanName(), scene, false));
        resp.setHead(head);
        resp.setData(data);
        return resp;
    }

    /**
     * 方案试跑任务明细下载
     *
     * @param req req
     * @return TaskResultDownloadResp
     */
    public TaskResultDownloadResp downloadTrialTaskDetail(TaskResultDownloadReq req) {
        String taskId = req.getTaskId();
        MeasurePlanTrialTask measurePlanTrialTask = measurePlanTrialTaskDAO.selectByTaskId(taskId);
        if (measurePlanTrialTask == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "任务不存在，请检查！");
        }
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(measurePlanTrialTask.getPlanCode(), CommonFlag.NO.getCodeIntValue());
        if (measurePlan == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "方案不存在，请检查！");
        }
        // 任务执行失败
        String status = measurePlanTrialTask.getStatus();
        if (MeasureTaskStatus.FAIL.getCode().equals(status)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), measurePlanTrialTask.getFailReason());
        }
        TaskDetailQueryReq taskDetailQueryReq = new TaskDetailQueryReq();
        taskDetailQueryReq.setTaskId(taskId);
        int total = measurePlanTrialResultDAO.countByExample(this.buildMeasurePlanTrialResultExample(taskDetailQueryReq));
        taskDetailQueryReq.setPageNum(1);
        taskDetailQueryReq.setPageSize(total);
        TaskResultDetailPageResp<List<String>> measureResultPageResp = this.getTrialTaskDetailForDownload(taskDetailQueryReq);
        List<TaskResultIndexResp> tableTitle = measureResultPageResp.getTableTitle();
        PageResponse<List<String>> tableBody = measureResultPageResp.getTableBody();
        if (CollectionUtils.isEmpty(tableTitle) || tableBody == null || CollectionUtils.isEmpty(tableBody.getList())) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), MeasureExecError.PLAN_USER_RANGE_ERROR.getDesc());
        }
        List<List<String>> head = tableTitle.stream()
                .map(TaskResultIndexResp::getIndexName)
                .map(Collections::singletonList).collect(Collectors.toList());
        List<List<String>> data = tableBody.getList();
        List<ConstantConfig> constantConfigList = constantConfigManager.queryByParentParamCode(ConstantConfigCode.USE_SCENE.getCode());
        String scene = constantConfigManager.getTargetParamName(constantConfigList, measurePlan.getScene());
        TaskResultDownloadResp resp = new TaskResultDownloadResp();
        resp.setFileName(this.generateTrialTaskDetailFileName(measurePlan.getPlanName(), scene, true));
        resp.setHead(head);
        resp.setData(data);
        return resp;
    }

    /**
     * 方案实跑任务明细发送
     *
     * @param req req
     */
    public void sendTaskDetail(TaskResultSendReq req) {
        // check
        this.checkBeforeSendTaskDetail(req);
        // send
        List<Map<String, String>> attachmentsMaps = req.getTaskIds().stream()
                .map(taskId -> {
                    TaskResultDownloadReq downloadReq = new TaskResultDownloadReq();
                    downloadReq.setTaskId(taskId);
                    TaskResultDownloadResp resp = this.downloadTaskDetail(downloadReq);
                    byte[] fileContent = EasyExcelUtil.buildCsvContent(resp.getHead(), resp.getData());
                    return emailManager.uploadEmailAttachment(resp.getFileName(), fileContent, FileType.csv.name());
                })
                .collect(Collectors.toList());
        emailManager.sendEmail(req.getEmails(), attachmentsMaps, emailManager.configs.getEmailConfigDTO().getMeasureTaskSendConfig());
    }

    /**
     * 方案试跑任务明细发送
     *
     * @param req req
     */
    public void sendTrialTaskDetail(TaskResultSendReq req) {
        // check
        this.checkBeforeSendTrialTaskDetail(req);
        // send
        List<Map<String, String>> attachmentsMaps = req.getTaskIds().stream()
                .map(taskId -> {
                    TaskResultDownloadReq downloadReq = new TaskResultDownloadReq();
                    downloadReq.setTaskId(taskId);
                    TaskResultDownloadResp resp = this.downloadTrialTaskDetail(downloadReq);
                    byte[] fileContent = EasyExcelUtil.buildCsvContent(resp.getHead(), resp.getData());
                    return emailManager.uploadEmailAttachment(resp.getFileName(), fileContent, FileType.csv.name());
                }).collect(Collectors.toList());
        emailManager.sendEmail(req.getEmails(), attachmentsMaps, emailManager.configs.getEmailConfigDTO().getMeasureTaskSendConfig());
    }

    /**
     * 方案实跑任务明细发送-校验
     *
     * @param req req
     */
    private void checkBeforeSendTaskDetail(TaskResultSendReq req) {
        // email check
        this.checkEmail(req);
        // status check
        List<String> taskIds = req.getTaskIds();
        int count = measurePlanTaskDAO.countByTaskIdAndStatus(taskIds, MeasureTaskStatus.SUCCESS.getCode());
        if (count != taskIds.size()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "仅成功结果可以发送邮件！");
        }
    }

    /**
     * 方案试跑任务明细发送-校验
     *
     * @param req req
     */
    private void checkBeforeSendTrialTaskDetail(TaskResultSendReq req) {
        // email check
        this.checkEmail(req);
        // status check
        List<String> taskIds = req.getTaskIds();
        int count = measurePlanTrialTaskDAO.countByTaskIdAndStatus(taskIds, MeasureTaskStatus.SUCCESS.getCode());
        if (count != taskIds.size()) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "仅成功结果可以发送邮件！");
        }
    }

    /**
     * 校验邮件
     *
     * @param req req
     */
    private static void checkEmail(TaskResultSendReq req) {
        List<String> emails = req.getEmails();
        emails.forEach(email -> {
            boolean isEmail = PatternUtil.checkEmail(email);
            if (!isEmail) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "请填写正确的邮箱地址！");
            }
        });
    }

    /**
     * 根据实跑taskId获取所有的指标Code
     *
     * @param taskId 任务Id
     * @return Map<String, TaskResultIndexResp>
     */
    private Map<String, TaskResultIndexResp> getAllIndexCodeMapByTrialTaskId(String taskId) {
        List<String> dynamicIndexCodeList = measurePlanTrialResultDetailDAO.selectIndexCodeByTaskId(taskId);
        return this.getAllIndexCodeMapByTaskId(dynamicIndexCodeList);
    }

    /**
     * 根据实跑taskId获取所有的指标Code
     *
     * @param taskId 任务Id
     * @return Map<String, TaskResultIndexResp>
     */
    private Map<String, TaskResultIndexResp> getAllIndexCodeMapByTaskId(String taskId) {
        List<String> dynamicIndexCodeList = measurePlanTaskResultDetailDAO.selectIndexCodeByTaskId(taskId);
        return this.getAllIndexCodeMapByTaskId(dynamicIndexCodeList);
    }

    /**
     * 根据指标Code获取所有的指标CodeMap
     *
     * @param dynamicIndexCodeList dynamicIndexCodeList
     * @return Map<String, TaskResultIndexResp>
     */
    private Map<String, TaskResultIndexResp> getAllIndexCodeMapByTaskId(List<String> dynamicIndexCodeList) {
        Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap = this.getBaseMeasureIndexConfig();
        if (CollectionUtils.isEmpty(dynamicIndexCodeList)) {
            return indexCodeAndTaskResultIndexRespMap;
        }
        List<MeasureIndexInfo> measureIndexInfoList = measureIndexInfoDao.selectByIndexCodeList(dynamicIndexCodeList);
        measureIndexInfoList.forEach(measureIndexInfo -> {
            String indexCode = measureIndexInfo.getIndexCode();
            TaskResultIndexResp resp = new TaskResultIndexResp();
            resp.setIndexCode(indexCode);
            resp.setIndexName(measureIndexInfo.getIndexName());
            resp.setSort(measureIndexInfo.getLevel());
            indexCodeAndTaskResultIndexRespMap.put(indexCode, resp);
        });
        return indexCodeAndTaskResultIndexRespMap;
    }

    /**
     * 组装实跑结果
     *
     * @param measureDateStr                     绩效日期
     * @param indexCodeAndTaskResultIndexRespMap 指标
     * @param measurePlanTaskResultList          结果
     * @param measurePlanTaskResultDetailList    结果明细
     * @param tenantCode                         业务线
     * @return List<List < TaskResultDetailResp>>
     */
    private List<List<TaskResultDetailResp>> assembleMeasureTaskResultResp(String measureDateStr,
                                                                           Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap,
                                                                           List<MeasurePlanTaskResult> measurePlanTaskResultList,
                                                                           List<MeasurePlanTaskResultDetail> measurePlanTaskResultDetailList,
                                                                           String tenantCode) {
        Map<String, List<MeasurePlanTaskResultDetail>> employeeNumberAndResultDetailMap = measurePlanTaskResultDetailList.stream()
                .collect(Collectors.groupingBy(MeasurePlanTaskResultDetail::getEmployeeNumber));
        // 组合
        return measurePlanTaskResultList.stream()
                .map(measurePlanTrialResult -> {
                    // 基本信息
                    List<TaskResultDetailResp> baseDetails = this.getBaseMeasureIndexTaskResult(measureDateStr, measurePlanTrialResult, tenantCode);
                    String employeeNumber = measurePlanTrialResult.getEmployeeNumber();
                    List<MeasurePlanTaskResultDetail> measurePlanTrialResultDetails = employeeNumberAndResultDetailMap.get(employeeNumber);
                    if (CollectionUtils.isEmpty(measurePlanTrialResultDetails)) {
                        return baseDetails;
                    }
                    // 动态指标
                    List<TaskResultDetailResp> dynamicDetails = measurePlanTrialResultDetails.stream()
                            .map(measurePlanTrialResultDetail -> {
                                TaskResultDetailResp resp = measurePlanTaskResultDetailConverter.planTaskResultDetail2ResultDetailResp(measurePlanTrialResultDetail);
                                String indexCode = resp.getIndexCode();
                                TaskResultIndexResp resultIndexResp = indexCodeAndTaskResultIndexRespMap.get(indexCode);
                                if (resultIndexResp == null) {
                                    return null;
                                }
                                resp.setSort(resultIndexResp.getSort());
                                String result = measurePlanTrialResultDetail.getIndexResult();
                                resp.setResult(StringUtils.isBlank(result) ? measurePlanTrialResultDetail.getIndexMsg() : result);
                                return resp;
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                    baseDetails.addAll(dynamicDetails);
                    return baseDetails;
                })
                .collect(Collectors.toList());
    }

    /**
     * 组装试跑结果
     *
     * @param measureDateStr                     绩效日期
     * @param indexCodeAndTaskResultIndexRespMap 指标
     * @param measurePlanTrialResultList         试算结果
     * @param measurePlanTrialResultDetailList   试算结果明细
     * @param tenantCode                         业务线
     * @return List<List < TaskResultDetailResp>>
     */
    private List<List<TaskResultDetailResp>> assembleMeasureTrialTaskResultResp(String measureDateStr,
                                                                                Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap,
                                                                                List<MeasurePlanTrialResult> measurePlanTrialResultList,
                                                                                List<MeasurePlanTrialResultDetail> measurePlanTrialResultDetailList,
                                                                                String tenantCode) {
        Map<String, List<MeasurePlanTrialResultDetail>> employeeNumberAndResultDetailMap = measurePlanTrialResultDetailList.stream()
                .collect(Collectors.groupingBy(MeasurePlanTrialResultDetail::getEmployeeNumber));
        // 组合
        return measurePlanTrialResultList.stream()
                .map(measurePlanTrialResult -> {
                    // 基本信息
                    List<TaskResultDetailResp> baseDetails = this.getBaseMeasureIndexTrialResult(measureDateStr, measurePlanTrialResult, tenantCode);
                    String employeeNumber = measurePlanTrialResult.getEmployeeNumber();
                    List<MeasurePlanTrialResultDetail> measurePlanTrialResultDetails = employeeNumberAndResultDetailMap.get(employeeNumber);
                    if (CollectionUtils.isEmpty(measurePlanTrialResultDetails)) {
                        return baseDetails;
                    }
                    // 动态指标
                    List<TaskResultDetailResp> dynamicDetails = measurePlanTrialResultDetails.stream()
                            .map(measurePlanTrialResultDetail -> {
                                TaskResultDetailResp resp = measurePlanTrialResultDetailConverter.planTrialResultDetail2ResultDetailResp(measurePlanTrialResultDetail);
                                String indexCode = resp.getIndexCode();
                                TaskResultIndexResp resultIndexResp = indexCodeAndTaskResultIndexRespMap.get(indexCode);
                                if (resultIndexResp == null) {
                                    return null;
                                }
                                resp.setSort(resultIndexResp.getSort());
                                String result = measurePlanTrialResultDetail.getIndexResult();
                                resp.setResult(StringUtils.isBlank(result) ? measurePlanTrialResultDetail.getIndexMsg() : result);
                                return resp;
                            })
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                    baseDetails.addAll(dynamicDetails);
                    return baseDetails;
                })
                .collect(Collectors.toList());
    }

    /**
     * 组装实跑｜试跑结果
     *
     * @param page                               分页
     * @param indexCodeAndTaskResultIndexRespMap 指标
     * @param resultList                         结果
     * @return TaskResultDetailPageResp<List < String>>
     */
    private TaskResultDetailPageResp<List<String>> assembleTaskResultDetailPageResp(Page<MeasurePlanTrialResult> page,
                                                                                    Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap,
                                                                                    List<List<String>> resultList) {
        // 表头
        TaskResultDetailPageResp<List<String>> resp = this.assembleTaskResultDetailPageResp(indexCodeAndTaskResultIndexRespMap);
        // 表体
        resp.setTableBody(PageResponse.of(page.getTotal(), page.getPages(), resultList));
        return resp;
    }

    /**
     * 组装实跑｜试跑结果
     *
     * @param page                               分页
     * @param indexCodeAndTaskResultIndexRespMap 指标
     * @param resultDetailRespList               结果
     * @return TaskResultDetailPageResp<Map < String, String>>
     */
    private TaskResultDetailPageResp<Map<String, String>> assembleTaskResultDetailPageRespMap(Page<MeasurePlanTrialResult> page,
                                                                                              Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap,
                                                                                              List<List<TaskResultDetailResp>> resultDetailRespList) {
        // 表头
        TaskResultDetailPageResp<Map<String, String>> resp = this.assembleTaskResultDetailPageResp(indexCodeAndTaskResultIndexRespMap);
        // 表体
        List<Map<String, String>> tableBodyList = resultDetailRespList.stream()
                .map(list -> list.stream()
                        .filter(taskResultDetailResp -> null != taskResultDetailResp.getResult())
                        .collect(Collectors.toMap(TaskResultDetailResp::getIndexCode, TaskResultDetailResp::getResult, (k1, k2) -> k2)))
                .collect(Collectors.toList());
        resp.setTableBody(PageResponse.of(page.getTotal(), page.getPages(), tableBodyList));
        return resp;
    }

    /**
     * 组装任务明细分页对象-表头
     *
     * @param indexCodeAndTaskResultIndexRespMap indexCodeAndTaskResultIndexRespMap
     * @param <T>                                T
     * @return TaskResultDetailPageResp<T>
     */
    private <T> TaskResultDetailPageResp<T> assembleTaskResultDetailPageResp(Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap) {
        // 表头排序
        List<TaskResultIndexResp> tableTitleList = indexCodeAndTaskResultIndexRespMap.values().stream()
                .sorted(Comparator.comparing(TaskResultIndexResp::getSort, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(TaskResultIndexResp::getIndexName, Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        // 转化
        TaskResultDetailPageResp<T> resp = new TaskResultDetailPageResp<>();
        resp.setTableTitle(tableTitleList);
        return resp;
    }

    /**
     * 补充空列
     *
     * @param indexCodeAndTaskResultIndexRespMap 指标
     * @param resultDetailRespList               结果
     * @return List<List < String>>
     */
    private List<List<String>> fillEmptyResultDetail(Map<String, TaskResultIndexResp> indexCodeAndTaskResultIndexRespMap, List<List<TaskResultDetailResp>> resultDetailRespList) {
        return resultDetailRespList.stream().map(subResultDetailRespList -> {
            // 是否需要补齐
            if (indexCodeAndTaskResultIndexRespMap.size() == subResultDetailRespList.size()) {
                return subResultDetailRespList.stream()
                        // 表体排序
                        .sorted(Comparator.comparing(TaskResultDetailResp::getSort, Comparator.nullsLast(Comparator.naturalOrder()))
                                .thenComparing(TaskResultDetailResp::getIndexName, Comparator.nullsLast(Comparator.naturalOrder())))
                        .map(TaskResultDetailResp::getResult)
                        .collect(Collectors.toList());
            }
            Set<String> subResultDetailRespIndexCodeSet = subResultDetailRespList.stream().map(TaskResultDetailResp::getIndexCode).collect(Collectors.toSet());
            indexCodeAndTaskResultIndexRespMap.forEach((resultIndexRespIndexCode, taskResultIndexResp) -> {
                if (subResultDetailRespIndexCodeSet.contains(resultIndexRespIndexCode)) {
                    return;
                }
                // 补齐
                TaskResultIndexResp resultIndexResp = indexCodeAndTaskResultIndexRespMap.get(resultIndexRespIndexCode);
                TaskResultDetailResp resultDetailResp = new TaskResultDetailResp();
                resultDetailResp.setIndexCode(resultIndexRespIndexCode);
                resultDetailResp.setIndexName(taskResultIndexResp.getIndexName());
                resultDetailResp.setSort(resultIndexResp.getSort());
                resultDetailResp.setResult(StringUtils.EMPTY);
                subResultDetailRespList.add(resultDetailResp);
            });
            return subResultDetailRespList.stream()
                    // 表体排序
                    .sorted(Comparator.comparing(TaskResultDetailResp::getSort, Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparing(TaskResultDetailResp::getIndexName, Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(TaskResultDetailResp::getResult)
                    .collect(Collectors.toList());
        }).collect(Collectors.toList());
    }

    /**
     * 获取基本信息指标结果值-实跑
     *
     * @param measureDateStr        绩效日期
     * @param measurePlanTaskResult 方案实跑结果
     * @param tenantCode
     * @return List<TaskResultDetailResp>
     */
    private List<TaskResultDetailResp> getBaseMeasureIndexTaskResult(String measureDateStr, MeasurePlanTaskResult measurePlanTaskResult, String tenantCode) {
        List<TaskResultDetailResp> taskResultDetailRespList = new ArrayList<>();
        // measureDate
        TaskResultDetailResp measureDateResp = new TaskResultDetailResp();
        measureDateResp.setIndexCode(Constants.FIX + MeasureIndexCode.MEASURE_DATE.getCode());
        measureDateResp.setSort(MeasureIndexCode.MEASURE_DATE.getSort());
        measureDateResp.setResult(measureDateStr);
        taskResultDetailRespList.add(measureDateResp);
        // realName
        TaskResultDetailResp realNameResp = new TaskResultDetailResp();
        realNameResp.setIndexCode(Constants.FIX + MeasureIndexCode.REAL_NAME.getCode());
        realNameResp.setSort(MeasureIndexCode.REAL_NAME.getSort());
        realNameResp.setResult(measurePlanTaskResult.getRealName());
        taskResultDetailRespList.add(realNameResp);
        // employeeNumber
        TaskResultDetailResp employeeNumberResp = new TaskResultDetailResp();
        employeeNumberResp.setIndexCode(Constants.FIX + MeasureIndexCode.EMPLOYEE_NUMBER.getCode());
        employeeNumberResp.setSort(MeasureIndexCode.EMPLOYEE_NUMBER.getSort());
        employeeNumberResp.setResult(measurePlanTaskResult.getEmployeeNumber());
        taskResultDetailRespList.add(employeeNumberResp);
        // userName
        TaskResultDetailResp userNameResp = new TaskResultDetailResp();
        userNameResp.setIndexCode(Constants.FIX + MeasureIndexCode.USER_NAME.getCode());
        userNameResp.setSort(MeasureIndexCode.USER_NAME.getSort());
        userNameResp.setResult(measurePlanTaskResult.getUserName());
        taskResultDetailRespList.add(userNameResp);
        // jobMarket
        TaskResultDetailResp jobMarketResp = new TaskResultDetailResp();
        jobMarketResp.setIndexCode(Constants.FIX + MeasureIndexCode.JOB_MARKET.getCode());
        jobMarketResp.setSort(MeasureIndexCode.JOB_MARKET.getSort());
        jobMarketResp.setResult(measurePlanTaskResult.getCity());
        taskResultDetailRespList.add(jobMarketResp);
        // director
        TaskResultDetailResp directorResp = new TaskResultDetailResp();
        directorResp.setIndexCode(Constants.FIX + MeasureIndexCode.DIRECTOR.getCode());
        directorResp.setSort(MeasureIndexCode.DIRECTOR.getSort());
        directorResp.setResult(measurePlanTaskResult.getDirector());
        taskResultDetailRespList.add(directorResp);
        // supervisor
        TaskResultDetailResp supervisorResp = new TaskResultDetailResp();
        supervisorResp.setIndexCode(Constants.FIX + MeasureIndexCode.SUPERVISOR.getCode());
        supervisorResp.setSort(MeasureIndexCode.SUPERVISOR.getSort());
        supervisorResp.setResult(measurePlanTaskResult.getSupervisor());
        taskResultDetailRespList.add(supervisorResp);
        // queueName
        TaskResultDetailResp queueNameResp = new TaskResultDetailResp();
        queueNameResp.setIndexCode(Constants.FIX + MeasureIndexCode.QUEUE_NAME.getCode());
        queueNameResp.setSort(MeasureIndexCode.QUEUE_NAME.getSort());
        queueNameResp.setResult(measurePlanTaskResult.getQueueName());
        taskResultDetailRespList.add(queueNameResp);
        // jobLabel
        TaskResultDetailResp jobLabelResp = new TaskResultDetailResp();
        jobLabelResp.setIndexCode(Constants.FIX + MeasureIndexCode.JOB_LABEL.getCode());
        jobLabelResp.setSort(MeasureIndexCode.JOB_LABEL.getSort());
        //获取业务线对应的数据
        Map<String, String> collectionmeasureTenantJbMap = configs.getCollectionmeasureTenantJbMap();
        String jb = collectionmeasureTenantJbMap.get(tenantCode);
        //如果jb为空，就直接默认贷后
        jb = StringUtils.isEmpty(jb) ? "jlb" : jb;
        List<ConstantConfig> constantConfigList = constantConfigManager.queryByParentParamCode(jb);
        String jobLabel = measurePlanTaskResult.getJobLabel();
        String jobLabelStr = constantConfigManager.getTargetParamName(constantConfigList, jobLabel);
        jobLabelResp.setResult(jobLabelStr);
        taskResultDetailRespList.add(jobLabelResp);
        // plan
        TaskResultDetailResp planResp = new TaskResultDetailResp();
        planResp.setIndexCode(Constants.FIX + MeasureIndexCode.PLAN_VIRTUAL_INDEX.getCode());
        planResp.setSort(MeasureIndexCode.PLAN_VIRTUAL_INDEX.getSort());
        String result = measurePlanTaskResult.getResult();
        planResp.setResult(StringUtils.isBlank(result) ? measurePlanTaskResult.getResultMsg() : result);
        taskResultDetailRespList.add(planResp);
        return taskResultDetailRespList;
    }

    /**
     * 获取基本信息指标结果值-试跑
     *
     * @param measureDateStr         绩效日期
     * @param measurePlanTrialResult 方案试跑结果
     * @param tenantCode             租户编码
     * @return List<ResultDetailResp>
     */
    private List<TaskResultDetailResp> getBaseMeasureIndexTrialResult(String measureDateStr, MeasurePlanTrialResult measurePlanTrialResult, String tenantCode) {
        List<TaskResultDetailResp> taskResultDetailRespList = new ArrayList<>();
        // measureDate
        TaskResultDetailResp measureDateResp = new TaskResultDetailResp();
        measureDateResp.setIndexCode(Constants.FIX + MeasureIndexCode.MEASURE_DATE.getCode());
        measureDateResp.setSort(MeasureIndexCode.MEASURE_DATE.getSort());
        measureDateResp.setResult(measureDateStr);
        taskResultDetailRespList.add(measureDateResp);
        // realName
        TaskResultDetailResp realNameResp = new TaskResultDetailResp();
        realNameResp.setIndexCode(Constants.FIX + MeasureIndexCode.REAL_NAME.getCode());
        realNameResp.setSort(MeasureIndexCode.REAL_NAME.getSort());
        realNameResp.setResult(measurePlanTrialResult.getRealName());
        taskResultDetailRespList.add(realNameResp);
        // employeeNumber
        TaskResultDetailResp employeeNumberResp = new TaskResultDetailResp();
        employeeNumberResp.setIndexCode(Constants.FIX + MeasureIndexCode.EMPLOYEE_NUMBER.getCode());
        employeeNumberResp.setSort(MeasureIndexCode.EMPLOYEE_NUMBER.getSort());
        employeeNumberResp.setResult(measurePlanTrialResult.getEmployeeNumber());
        taskResultDetailRespList.add(employeeNumberResp);
        // userName
        TaskResultDetailResp userNameResp = new TaskResultDetailResp();
        userNameResp.setIndexCode(Constants.FIX + MeasureIndexCode.USER_NAME.getCode());
        userNameResp.setSort(MeasureIndexCode.USER_NAME.getSort());
        userNameResp.setResult(measurePlanTrialResult.getUserName());
        taskResultDetailRespList.add(userNameResp);
        // jobMarket
        TaskResultDetailResp jobMarketResp = new TaskResultDetailResp();
        jobMarketResp.setIndexCode(Constants.FIX + MeasureIndexCode.JOB_MARKET.getCode());
        jobMarketResp.setSort(MeasureIndexCode.JOB_MARKET.getSort());
        jobMarketResp.setResult(measurePlanTrialResult.getCity());
        taskResultDetailRespList.add(jobMarketResp);
        // director
        TaskResultDetailResp directorResp = new TaskResultDetailResp();
        directorResp.setIndexCode(Constants.FIX + MeasureIndexCode.DIRECTOR.getCode());
        directorResp.setSort(MeasureIndexCode.DIRECTOR.getSort());
        directorResp.setResult(measurePlanTrialResult.getDirector());
        taskResultDetailRespList.add(directorResp);
        // supervisor
        TaskResultDetailResp supervisorResp = new TaskResultDetailResp();
        supervisorResp.setIndexCode(Constants.FIX + MeasureIndexCode.SUPERVISOR.getCode());
        supervisorResp.setSort(MeasureIndexCode.SUPERVISOR.getSort());
        supervisorResp.setResult(measurePlanTrialResult.getSupervisor());
        taskResultDetailRespList.add(supervisorResp);
        // queueName
        TaskResultDetailResp queueNameResp = new TaskResultDetailResp();
        queueNameResp.setIndexCode(Constants.FIX + MeasureIndexCode.QUEUE_NAME.getCode());
        queueNameResp.setSort(MeasureIndexCode.QUEUE_NAME.getSort());
        queueNameResp.setResult(measurePlanTrialResult.getQueueName());
        taskResultDetailRespList.add(queueNameResp);
        // jobLabel
        TaskResultDetailResp jobLabelResp = new TaskResultDetailResp();
        jobLabelResp.setIndexCode(Constants.FIX + MeasureIndexCode.JOB_LABEL.getCode());
        jobLabelResp.setSort(MeasureIndexCode.JOB_LABEL.getSort());
        //获取业务线对应的数据
        Map<String, String> collectionmeasureTenantJbMap = configs.getCollectionmeasureTenantJbMap();
        String jb = collectionmeasureTenantJbMap.get(tenantCode);
        //如果jb为空，就直接默认贷后
        jb = StringUtils.isEmpty(jb) ? "jlb" : jb;
        List<ConstantConfig> constantConfigList = constantConfigManager.queryByParentParamCode(jb);
        String jobLabel = measurePlanTrialResult.getJobLabel();
        String jobLabelStr = constantConfigManager.getTargetParamName(constantConfigList, jobLabel);
        jobLabelResp.setResult(jobLabelStr);
        taskResultDetailRespList.add(jobLabelResp);
        // plan
        TaskResultDetailResp planResp = new TaskResultDetailResp();
        planResp.setIndexCode(Constants.FIX + MeasureIndexCode.PLAN_VIRTUAL_INDEX.getCode());
        planResp.setSort(MeasureIndexCode.PLAN_VIRTUAL_INDEX.getSort());
        String result = measurePlanTrialResult.getResult();
        planResp.setResult(StringUtils.isBlank(result) ? measurePlanTrialResult.getResultMsg() : result);
        taskResultDetailRespList.add(planResp);
        return taskResultDetailRespList;
    }

    /**
     * 构建实跑结果查询条件
     *
     * @param req req
     * @return MeasurePlanTrialResultExample
     */
    private MeasurePlanTrialResultExample buildMeasurePlanTrialResultExample(TaskDetailQueryReq req) {
        MeasurePlanTrialResultExample measurePlanTrialResultExample = new MeasurePlanTrialResultExample();
        MeasurePlanTrialResultExample.Criteria criteria = measurePlanTrialResultExample.createCriteria();
        criteria.andTaskIdEqualTo(req.getTaskId());
        if (StringUtils.isNotBlank(req.getEmployeeNo())) {
            criteria.andEmployeeNumberEqualTo(req.getEmployeeNo());
        }
        if (StringUtils.isNotBlank(req.getUserName())) {
            criteria.andUserNameEqualTo(req.getUserName());
        }
        return measurePlanTrialResultExample;
    }

    /**
     * 构建实跑结果查询条件
     *
     * @param req req
     * @return MeasurePlanTaskResultExample
     */
    private MeasurePlanTaskResultExample buildMeasurePlanTaskResultExample(TaskDetailQueryReq req) {
        MeasurePlanTaskResultExample example = new MeasurePlanTaskResultExample();
        MeasurePlanTaskResultExample.Criteria criteria = example.createCriteria();
        criteria.andTaskIdEqualTo(req.getTaskId());
        return example;
    }

    /**
     * 生成试跑｜实跑结果下载文件名称
     *
     * @param planName 方案名称
     * @param scene    使用场景
     * @param isTrial  是否是试算 true 是 false 否
     * @return String 文件名称
     */
    private String generateTrialTaskDetailFileName(String planName, String scene, boolean isTrial) {
        String trialStr = isTrial ? "试算" : StringUtils.EMPTY;
        String dateStr = NewDateUtil.UUUUMMDDHHMMSS_FORMATTER_STRICT.format(LocalDateTime.now());
        String randomStr = RandomStringUtils.randomAlphabetic(4);
        return dateStr + randomStr + scene + planName + trialStr + Constants.POINT + FileType.csv.name();
    }

    /**
     * 获取基本信息指标配置
     *
     * @return Map<String, ResultIndexResp>
     */
    private Map<String, TaskResultIndexResp> getBaseMeasureIndexConfig() {
        return BASE_MEASURE_INDEX.stream()
                .collect(Collectors.toMap(measureIndexCode -> Constants.FIX + measureIndexCode.getCode(), measureIndexCode -> {
                    TaskResultIndexResp resultIndexResp = new TaskResultIndexResp();
                    resultIndexResp.setIndexCode(Constants.FIX + measureIndexCode.getCode());
                    resultIndexResp.setIndexName(measureIndexCode.getDesc());
                    resultIndexResp.setSort(measureIndexCode.getSort());
                    return resultIndexResp;
                }, (k1, k2) -> k2));
    }

    /**
     * 支持task重跑
     * @param req RerunTaskReq
     */
    public void rerunTask(RerunTaskReq req) {
        //先对选择的task进行删除再插入新的一条
        TaskDeleteReq taskDeleteReq = TaskDeleteReq.builder().taskId(req.getTaskId()).build();
        MeasurePlanTask measurePlanTask = measureTransactionalService.deleteOldTaskAndInsertTask(taskDeleteReq);
        CompletableFuture.runAsync(() -> {
            taskRun(measurePlanTask, measurePlanTask.getMeasureDate());
        });

    }

    /**
     * 获取实际计算日
     * @param measurePlan 方案对象
     * @return 实际计算日
     */
    public HashMap<String, Date> getMeasureDate(MeasurePlan measurePlan, String batchNo) {
        HashMap<String, Date> res = new HashMap<>();
        //计算日类型
        String calculationDayType = measurePlan.getCalculationDayType();
        //计算日
        Integer calculationDay = measurePlan.getCalculationDay();
        //数据触发时间
        Date dataDate = BatchNoUtil.getDsDateByBatchNo(batchNo);
        //先判断计算日类型是否为空，如果为空，那边就直接按照频率来设置测算日期
        if(StringUtils.isEmpty(calculationDayType)){
            res.put(Constants.TRUE, dataDate);
            return res;
        }
        Instant instant = dataDate.toInstant();
        ZoneId zoneId = ZoneId.systemDefault();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zoneId);
        int dayOfMonth = localDateTime.getDayOfMonth();
        //先判断计算日类型是否为LAST_MONTH，如何是上月，那么当天一定成功
        if(CalculationDayType.LAST_MONTH.getCode().equals(calculationDayType)){
            Date upMonthEnd = DateUtils.getUpMonthEnd(dataDate);
            if(calculationDay == 31){
                //计算日为31,即为月底
                res.put(Constants.TRUE, upMonthEnd);
                return res;
            }
            //获取上月最后一天
            int upMonthEndDay = DateUtils.getDayOfMonth(upMonthEnd);
            if(upMonthEndDay < calculationDay){
                //如果上月最后一天小于计算日，并且结算日也不是31，说明配置错误，比如calculationDay为30，但是2月份只有28或者29所以无法填充
                log.warn("计算日配置错误，上个月的最后一天小于实际计算日 measurePlan:" + JSONObject.toJSONString(measurePlan));
                res.put(Constants.FALSE, null);
                return res;
            }
            res.put(Boolean.TRUE.toString(), DateUtils.getDateOfDay(upMonthEnd, calculationDay));
            return res;
        } else {
            //计算日类型为CURRENT_MONTH，及当月
            //先获取当月的最后一天的天数 如果最后一天小于计算日，且计算日为31，把lastDayOfMonthDay填充给calculationDay
            Date monthEnd = DateUtils.getMonthEnd(dataDate);
            int lastDayOfMonthDay = DateUtils.getDayOfMonth(monthEnd);
            if(lastDayOfMonthDay < calculationDay && calculationDay ==31){
                calculationDay = lastDayOfMonthDay;
            }
            //先判断当天日期是否为最后一天
            if(dayOfMonth == lastDayOfMonthDay){
                if(calculationDay > dayOfMonth){
                    log.warn("计算日配置错误，当月的最后一天小于实际计算日 measurePlan:" + JSONObject.toJSONString(measurePlan));
                    res.put(Constants.FALSE, null);
                    return res;
                }
            }
            //跑批日期一定要大于计算日
            if(calculationDay > dayOfMonth){
                log.warn("measurePlan:{}; 跑批日期:{}; 执行日小于实际绩效日！", JSONObject.toJSONString(measurePlan), DateUtils.formatDate(dataDate));
                res.put(Constants.FALSE, DateUtils.getDateOfDay(dataDate, calculationDay));
                return res;
            }
            res.put(Constants.TRUE, DateUtils.getDateOfDay(dataDate, calculationDay));
            return res;
        }
    }

    /**
     * 方案任务实跑
     * @param measurePlanTask 方案任务对象
     * @param measureDate 测算时间
     */
    public void taskRun(MeasurePlanTask measurePlanTask, Date measureDate){
        String planCode = measurePlanTask.getPlanCode();
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(planCode, CommonFlag.NO.getCodeIntValue());
        if (null == measurePlan) {
            measurePlanTask.setStatus(MeasureTaskStatus.FAIL.getCode());
            measurePlanTaskDAO.updateByPrimaryKeySelective(measurePlanTask);
            return;
        }
        // 调用测算服务
        MeasureTask measureTask = new MeasureTask();
        measureTask.setSubject(planCode);
        measureTask.setSubjectType(MeasureSubjectType.PlAN);
        measureTask.setTaskId(measurePlanTask.getTaskId());
        measureTask.setMeasureDate(measureDate);
        measureTask.setMeasureType(MeasureType.PRODUCTION);
        measureTask.setExpression(measurePlan.getExpression());
        measureTask.setTenantCode(measurePlan.getTenantCode());
        MeasureCalculateInput input = new MeasureCalculateInput();
        input.setMeasureTask(measureTask);
        MeasureCalculateOutput output = measureCalculateService.tryCalculatePlan(input);
        // 根据测算服务返回结果修改测算任务状态
        boolean isSuccess = output.getResult() != null && output.getResult();
        measurePlanTask.setStatus(isSuccess ? MeasureTaskStatus.SUCCESS.getCode() : MeasureTaskStatus.FAIL.getCode());
        if (!isSuccess) {
            measurePlanTask.setFailReason(output.getMsg());
        } else {
            // 实跑成功则发送计划任务完成事件
            PerformanceTaskCompleteMsg msg = PerformanceTaskCompleteMsg.builder()
                    .tenantCode(measurePlan.getTenantCode())
                    .planCode(planCode)
                    .completeTime(measureDate)
                    .build();
            performanceProducer.sendPlanTaskCompletedMsg(msg);
            log.info("发送计划任务完成事件，planCode:{}; completeTime:{}", planCode, measureDate);
        }
        int updRows = measurePlanTaskDAO.updateByPrimaryKeySelective(measurePlanTask);
        log.info("更新计划任务状态，planCode:{}; taskId:{}; updRows:{}", planCode, measurePlanTask.getTaskId(), updRows);
    }

    /**
     * 根据月份获取第一个成功的任务
     * @param planCode 任务code
     * @param limitYearMonth 时间
     * @return MeasurePlanTask
     */
    public MeasurePlanTask getSuccessTask(String planCode, Date limitYearMonth) {
        Date startDate = null;
        Date endDate = null;
        if(limitYearMonth != null){
            startDate = DateUtils.getMonthStart(limitYearMonth);
            endDate = DateUtils.getMonthEnd(limitYearMonth);
        }
        return measurePlanTaskDAO.getSuccessTaskByMonth(planCode, startDate, endDate);
    }
}
