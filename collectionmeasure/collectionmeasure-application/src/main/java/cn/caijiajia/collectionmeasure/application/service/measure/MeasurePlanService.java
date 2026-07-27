package cn.caijiajia.collectionmeasure.application.service.measure;

import cn.caijiajia.collectionmeasure.application.config.Configs;
import cn.caijiajia.collectionmeasure.application.converter.MeasurePlanConverter;
import cn.caijiajia.collectionmeasure.application.job.perform.config.AuthDataSourceConfigDTO;
import cn.caijiajia.collectionmeasure.application.service.compute.ComputeExpressionService;
import cn.caijiajia.collectionmeasure.application.service.measure.context.MeasureCalculateInput;
import cn.caijiajia.collectionmeasure.application.service.perform.IndicatorService;
import cn.caijiajia.collectionmeasure.application.service.user.ResourcePermissionsService;
import cn.caijiajia.collectionmeasure.application.utils.StringConvertUtil;
import cn.caijiajia.collectionmeasure.domain.constant.Constants;
import cn.caijiajia.collectionmeasure.domain.enums.*;
import cn.caijiajia.collectionmeasure.domain.measure.ComputeIndexResult;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureCalculateOutput;
import cn.caijiajia.collectionmeasure.dto.req.*;
import cn.caijiajia.collectionmeasure.dto.resp.*;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.MeasurePlanTrialTaskDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlan;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTask;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialTask;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq;
import cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo;
import cn.caijiajia.idaas.feignclient.api.DataAuthorizationApiFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/24 14:10
 */
@Slf4j
@Service
public class MeasurePlanService {
    @Resource
    private IndexInfoMgrService indexInfoMgrService;
    @Resource
    private MeasureCalculateService measureCalculateService;
    @Resource
    private MeasurePlanConverter measurePlanConverter;
    @Resource
    private IndicatorService indicatorService;
    @Resource
    private ComputeExpressionService computeExpressionService;
    @Lazy
    @Resource(name = "trialTaskExecutor")
    private ThreadPoolTaskExecutor trialTaskExecutor;
    @Resource
    private MeasurePlanTrialTaskDAO measurePlanTrialTaskDAO;
    @Resource
    private MeasurePlanDAO measurePlanDAO;
    @Resource
    private MeasureTaskService measureTaskService;

    @Resource
    private Configs configs;

    @Resource
    private DataAuthorizationApiFeignClient dataAuthorizationApiFeignClient;

    @Resource
    private ResourcePermissionsService resourcePermissionsService;


