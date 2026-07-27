package cn.caijiajia.collectionmeasure.application.service.perform;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.MeasurePlanConverter;
import cn.caijiajia.collectionmeasure.application.converter.MeasureReportConverter;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.manager.EmailManager;
import cn.caijiajia.collectionmeasure.application.service.measure.MeasureCalculateService;
import cn.caijiajia.collectionmeasure.application.service.measure.MeasurePlanService;
import cn.caijiajia.collectionmeasure.application.service.measure.context.MeasureCalculateInput;
import cn.caijiajia.collectionmeasure.application.service.user.ResourcePermissionsService;
import cn.caijiajia.collectionmeasure.application.utils.*;
import cn.caijiajia.collectionmeasure.application.utils.easyExcel.CellStyleModel;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureCalculateOutput;
import cn.caijiajia.collectionmeasure.dto.req.MeasureReportAddOrUpdateReq;
import cn.caijiajia.collectionmeasure.dto.req.MeasureReportPageReq;
import cn.caijiajia.collectionmeasure.dto.req.MeasureReportSendReq;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureReportDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasureReportTaskDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.PerformBaseIndicatorDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.*;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 绩效详单管理
 * @author qiumingli
 */
@Slf4j
@Service
public class MeasureReportService {

    @Resource
    private MeasureReportDAO measureReportDAO;
    @Resource
    private MeasureReportTaskDAO measureReportTaskDAO;
    @Resource
    private PerformBaseIndicatorDAO performBaseIndicatorDAO;
    @Resource
    private MeasurePlanDAO measurePlanDAO;
    @Resource
    private MeasureReportDetailService measureReportDetailService;
    @Resource
    private MeasureReportConverter measureReportConverter;
    @Resource
    private MeasurePlanConverter measurePlanConverter;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private MeasurePlanService measurePlanService;
    @Resource
    private MeasureReportTaskService measureReportTaskService;
    @Resource
    private MeasureReportTaskResultService measureReportTaskResultService;
    @Resource
    private MeasureReportTaskDetailService measureReportTaskDetailService;
    @Resource
    private MeasureCalculateService measureCalculateService;
    @Lazy
    @Resource(name = "taskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;
    @Resource
    private EmailManager emailManager;

    @Resource
    private Configs configs;
    @Resource
    private ResourcePermissionsService resourcePermissionsService;

    /**
     * 新增详单和详单明细
     * @param req MeasureReportAddOrUpdateReq
     */
    @Transactional(rollbackFor = Exception.class)
    public void add(MeasureReportAddOrUpdateReq req) {
        distributedLock.lock(RedisLockKey.MEASURE_REPORT_ADD.getCode() + req.getReportName());
        try {
            checkAddOrUpdateReq(req);
            MeasureReport measureReport = measureReportConverter.addReqToMeasureReport(req);
            buildMeasureReport(measureReport);
            measureReportDAO.insertSelective(measureReport);
            Long reportId = measureReport.getId();
            List<MeasureReportDetail> measureReportDetails = new ArrayList<>(req.getPlans().size());
            //然后填充详单明细
            req.getPlans().forEach(measureReportDetailReq -> {
                measureReportDetails.add(measureReportDetailService.buildMeasureReportDetail(measureReportDetailReq, reportId));
            });
            measureReportDetailService.batchAdd(measureReportDetails);
        } finally {
            distributedLock.unlock(RedisLockKey.MEASURE_REPORT_ADD.getCode() + req.getReportName());
        }
    }

    /**
     * 修改详单和详单明细
     * @param req MeasureReportAddOrUpdateReq
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(MeasureReportAddOrUpdateReq req) {
        Long reportId = req.getId();
        if(req.getId() == null){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "修改详单时，id不能为空");
        }
        distributedLock.lock(RedisLockKey.MEASURE_REPORT_UPDATE.getCode() + reportId);
        try {
            //保护代码
            MeasureReport oldData = measureReportDAO.selectByPrimaryKey(reportId);
            if(oldData == null){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "修改详单失败，该条数据不存在。");
            }
            checkAddOrUpdateReq(req);
            MeasureReport measureReport = measureReportConverter.addReqToMeasureReport(req);
            buildMeasureReport(measureReport);
            int res = measureReportDAO.updateByPrimaryKeySelective(measureReport);
            if(res != 1){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "修改详单失败。");
            }
            List<MeasureReportDetail> measureReportDetails = new ArrayList<>(req.getPlans().size());
            //然后填充详单明细
            req.getPlans().forEach(measureReportDetailReq -> {
                measureReportDetails.add(measureReportDetailService.buildMeasureReportDetail(measureReportDetailReq, reportId));
            });
            measureReportDetailService.deleteByReportId(reportId);
            measureReportDetailService.batchAdd(measureReportDetails);
        } finally {
            distributedLock.unlock(RedisLockKey.MEASURE_REPORT_UPDATE.getCode() + reportId);
        }
    }

    /**
     * 构建新增的详单
     * @param measureReport MeasureReport
     */
    private void buildMeasureReport(MeasureReport measureReport) {
        Date now = new Date();
        measureReport.setUpdatedAt(now);
        measureReport.setOperator(ParameterThreadLocal.getName());
        measureReport.setOperateTime(now);
        //为了兼容修改时逻辑
        measureReport.setRemark(StringUtils.isEmpty(measureReport.getRemark()) ? "" : measureReport.getRemark());
    }

    /**
     * 校验新增或者修改详单和详单明细的入参
     * @param req MeasureReportAddOrUpdateReq
     */
    private void checkAddOrUpdateReq(MeasureReportAddOrUpdateReq req) {
        //详单名称不能重复
        MeasureReportExample example = new MeasureReportExample();
        MeasureReportExample.Criteria criteria = example.createCriteria();
        criteria.andReportNameEqualTo(req.getReportName())
                .andIsDeletedEqualTo(Constants.ZERO);
        if(req.getId() != null){
            //说明是修改。所以要排除本身
            criteria.andIdNotEqualTo(req.getId());
        } else {
            //说明是新增，业务线要必填
            if(StringUtils.isEmpty(req.getTenantCode())){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "新增详单时，业务线不能为空");
            }
        }
        if(measureReportDAO.countByExample(example) > 0){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "详单名称重复，请调整后提交!");
        }
        //详单明细中的方案不能重复
        long measurePlanCount = req.getPlans().stream().map(MeasureReportAddOrUpdateReq.MeasureReportDetailReq::getPlanCode).distinct().count();
        if(measurePlanCount < req.getPlans().size()){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "方案不可重复选择，请调整后提交！");
        }
        //详单明细中的科目名称不能重复
        long subjectNameCount = req.getPlans().stream().map(MeasureReportAddOrUpdateReq.MeasureReportDetailReq::getSubjectName).distinct().count();
        if(subjectNameCount < req.getPlans().size()){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "科目名称不可重复选择，请调整后提交！");
        }
    }

    /**
     * 详单详情
     * @param id 详情id
     */
    public MeasureReportResp detail(Long id) {
        //根据id查询绩效详单数据
        MeasureReport measureReport = measureReportDAO.selectByPrimaryKey(id);
        if(measureReport == null){
            return null;
        }
        //构建返回数据
        MeasureReportResp measureReportResp = measureReportConverter.measureReportToResp(measureReport);
        //根据详单id查询下面的未删除的详单明细数据
        List<MeasureReportDetail> measureReportDetails = measureReportDetailService.selectListByReportId(id);
        List<MeasureReportResp.MeasureReportDetailResp> measureReportDetailRespList = new ArrayList<>(measureReportDetails.size());
        if(!CollectionUtils.isEmpty(measureReportDetails)){
            measureReportDetails.forEach(measureReportDetail -> {
                MeasureReportResp.MeasureReportDetailResp measureReportDetailResp = new MeasureReportResp.MeasureReportDetailResp();
                measureReportDetailResp.setPlanCode(measureReportDetail.getPlanCode());
                measureReportDetailResp.setSubjectName(measureReportDetail.getSubjectName());
                measureReportDetailResp.setDetailOrder(measureReportDetail.getDetailOrder());
                //根据详单明细id查询对应的方案数据
                PlanCalculateDetailResp pcdr = measurePlanService.planCalculateDetail(measureReportDetail.getPlanCode(), measureReport.getReportDate(), null);
                if(pcdr != null){
                    measureReportDetailResp.setPlanName(pcdr.getPlanName());
                    measureReportDetailResp.setRemark(pcdr.getRemark());
                    measureReportDetailResp.setCalculateType(pcdr.getCalculateType());
                    measureReportDetailResp.setLatestMeasureDate(pcdr.getLatestMeasureDate());
                }
                measureReportDetailRespList.add(measureReportDetailResp);
            });
        }
        //构建返回数据
        measureReportResp.setPlans(measureReportDetailRespList);
        //业务线
        //对业务线进行转译
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        if (qualityConfig != null) {
            List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
            if (nodes != null) {
                for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                    if (org.apache.commons.lang3.StringUtils.equals(node.getDataResourceCode(), measureReportResp.getTenantCode())) {
                        measureReportResp.setTenantCodeDesc(node.getDataResourceName());
                        break;
                    }
                }
            }
        }
        return measureReportResp;
    }

    /**
     * 分页查询
     * @param req MeasureReportPageReq
     * @return PageResponse<MeasureReportPageResp>
     */
    public PageResponse<MeasureReportPageResp> list(MeasureReportPageReq req) {
        //先判断是否有业务线权限 如果业务线没传，查询所有，传了要先判断是否有权限，如果没有直接返回
        List<String> andCheckUserTenantCodeList = resourcePermissionsService.getAndCheckUserTenantCodeList(req.getTenantCode());
        //如果为空直接返回
        if (org.springframework.util.CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            return PageResponse.empty();
        }
        req.setTenantCodeList(andCheckUserTenantCodeList);
        //跟前端传入的条件查询详单数据
        Page<MeasureReportPageResp> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<MeasureReportPageResp> res = measureReportDAO.page(req);

        //对业务线进行转译
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        res.forEach(resp -> {
            if (qualityConfig != null) {
                List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
                if (nodes != null) {
                    for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                        if (org.apache.commons.lang3.StringUtils.equals(node.getDataResourceCode(), resp.getTenantCode())) {
                            resp.setTenantCodeDesc(node.getDataResourceName());
                            break;
                        }
                    }
                }
            }
        });
        return PageResponse.of(page.getTotal(), page.getPages(), res);
    }

    /**
     * 删除
     * @param id 详单明细id
     */
    public void delete(Long id) {
        if(id == null){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "绩效详单的id不能为空！");
        }
        MeasureReport measureReport = new MeasureReport();
        measureReport.setId(id);
        measureReport.setIsDeleted(Constants.ONE);
        measureReport.setUpdatedAt(new Date());
        int count = measureReportDAO.updateByPrimaryKeySelective(measureReport);
        if(count != 1){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "删除绩效详单失败！");
        }
        //删除绩效详单明细
        measureReportDetailService.deleteByReportId(id);
    }

    /**
     * 绩效详单执行
     *
     * @param id 详单id
     * @return MeasureTaskRunResp
     */
    public MeasureTaskRunResp run(Long id) {
        if (id == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "绩效详单的id不能为空！");
        }
        // 根据id查询绩效详单数据
        MeasureReport measureReport = measureReportDAO.selectByPrimaryKey(id);
        if (null == measureReport) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "测算时未找到相关详单！");
        }
        // 根据id查询绩效详单明细数据
        List<MeasureReportDetail> measureReportDetailList = measureReportDetailService.selectListByReportId(id);
        if (CollectionUtils.isEmpty(measureReportDetailList)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "测算时未找到相关详单！");
        }
        // 业务线 必须存在
        String tenantCode = measureReport.getTenantCode();
        if (StringUtils.isEmpty(tenantCode)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "详单必须有业务线！");
        }
        // 添加试跑任务
        Date reportDate = measureReport.getReportDate();
        // 获取计算日期
        Date measureDate = this.getMeasureDateByReportDate(reportDate);
        if (measureDate == null) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "该详单月份下，无法查询到可用的员工绩效数据！");
        }
        // 获取计算的人
        List<String> employeeNumberList = performBaseIndicatorDAO.selectByAttendanceDate(measureDate, tenantCode);
        if (CollectionUtils.isEmpty(employeeNumberList)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "该详单月份下，无法查询到可用的员工绩效数据！");
        }
        // 获取方案code
        List<String> planCodeList = measureReportDetailList.stream().map(MeasureReportDetail::getPlanCode).collect(Collectors.toList());
        // 查询方案: 启用，未被逻辑删除的
        List<MeasurePlan> measurePlanList = measurePlanDAO.selectByPlanCodes(planCodeList, RecordStatusEnum.ENABLE.name(), CommonFlag.NO.getCodeIntValue());
        if (CollectionUtils.isEmpty(measurePlanList)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "方案全部被禁用或删除，请检查方案！");
        }
        // 获取详单表达式
        String expression = this.getReportExpression(measurePlanList);
        if (StringUtils.isBlank(expression)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "方案全部被禁用或删除，请检查方案！");
        }
        // 生成任务id
        String taskId = StringConvertUtil.getUUID();
        // 初始化任务
        MeasureReportTask task = new MeasureReportTask();
        task.setTaskId(taskId);
        task.setReportId(measureReport.getId());
        task.setReportName(measureReport.getReportName());
        task.setReportDate(reportDate);
        task.setMeasureDate(measureDate);
        task.setOperator(ParameterThreadLocal.getName());
        task.setStatus(MeasureTaskStatus.INIT.getCode());
        measureReportTaskDAO.insertSelective(task);
        // 初始化测算任务
        MeasureTask measureTask = new MeasureTask();
        measureTask.setSubject(String.valueOf(id));
        measureTask.setSubjectType(MeasureSubjectType.REPORT);
        measureTask.setTaskId(taskId);
        measureTask.setMeasureDate(measureDate);
        measureTask.setMeasureType(MeasureType.TRIAL);
        measureTask.setExpression(expression);
        measureTask.setReportDate(reportDate);
        measureTask.setTenantCode(tenantCode);
        // 初始化测算输入
        MeasureCalculateInput input = new MeasureCalculateInput();
        input.setMeasureTask(measureTask);
        input.setMeasurePlans(measurePlanConverter.measurePlan2MeasurePlanBOList(measurePlanList));
        input.setEmployees(employeeNumberList);
        // 异步执行
        this.reportRunAsync(input);
        // 返回
        return MeasureTaskRunResp.builder().taskId(taskId).build();
    }

    /**
     * 获取详单公式
     *
     * @param measurePlanList 方案
     * @return String 详单公式
     */
    private String getReportExpression(List<MeasurePlan> measurePlanList) {
        // 公式
        StringBuilder expression = new StringBuilder();
        // 追加计算符号
        expression.append(Constants.ZERO_STR);
        for (MeasurePlan measurePlan : measurePlanList) {
            String calculateType = measurePlan.getCalculateType();
            // 正负值类型未配置
            if (StringUtils.isBlank(calculateType)) {
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "方案:" + measurePlan.getPlanName() + ",未配置正负值类型，请检查方案！");
            }
            // 追加引用
            expression.append(CalculateType.getSymbolByCode(calculateType))
                    .append(Constants.SINGLE_QUOTATION_EN)
                    // 追加方案Code
                    .append(measurePlan.getPlanCode())
                    // 追加引用
                    .append(Constants.SINGLE_QUOTATION_EN);
        }
        return expression.toString();
    }

    /**
     * 根据详单月份，获取详单测算日期
     *
     * @param reportDate 详单月份
     * @return Date 测算日期
     */
    private Date getMeasureDateByReportDate(Date reportDate) {
        // 类型转化
        LocalDate reportLocalDate = NewDateUtil.date2LocalDate(reportDate);
        // 获取详单月份的第一天
        LocalDate firstDayOfMonth = NewDateUtil.getFirstDayOfMonth(reportLocalDate);
        // 获取详单月份的最后一天
        LocalDate lastDayOfMonth = NewDateUtil.getLastDayOfMonth(reportLocalDate);
        // 查询详单月份，最新的考勤日期
        return performBaseIndicatorDAO.selectLatestAttendanceDate(firstDayOfMonth, lastDayOfMonth);
    }

    /**
     * 绩效详单执行
     *
     * @param input input
     */
    private void reportRunAsync(MeasureCalculateInput input) {
        CompletableFuture.runAsync(() -> {
            // 计算
            MeasureCalculateOutput output = measureCalculateService.tryCalculateReport(input);
            // 根据测算服务返回结果修改测算任务状态
            MeasureTask measureTask = input.getMeasureTask();
            String taskId = measureTask.getTaskId();
            // 查询任务
            MeasureReportTask measureReportTask = measureReportTaskDAO.selectByTaskId(taskId);
            if (measureReportTask == null) {
                log.info("measureReportTask is null,taskId={}", taskId);
                return;
            }
            // 根据测算服务返回结果修改任务状态
            boolean isSuccess = output.getResult() != null && output.getResult();
            measureReportTask.setStatus(isSuccess ? MeasureTaskStatus.SUCCESS.getCode() : MeasureTaskStatus.FAIL.getCode());
            if (!isSuccess) {
                measureReportTask.setFailReason(output.getMsg());
            }
            measureReportTaskDAO.updateByPrimaryKeySelective(measureReportTask);
        }, taskExecutor);
    }

    /**
     * 绩效详单执行状态
     * @param taskId 详单id
     * @return MeasureReportStatusResp
     */
    public MeasureReportStatusResp status(String taskId) {
        if(taskId == null){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "任务id不能为空！");
        }
        MeasureReportStatusResp resp = new MeasureReportStatusResp();
        MeasureReportTask task = measureReportTaskService.getTaskById(taskId);
        if(task == null){
            resp.setStatus(null);
        } else {
            String status = task.getStatus();
            if(MeasureReportTaskStatus.SUCCESS.getCode().equals(status) || MeasureReportTaskStatus.FAIL.getCode().equals(status)){
                resp.setStatus("DONE");
            }
            resp.setStatus(status);
        }
        return resp;
    }

    /**
     * 绩效详单发送
     * @param req MeasureReportSendReq
     */
    public void send(MeasureReportSendReq req) {
        //先判断reportId对应的详单任务是否有最新执行成功结果，如果未完成，则不允许发送
        List<MeasureReportTask> taskList = measureReportTaskService.getTaskByReportId(req.getReportId(), 1);
        if(CollectionUtils.isEmpty(taskList) || !MeasureReportTaskStatus.SUCCESS.getCode().equals(taskList.get(0).getStatus())){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "该详单无成功执行结果，请先执行导出后再发送！");
        }
        //校验邮箱格式
        checkEmails(req.getEmails());
        String taskId1 = taskList.get(0).getTaskId();
        MeasureReportDownloadResp download = download(taskId1);
        List<CellStyleModel> cellStyleModels = buildCsvHeadStyle(download.getHead());
        byte[] fileContent = EasyExcelUtil.buildXlsxContentByStyle(download.getHead(), download.getData(), cellStyleModels);
        //获取详单执行结果，构建发送的下载内容
        ArrayList<Map<String, String>> attachmentsMaps = Lists.newArrayList(emailManager.uploadEmailAttachment(download.getFileName(), fileContent, FileType.xlsx.name()));
        //构建成功，发送邮件
        emailManager.sendEmail(req.getEmails(), attachmentsMaps, emailManager.configs.getEmailConfigDTO().getMeasureReportSendConfig());
    }

    /**
     * 校验邮箱格式
     * @param emails emails
     */
    private void checkEmails(List<String> emails) {
        if(CollectionUtils.isEmpty(emails)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "邮箱不能为空！");
        }
        emails.forEach(email -> {
            if(!PatternUtil.checkEmail(email)){
                throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "邮箱格式不正确！");
            }
        });
    }

    /**
     * 下载
     *
     * @param taskId 详单id
     * @return MeasureReportDownloadResp
     */
    public MeasureReportDownloadResp download(String taskId) {
        //先判断taskId对应的任务是否存在，没有就报错
        MeasureReportTask task = measureReportTaskService.getTaskById(taskId);
        if(task == null){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "绩效详单任务不存在！");
        }
        String status = task.getStatus();
        //任务执行失败或者初始化，返回失败原因
        if(MeasureReportTaskStatus.INIT.getCode().equals(status) || MeasureReportTaskStatus.PROCESSING.getCode().equals(status)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "绩效详单任务还未执行，请稍后再下载！");
        }
        if(MeasureReportTaskStatus.FAIL.getCode().equals(status)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "绩效详单任务执行失败，失败原因：" + task.getFailReason());
        }
        //根据taskId获取详单任务表中的数据，换取出reportId，根据reportId查询详单明细数据，获得绩效科目名称
        List<MeasureReportDetail> measureReportDetails = measureReportDetailService.selectListByReportId(task.getReportId());
        //保护性代码
        if(CollectionUtils.isEmpty(measureReportDetails)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "绩效详单任务对应的详单没有绩效科目！");
        }
        //构建需要的数据 1.先根据taskId获取详单结果表的数据。一个taskId对应多个详单结果表数据，一个详单结果表数据对应一个员工工号，一个员工工号对应多个绩效科目
        List<MeasureReportTaskResult> measureReportTaskResults = measureReportTaskResultService.selectDataByTaskId(taskId);
        List<List<ReportTaskResultDetailResp>> employeeNumberMapList = new ArrayList<>(measureReportTaskResults.size());
        //2.根据详单结果表中的的员工工号和taskId获取详单结果明细表中的数据
        measureReportTaskResults.forEach(measureReportTaskResult -> {
            List<MeasureReportTaskDetail> measureReportTaskDetails = measureReportTaskDetailService.selectListByTaskIdAndEmployeeNumber(taskId, measureReportTaskResult.getEmployeeNumber());
            Map<String, MeasureReportTaskDetail> planCodeMap = measureReportTaskDetails.stream().collect(Collectors.toMap(MeasureReportTaskDetail::getPlanCode, measureReportTaskDetail -> measureReportTaskDetail, (v1, v2) -> v1));
            List<ReportTaskResultDetailResp> detailRespList = buildPlanResultByEmployeeNumber(measureReportTaskResult, planCodeMap, measureReportDetails);
            employeeNumberMapList.add(detailRespList);
        });
        if(CollectionUtils.isEmpty(employeeNumberMapList)){
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "该绩效详单计算用户范围为空，建议排查！");
        }
        return buildResultDownload(employeeNumberMapList, task);
        //3.根据上述数据构建下载数据

    }

    /**
     * 构建下载数据
     * @param employeeNumberMapList employeeNumberMapList
     * @param task task
     * @return TaskResultDownloadResp
     */
    private MeasureReportDownloadResp buildResultDownload(List<List<ReportTaskResultDetailResp>> employeeNumberMapList, MeasureReportTask task) {
        List<List<String>> head;
        List<List<String>> body = new ArrayList<>();
        head = employeeNumberMapList.get(0).stream()
                .map(ReportTaskResultDetailResp::getSubjectName)
                .map(Collections::singletonList)
                .collect(Collectors.toList());
        employeeNumberMapList.forEach(detailRespList -> {
            List<String> data = detailRespList.stream().map(ReportTaskResultDetailResp::getResult).collect(Collectors.toList());
            body.add(data);
        });
        MeasureReportDownloadResp measureReportDownloadResp = new MeasureReportDownloadResp();
        measureReportDownloadResp.setFileName(task.getReportName() + Constants.UNDERLINE + DateUtils.formatDateByYM(task.getMeasureDate()) + Constants.UNDERLINE + DateUtils.convert2Str(new Date(), DateUtils.YMDHMS) + Constants.POINT + FileType.xlsx.name());
        measureReportDownloadResp.setHead(head);
        measureReportDownloadResp.setData(body);
        return measureReportDownloadResp;
    }

    /**
     * 根据员工工号和taskId获取详单结果明细表中的数据
     *
     * @param measureReportTaskResult  measureReportTaskResult
     * @param measureReportTaskDetails measureReportTaskDetails
     * @param measureReportDetails     measureReportDetails
     * @return List<ReportTaskResultDetailResp>
     */
    private List<ReportTaskResultDetailResp> buildPlanResultByEmployeeNumber(MeasureReportTaskResult measureReportTaskResult, Map<String, MeasureReportTaskDetail> measureReportTaskDetails, List<MeasureReportDetail> measureReportDetails) {
        List<ReportTaskResultDetailResp> detailRespList = new ArrayList<>(measureReportTaskDetails.size());
        //先构建基础标签 工作地点
        ReportTaskResultDetailResp city = new ReportTaskResultDetailResp();
        city.setSubjectName(ReportIndexCode.CITY.getDesc());
        city.setSort(ReportIndexCode.CITY.getSort());
        city.setResult(measureReportTaskResult.getCity());
        detailRespList.add(city);
        //工号
        ReportTaskResultDetailResp employeeNumber = new ReportTaskResultDetailResp();
        employeeNumber.setSubjectName(ReportIndexCode.EMPLOYEE_NUMBER.getDesc());
        employeeNumber.setSort(ReportIndexCode.EMPLOYEE_NUMBER.getSort());
        employeeNumber.setResult(measureReportTaskResult.getEmployeeNumber());
        detailRespList.add(employeeNumber);
        //员工
        ReportTaskResultDetailResp userName = new ReportTaskResultDetailResp();
        userName.setSubjectName(ReportIndexCode.USER_NAME.getDesc());
        userName.setSort(ReportIndexCode.USER_NAME.getSort());
        userName.setResult(measureReportTaskResult.getRealName());
        detailRespList.add(userName);
        //汇报上级
        ReportTaskResultDetailResp supervisor = new ReportTaskResultDetailResp();
        supervisor.setSubjectName(ReportIndexCode.SUPERVISOR.getDesc());
        supervisor.setSort(ReportIndexCode.SUPERVISOR.getSort());
        supervisor.setResult(measureReportTaskResult.getSupervisor());
        detailRespList.add(supervisor);
        //人员类型
        ReportTaskResultDetailResp userType = new ReportTaskResultDetailResp();
        userType.setSubjectName(ReportIndexCode.USER_TYPE.getDesc());
        userType.setSort(ReportIndexCode.USER_TYPE.getSort());
        userType.setResult(measureReportTaskResult.getUserType());
        detailRespList.add(userType);
        //拼接绩效科目
        measureReportDetails.forEach(measureReportDetail -> {
            MeasureReportTaskDetail measureReportTaskDetail = measureReportTaskDetails.get(measureReportDetail.getPlanCode());
            ReportTaskResultDetailResp dynamicScheme = new ReportTaskResultDetailResp();
            dynamicScheme.setSort(Long.valueOf(measureReportDetail.getDetailOrder()));
            dynamicScheme.setSubjectName(measureReportDetail.getSubjectName());
            if(measureReportTaskDetail == null){
                dynamicScheme.setResult(Constants.FILL_IN_EMPTY_VALUE);
            } else {
                String result = StringUtils.isNotEmpty(measureReportTaskDetail.getResult()) ? measureReportTaskDetail.getResult() : measureReportTaskDetail.getMsg();
                dynamicScheme.setResult(StringUtils.isNotEmpty(result) ? result : Constants.FILL_IN_EMPTY_VALUE);
            }
            detailRespList.add(dynamicScheme);
        });
        //拼接最终绩效结果
        ReportTaskResultDetailResp finalResult = new ReportTaskResultDetailResp();
        finalResult.setSubjectName(ReportIndexCode.PLAN_VIRTUAL_INDEX.getDesc());
        finalResult.setSort(ReportIndexCode.PLAN_VIRTUAL_INDEX.getSort());
        String res = StringUtils.isNotEmpty(measureReportTaskResult.getResult()) ? measureReportTaskResult.getResult() : measureReportTaskResult.getResultMsg();
        finalResult.setResult(res);
        detailRespList.add(finalResult);
        return detailRespList;
    }

    /**
     * 根据reportId查询任务状态
     * @param id reportId
     * @return MeasureTaskRunResp
     */
    public MeasureReportStatusResp statusByReportId(Long id) {
        MeasureReportStatusResp resp = new MeasureReportStatusResp();
        List<MeasureReportTask> taskByReportId = measureReportTaskService.getTaskByReportId(id, 1);
        if(CollectionUtils.isEmpty(taskByReportId)){
            return resp;
        }else {
            resp.setStatus(taskByReportId.get(0).getStatus());
            resp.setTaskId(taskByReportId.get(0).getTaskId());
            resp.setCreatedAt(taskByReportId.get(0).getCreatedAt());
        }
        return resp;
    }

    /**
     * 绩效详单下载表头定制化样式
     * @param head head
     * @return List<CellStyleModel>
     */
    public List<CellStyleModel> buildCsvHeadStyle(List<List<String>> head) {
        //基本信息为橙色，绩效科目为绿色，绩效结果为黄色
        List<CellStyleModel> cellStyleList = new ArrayList<>(head.size());
        int size = head.size();
        for(int i=0; i < size;i++){
            //前5格都是基本信息
            if(i < 5){
                cellStyleList.add(CellStyleModel.createBackgroundColorCellStyleModel(Constants.SHEET_NAME, 0, i, 255, 140, 0));
            }else if(i == size -1){
                //最后一格是绩效结果
                cellStyleList.add(CellStyleModel.createBackgroundColorCellStyleModel(Constants.SHEET_NAME, 0, i, 255, 255, 0));
            }else {
                cellStyleList.add(CellStyleModel.createBackgroundColorCellStyleModel(Constants.SHEET_NAME, 0, i, 152, 251, 152));
            }
        }
        return cellStyleList;
    }
}