    public void addPlan(MeasurePlanAddReq req) {
        // 日期校验，需大于当前日期
        if (req.getEffectDate().compareTo(new Date()) <= 0) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案的生效日期不能小于当天！");
        }
        checkPlanDate(req.getCalculationDayType(), req.getFrequency(), req.getDateNo(), req.getCalculationDay());
        //查看方案名称是否重复
        MeasurePlanExample measurePlanExample = new MeasurePlanExample();
        measurePlanExample.createCriteria().andPlanNameEqualTo(req.getPlanName()).andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue());
        if (measurePlanDAO.countByExample(measurePlanExample) > 0) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案名称不能重复，请重新输入！");
        }
        // 公式校验
        MeasurePlan measurePlan = measurePlanConverter.measurePlanAddDto2Domain(req);
        ComputeIndexResult indexResult = computeExpressionService.checkSubIndexCode(measurePlan.getExpression());
        // 有错误信息
        if (StringUtils.isNotBlank(indexResult.getIndexErrMsg())) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), indexResult.getIndexErrMsg());
        }
        measurePlan.setExpression(indexResult.getExpression());
        measurePlan.setPlanCode(StringConvertUtil.getUUID());
        measurePlan.setOperateTime(new Date());
        measurePlan.setOperator(ParameterThreadLocal.getName());
        measurePlanDAO.insertSelectiveNew(measurePlan);
    }

    public MeasurePlanResp getPlanDetail(String planCode) {
        MeasurePlanExample measurePlanExample = new MeasurePlanExample();
        measurePlanExample.createCriteria().andPlanCodeEqualTo(planCode).andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue());
        List<MeasurePlan> measurePlanList = measurePlanDAO.selectByExample(measurePlanExample);
        if (CollectionUtils.isEmpty(measurePlanList)) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案不存在，请检查！");
        }
        // 处理公式展示
        MeasurePlan measurePlan = measurePlanList.get(0);
        computeExpressionService.setIndexCodeNameMap(measurePlan);
        MeasurePlanResp measurePlanResp = measurePlanConverter.measureDomain2Resp(measurePlan);
        //业务线翻译
        //对业务线进行转译
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        if (qualityConfig != null) {
            List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
            if (nodes != null) {
                for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                    if (StringUtils.equals(node.getDataResourceCode(), measurePlanResp.getTenantCode())) {
                        measurePlanResp.setTenantCodeDesc(node.getDataResourceName());
                        break;
                    }
                }
            }
        }
        return measurePlanResp;
    }

    public void updatePlan(MeasurePlanUpdateReq req) {
        // 当方案调整为启用时，日期校验，需大于当前日期
        boolean effectDateError = RecordStatusEnum.ENABLE.name().equals(req.getStatus())
                && req.getEffectDate().compareTo(new Date()) <= 0;
        if (effectDateError) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案的生效日期不能小于当天！");
        }
        checkPlanDate(req.getCalculationDayType(), req.getFrequency(), req.getDateNo(), req.getCalculationDay());
        // 编码
        MeasurePlanExample measurePlanExample = new MeasurePlanExample();
        MeasurePlanExample.Criteria criteria1 = measurePlanExample.createCriteria();
        criteria1.andPlanCodeEqualTo(req.getPlanCode()).andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue());
        MeasurePlanExample.Criteria criteria2 = measurePlanExample.createCriteria();
        criteria2.andPlanNameEqualTo(req.getPlanName()).andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue());
        measurePlanExample.or(criteria2);
        List<MeasurePlan> measurePlanList = measurePlanDAO.selectByExample(measurePlanExample);
        if (CollectionUtils.isEmpty(measurePlanList)) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案不存在，请检查！");
        }
        // 名称校验，大于2个
        if (measurePlanList.size() > 1) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "存在相同的方案名称，请重新修改");
        }
        MeasurePlan plan = measurePlanList.get(0);
        MeasurePlan measurePlan = measurePlanConverter.measurePlanUpdateDto2Domain(req);
        measurePlan.setId(plan.getId());
        // 处理公式
        ComputeIndexResult indexResult = computeExpressionService.checkSubIndexCode(measurePlan.getExpression());
        // 有错误信息
        if (StringUtils.isNotBlank(indexResult.getIndexErrMsg())) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), indexResult.getIndexErrMsg());
        }
        measurePlan.setExpression(indexResult.getExpression());
        measurePlan.setOperateTime(new Date());
        measurePlan.setOperator(ParameterThreadLocal.getName());
        measurePlanDAO.updateByPrimaryKeySelectiveNew(measurePlan);
    }

    public void deletePlan(String planCode) {
        MeasurePlanExample measurePlanExample = new MeasurePlanExample();
        measurePlanExample.createCriteria().andPlanCodeEqualTo(planCode);
        List<MeasurePlan> measurePlanList = measurePlanDAO.selectByExample(measurePlanExample);
        if (CollectionUtils.isEmpty(measurePlanList)) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案不存在，请检查！");
        }
        MeasurePlan plan = measurePlanList.get(0);
        if (RecordStatusEnum.ENABLE.name().equals(plan.getStatus())) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "该方案为启用状态，请停用后删除！");
        }
        if (CommonFlag.YES.getCodeIntValue().equals(plan.getIsDeleted())) {
            return;
        }
        MeasurePlan updatePlan = new MeasurePlan();
        updatePlan.setId(plan.getId());
        updatePlan.setIsDeleted(CommonFlag.YES.getCodeIntValue());
        updatePlan.setOperator(ParameterThreadLocal.getName());
        updatePlan.setOperateTime(new Date());
        measurePlanDAO.updateByPrimaryKeySelective(updatePlan);
    }

    public PageResponse<MeasurePlanResp> listPlan(MeasurePlanQueryReq req) {
        //先判断是否有业务线权限 如果业务线没传，查询所有，传了要先判断是否有权限，如果没有直接返回
        List<String> andCheckUserTenantCodeList = resourcePermissionsService.getAndCheckUserTenantCodeList(req.getTenantCode());
        //如果为空直接返回
        if (CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            return PageResponse.empty();
        }
        MeasurePlanExample measurePlanExample = new MeasurePlanExample();
        MeasurePlanExample.Criteria criteria = measurePlanExample.createCriteria();
        if (StringUtils.isNotBlank(req.getScene())) {
            criteria.andSceneEqualTo(req.getScene());
        }
        if (StringUtils.isNotBlank(req.getStatus())) {
            criteria.andStatusEqualTo(req.getStatus());
        }
        if (StringUtils.isNotBlank(req.getPlanName())) {
            criteria.andPlanNameLike(StringConvertUtil.escapeAllLike_(req.getPlanName()));
        }
        if (!CollectionUtils.isEmpty(andCheckUserTenantCodeList)) {
            criteria.andTenantCodeIn(andCheckUserTenantCodeList);
        }
        criteria.andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue());
        measurePlanExample.setOrderByClause("OPERATE_TIME DESC");
        Page<MeasurePlan> page = PageHelper.startPage(req.getPageNum(), req.getPageSize());
        List<MeasurePlan> measurePlanList = measurePlanDAO.selectByExample(measurePlanExample);
        List<MeasurePlanResp> measurePlanResps = measurePlanConverter.measureDomainList2RespList(measurePlanList);
        //对业务线进行转译
        Map<String, AuthDataSourceConfigDTO> authDataSourceMap = configs.getAuthDataSourceMap();
        AuthDataSourceConfigDTO qualityConfig = authDataSourceMap.get("quality");
        measurePlanResps.forEach(res -> {
            if (qualityConfig != null) {
                List<AuthDataSourceConfigDTO.DataNode> nodes = qualityConfig.getDataNodes();
                if (nodes != null) {
                    for (AuthDataSourceConfigDTO.DataNode node : nodes) {
                        if (StringUtils.equals(node.getDataResourceCode(), res.getTenantCode())) {
                            res.setTenantCodeDesc(node.getDataResourceName());
                            break;
                        }
                    }
                }
            }
        });
        return PageResponse.of(page.getTotal(), page.getPages(), measurePlanResps);
    }

    /**
     * 获取选择用户的基本信息
     *
     * @param req req
     * @return PageResponse<QueryUserInfoResp>
     */
    public PageResponse<QueryUserInfoResp> getSelectEmployInfo(MeasureSelectUserReq req) {
        // 获取员工号集合
        PageResponse<String> employeeNoPageResponse = indicatorService.getPageEmployeeNoBySearchParam(req);
        List<String> employeeNoList = employeeNoPageResponse.getList();
        if (CollectionUtils.isEmpty(employeeNoList)) {
            return PageResponse.of(employeeNoPageResponse.getTotal(), employeeNoPageResponse.getPages(), Collections.emptyList());
        }
        // 固定取列
        Map<String, QueryUserInfoResp> queryUserInfoRespMap = indicatorService.getAllEmployeeIndicatorList(req.getMeasureDate(), employeeNoList, IndicatorService.FULL_BASE_INFO_KEYS);
        return PageResponse.of(employeeNoPageResponse.getTotal(), employeeNoPageResponse.getPages(), new ArrayList<>(queryUserInfoRespMap.values()));
    }

    /**
     * 试跑
     *
     * @param measureAreaReq req
     */
    public void trail(MeasurePlanTrialReq measureAreaReq) {
        List<String> employeeNoList = measureAreaReq.getEmployeeNos();
        if (CollectionUtils.isEmpty(employeeNoList)) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "请至少选择一位试跑员工！");
        }
        String planCode = measureAreaReq.getPlanCode();
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(planCode, CommonFlag.NO.getCodeIntValue());
        if (null == measurePlan) {
            throw new CjjClientException(ResponseCode.COMMON_ERROR.getCode(), "试算时未找到相关测算方案！");
        }
        String taskId = StringConvertUtil.getUUID();
        // 添加试跑任务
        Date measureDate = measureAreaReq.getMeasureDate();
        MeasurePlanTrialTask measurePlanTrialTask = new MeasurePlanTrialTask();
        measurePlanTrialTask.setPlanCode(measureAreaReq.getPlanCode());
        measurePlanTrialTask.setPlanName(measurePlan.getPlanName());
        measurePlanTrialTask.setTaskId(taskId);
        measurePlanTrialTask.setOperator(ParameterThreadLocal.getName());
        measurePlanTrialTask.setOperateTime(new Date());
        measurePlanTrialTask.setMeasureDate(measureDate);
        measurePlanTrialTask.setStatus(MeasureTaskStatus.PROCESSING.getCode());
        measurePlanTrialTaskDAO.insertSelective(measurePlanTrialTask);
        // 异步调用测算服务
        MeasureTask measureTask = new MeasureTask();
        measureTask.setSubject(planCode);
        measureTask.setSubjectType(MeasureSubjectType.PlAN);
        measureTask.setTaskId(taskId);
        measureTask.setMeasureDate(measureDate);
        measureTask.setMeasureType(MeasureType.TRIAL);
        measureTask.setExpression(measurePlan.getExpression());
        measureTask.setTenantCode(measurePlan.getTenantCode());
        MeasureCalculateInput input = new MeasureCalculateInput();
        input.setMeasureTask(measureTask);
        input.setEmployees(employeeNoList);
        this.trailAsync(input);
    }

    /**
     * 获取方案的指标信息
     *
     * @param req req
     * @return PageResponse<MeasureIndexInfoResp>
     */
    public PageResponse<MeasureIndexInfoResp> getPlanIndexDetail(MeasurePlanIndexReq req) {
        String planCode = req.getPlanCode();
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(planCode, CommonFlag.NO.getCodeIntValue());
        if (measurePlan == null) {
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "方案不存在，请检查！");
        }
        String expression = measurePlan.getExpression();
        List<String> indexCodes = StringConvertUtil.expressionSplit(expression);
        if (CollectionUtils.isEmpty(indexCodes)) {
            return PageResponse.empty();
        }
        List<MeasureIndexInfoResp> measureIndexInfoRespList = indexInfoMgrService.getIndexAllListByIndexCodes(indexCodes);
        if (CollectionUtils.isEmpty(measureIndexInfoRespList)) {
            return PageResponse.empty();
        }
        measureIndexInfoRespList.sort(Comparator.comparing(MeasureIndexInfoResp::getLevel, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(MeasureIndexInfoResp::getIndexCode, Comparator.nullsLast(Comparator.naturalOrder())));
        int pageNum = req.getPageNum();
        int pageSize = req.getPageSize();
        List<List<MeasureIndexInfoResp>> measureIndexInfoRespPageList = Lists.partition(measureIndexInfoRespList, pageSize);
        int pages = measureIndexInfoRespPageList.size();
        if (pageNum > pages) {
            return PageResponse.empty();
        }
        int size = measureIndexInfoRespList.size();
        return PageResponse.of((long) size, measureIndexInfoRespPageList.size(), measureIndexInfoRespPageList.get(pageNum - 1));
    }

    /**
     * 试跑
     *
     * @param input input
     */
    private void trailAsync(MeasureCalculateInput input) {
        CompletableFuture.runAsync(() -> {
            MeasureCalculateOutput output = measureCalculateService.tryCalculatePlan(input);
            // 根据测算服务返回结果修改测算任务状态
            MeasureTask measureTask = input.getMeasureTask();
            String taskId = measureTask.getTaskId();
            MeasurePlanTrialTask measurePlanTrialTask = measurePlanTrialTaskDAO.selectByTaskId(taskId);
            if (measurePlanTrialTask == null) {
                log.info("measurePlanTrialTask is null,taskId={}", taskId);
                return;
            }
            boolean isSuccess = output.getResult() != null && output.getResult();
            measurePlanTrialTask.setStatus(isSuccess ? MeasureTaskStatus.SUCCESS.getCode() : MeasureTaskStatus.FAIL.getCode());
            if (!isSuccess) {
                measurePlanTrialTask.setFailReason(output.getMsg());
            }
            measurePlanTrialTaskDAO.updateByPrimaryKeySelective(measurePlanTrialTask);
        }, trialTaskExecutor);
    }

    /**
     * 校验实际绩效日期
     * @param calculationDayType 计算日类型
     * @param frequency         频次
     * @param dateNo            月频次对应的当月日期
     * @param calculationDay    计算日
     */
    private void checkPlanDate(String calculationDayType, String frequency, Integer dateNo, Integer calculationDay){
        //计算日类型为空时，计算日也必须为空
        if(StringUtils.isEmpty(calculationDayType) && calculationDay != null){
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "计算日类型为空时，计算日也必须为空！");
        }
        //当计算日类型不为空的时候，计算日必须在1-31之间
        if(StringUtils.isNotEmpty(calculationDayType) && (calculationDay == null || calculationDay < 0 || calculationDay > 31)){
            throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "计算日类型存在的时候，计算日必须在1-31之间！");
        }
        //如果频率为月频且计算日类型为当月，计算日必须小于月频日期时间
        if(frequency.equals(PlanFrequency.MONTH.getCode()) && CalculationDayType.CURRENT_MONTH.getCode().equals(calculationDayType)){
            //先排除一种特殊情况，dateNo为1时，根据计算时间为T-1的规则，所以实际计算日填什么都没问题
            if(dateNo == 1){
                return;
            }
            if( dateNo <= calculationDay){
                throw new CjjClientException(ResponseCode.PLAN_INFO_MGR_ARGUS_ERROR.getCode(), "频次为月频时，月频日期要大于实际计算日！");
            }
        }
    }

    /**
     * 获取可用方案list
     * @param scene 使用场景
     * @param tenantCode 租户code
     * @return List<SelectMeasurePlanResp>
     */
    public List<SelectMeasurePlanResp> enablePlanList(String scene, String tenantCode) {
        MeasurePlanExample example = new MeasurePlanExample();
        MeasurePlanExample.Criteria criteria = example.createCriteria();
        criteria.andStatusEqualTo(RecordStatusEnum.ENABLE.name())
                .andTenantCodeEqualTo(tenantCode);
        if (StringUtils.isNotEmpty(scene)) {
            criteria.andSceneEqualTo(scene);
        }
        List<MeasurePlan> measurePlans = measurePlanDAO.selectByExample(example);
        if(CollectionUtils.isEmpty(measurePlans)){
            return null;
        }
        return measurePlanConverter.measureDomainList2SelectRespList(measurePlans);
    }

    /**
     * 方案计算详情及最新成功时间
     * @param planCode 方案code
     * @param limitYearMonth 绩效月份
     * @param status 状态
     * @return PlanCalculateDetailResp
     */
    public PlanCalculateDetailResp planCalculateDetail(String planCode, Date limitYearMonth, String status) {
        MeasurePlanExample example = new MeasurePlanExample();
        MeasurePlanExample.Criteria criteria = example.createCriteria().andPlanCodeEqualTo(planCode);
        if(StringUtils.isNotEmpty(status)){
            criteria.andStatusEqualTo(status);
        }
        List<MeasurePlan> measurePlans = measurePlanDAO.selectByExample(example);
        if(CollectionUtils.isEmpty(measurePlans)){
            return null;
        }
        PlanCalculateDetailResp planCalculateDetailResp = measurePlanConverter.measureDomain2PlanCalculateDetailResp(measurePlans.get(0));
        MeasurePlanTask successTask = measureTaskService.getSuccessTask(planCode, limitYearMonth);
        if(successTask == null){
            return planCalculateDetailResp;
        }
        planCalculateDetailResp.setLatestMeasureDate(successTask.getMeasureDate());
        return planCalculateDetailResp;
    }

    /**
     * 判断计划是否存在
     * @param planCode 计划code
     * @return Boolean
     */
    public Boolean dataExistsByPlanCode(String planCode){
        MeasurePlan measurePlan = measurePlanDAO.selectByPlanCode(planCode, CommonFlag.NO.getCodeIntValue());
        return measurePlan != null;
    }

    /**
     * 获取方案下拉数据
     * @param tenantCode 业务线
     * @return List<SelectElementResp>
     */
    public List<SelectElementResp> getPlanSelectData(String tenantCode){
        MeasurePlanExample example = new MeasurePlanExample();
        example.createCriteria().andTenantCodeEqualTo(tenantCode)
                .andSceneEqualTo("ry3")
                .andStatusEqualTo(RecordStatusEnum.ENABLE.name())
                .andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue());
        example.setOrderByClause("created_at desc");
        List<MeasurePlan> measurePlans = measurePlanDAO.selectByExample(example);
        //为空的话直接返回
        List<SelectElementResp> resps = new ArrayList<>();
        if(CollectionUtils.isEmpty(measurePlans)){
            return resps;
        }
        for (MeasurePlan measurePlan : measurePlans) {
            SelectElementResp resp = new SelectElementResp();
            resp.setName(measurePlan.getPlanName());
            resp.setValue(measurePlan.getPlanCode());
            resps.add(resp);
        }
        return resps;
    }

    /**
     * 获取方案场景
     * @return List<SelectElementResp>
     */
    public List<SelectElementResp> getMeasurePlanScene() {
        List<SelectElementResp> resps = new ArrayList<>();

        Map<String, AuthDataSourceConfigDTO> collectionmeasureAuthDataSourceMap = configs.getCollectionmeasureAuthDataSourceMap();
        //如果为空直接返回空
        if(MapUtils.isEmpty(collectionmeasureAuthDataSourceMap)){
            return resps;
        }
        //获取方案场景的配置
        AuthDataSourceConfigDTO planScene = collectionmeasureAuthDataSourceMap.get("planScene");
        //如果为空直接返回
        if(planScene == null || CollectionUtils.isEmpty(planScene.getDataNodes())){
            return resps;
        }
        //调用身份管理平台
        ParameterThreadLocal.setTenantCode("shuhe");
        String uid = ParameterThreadLocal.getUid();
        DataAuthorizationCheckReq dataAuthorizationCheckReq = DataAuthorizationCheckReq.builder()
                .applicationCode("collectionmeasure")
                .dataResourceTypeCode(planScene.getDataResourceTypeCode())
                .userId(uid)
                .build();
        List<DataAuthorizationVo> effectiveDataAuth = new ArrayList<>();
        try {
            effectiveDataAuth.addAll(dataAuthorizationApiFeignClient.findEffectiveDataAuth(dataAuthorizationCheckReq));
        } catch (Exception e) {
            log.error("dataAuthorizationApiFeignClient findEffectiveDataAuth error", e);
        }
        if(CollectionUtils.isEmpty(effectiveDataAuth)){
            return resps;
        }
        Map<String, String> authDataMap = planScene.getDataNodes().stream().collect(Collectors.toMap(AuthDataSourceConfigDTO.DataNode::getDataResourceCode, AuthDataSourceConfigDTO.DataNode::getDataResourceName));
        for (DataAuthorizationVo effectiveDataAuthItem : effectiveDataAuth) {
            SelectElementResp resp = new SelectElementResp();
            resp.setName(authDataMap.get(effectiveDataAuthItem.getResourceOuterCode()));
            resp.setValue(effectiveDataAuthItem.getResourceOuterCode());
            resps.add(resp);
        }
        return resps;
    }
}
