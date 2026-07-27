package cn.caijiajia.aresplus.application.service.workOrder;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.application.service.DepartmentService;
import cn.caijiajia.aresplus.application.service.notary.FeatureStoreService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.dto.enums.*;
import cn.caijiajia.aresplus.infrastructure.mapper.*;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfoRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcWorkOrder;
import cn.caijiajia.collectionbase.enums.UserType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * WorkOrderAllocationService
 *
 * @author qiumingli
 */
@Slf4j
@Service
public class WorkOrderAllocationService {
    @Resource
    protected PlcUserMapper plcUserMapper;
    @Resource
    private PlcRuleCodeMapper plcRuleCodeMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private PlcCaseInfoRecordMapper plcCaseInfoRecordMapper;
    @Resource
    private PlcUserSchedulingMapper plcUserSchedulingMapper;
    @Resource
    private PlcOutSourceCompanyMapper plcOutSourceCompanyMapper;
    @Resource
    protected DepartmentService departmentService;
    @Resource
    private FeatureStoreService featureStoreService;
    @Resource
    private RedisTemplate<String, String> jsonRedisTemplate;
    @Resource
    protected Configs configs;

    /**
     * 根据公司Code、工单类型获取人员Id
     *
     * @param companyCode 公司Code
     * @param orderType   工单类型
     * @return List<Long>
     */
    public List<Long> getUserIdByCompanyCodeAndOrderType(String companyCode, String orderType) {
        Long resourceId = this.getResourceIdByOrderType(orderType);
        // 获取公司Code下具有指定处理权限的用户
        return this.getUserIdByCompanyCodeAndResourceId(companyCode, resourceId);
    }

    /**
     * 根据机构Id、工单类型获取人员Id
     *
     * @param deptId    机构Id
     * @param orderType 工单类型
     * @return List<Long>
     */
    public List<Long> getUserIdByDeptIdAndOrderType(Long deptId, String orderType) {
        Long resourceId = this.getResourceIdByOrderType(orderType);
        // 获取部门下具有指定处理权限的用户
        return plcUserMapper.findByUserResourceIdAndDeptId(resourceId, deptId);
    }

    /**
     * 根据公司Code、资源Id获取人员Id
     *
     * @param companyCode 公司Code
     * @param resourceId  资源Id
     * @return List<Long>
     */
    public List<Long> getUserIdByCompanyCodeAndResourceId(String companyCode, Long resourceId) {
        // 根据公司查询机构
        List<Long> deptIdList = departmentService.getDeptIdByCompanyCode(companyCode);
        if (CollectionUtils.isEmpty(deptIdList)) {
            log.info("no deptIdList,companyCode:{}", companyCode);
            return Collections.emptyList();
        }
        // 获取部门下具有指定处理权限的用户
        Set<Long> userIdSet = plcUserMapper.selectUserIdByDeptIdAndUserResourceId(deptIdList, resourceId);
        return new ArrayList<>(userIdSet);
    }

    /**
     * 根据CaseInfo获取规则码类型
     *
     * @param caseInfo 案件
     * @return String
     */
    public String getRuleCategoryByCaseInfo(CaseInfo caseInfo) {
        // 查询规则码对应的类型
        String ruleCode = caseInfo.getRuleCode();
        if (StringUtils.isBlank(ruleCode)) {
            return null;
        }
        return plcRuleCodeMapper.selectRuleCategoryByRuleCode(ruleCode);
    }

    /**
     * 根据CaseInfo获取案件所属机构Id
     *
     * @param caseInfo 案件
     * @return String
     */
    public Long getDeptIdByCaseInfo(CaseInfo caseInfo) {
        // 获取部门Id
        String caseNumber = caseInfo.getCaseNumber();
        CaseInfoRecord caseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(caseNumber);
        if (caseInfoRecord == null) {
            return null;
        }
        String deptCode = caseInfoRecord.getDeptCode();
        if (StringUtils.isBlank(deptCode)) {
            return null;
        }
        return plcDepartmentMapper.selectIdByDeptCode(deptCode);
    }

    /**
     * 根据工单类型获取权限Id
     *
     * @param orderType 工单类型
     * @return Long
     */
    public Long getResourceIdByOrderType(String orderType) {
        // 工单资源映射
        Map<String, Long> aresWorkOrderResourceMapping = configs.getAresWorkOrderResourceMapping();
        return aresWorkOrderResourceMapping.get(orderType);
    }

    /**
     * 工单尝试分配给主催
     *
     * @param plcWorkOrder 工单
     * @param caseNumber   客户号
     * @param groupType    分组类型
     */
    public void tryDistribute2CurrentCollector(PlcWorkOrder plcWorkOrder, String caseNumber, String groupType) {
        String bpmNo = plcWorkOrder.getBpmNo();
        plcWorkOrder.setGroupType(groupType);
        CaseInfoRecord caseInfoRecord = plcCaseInfoRecordMapper.findByCaseNumber(caseNumber);
        // 是否分案
        if (caseInfoRecord == null) {
            // 待分配
            log.info("no caseInfoRecord,bpmNo:{},caseNumber:{}", bpmNo, caseNumber);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        // 是否存在用户
        Long userId = caseInfoRecord.getCurrentCollectorId();
        if (userId == null) {
            // 待分配
            log.info("no currentCollectorId,bpmNo:{},caseNumber:{}", bpmNo, caseNumber);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        // 用户是否存在
        PlcUser plcUser = plcUserMapper.findById(userId);
        if (plcUser == null) {
            // 待分配
            log.info("no plcUser,bpmNo:{},caseNumber:{},userId:{}", bpmNo, caseNumber, userId);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        // 用户是否在职
        if (ProfessionalStatus.DIMISSION.name().equals(plcUser.getUserStatus())) {
            // 待分配
            log.info("user dimission,bpmNo:{},caseNumber:{},userId:{}", bpmNo, caseNumber, userId);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        // 分配工单
        plcWorkOrder.setOperatorId(userId);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        log.info("distribute to currentCollectorId suc,bpmNo:{},userId:{}", bpmNo, userId);
    }

    /**
     * 分发资处工单至Themis
     *
     * @param plcWorkOrder 工单
     * @param uid          uid
     * @param groupType    分组
     * @return boolean true 是、否
     */
    public boolean distributeWorkOrder2Themis(PlcWorkOrder plcWorkOrder, String uid, String groupType) {
        String bpmNo = plcWorkOrder.getBpmNo();
        // 根据客户号获取公司Code
        String featureKey = configs.getThemisCaseCompanyCodeMagicKey();
        String companyCode = featureStoreService.getFeatureValueByUid(bpmNo, uid, featureKey);
        if (StringUtils.isBlank(companyCode)) {
            log.info("no themis companyCode,bpmNo:{},uid:{}", bpmNo, uid);
            return false;
        }
        // 是否启用
        int count = plcOutSourceCompanyMapper.countByCompanyCodeAndCompanyStatus(companyCode, CommonState.ENABLED.name());
        if (count == 0) {
            // 待分配
            log.info("themis companyCode not enable,bpmNo:{},companyCode:{}", bpmNo, companyCode);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return true;
        }
        // 获取处理人
        String orderType = plcWorkOrder.getOrderType();
        List<Long> userIdList = this.getUserIdByCompanyCodeAndOrderType(companyCode, orderType);
        if (CollectionUtils.isNotEmpty(userIdList)) {
            // 分配
            log.info("distribute themis to userId,bpmNo:{},companyCode::{},userIdList:{}", bpmNo, companyCode, userIdList);
            this.distributeWorkOrderByUserIdList(plcWorkOrder, WorkOrderDistributeScene.THEMIS.getCode() + companyCode, userIdList, groupType);
            return true;
        }
        // 获得机构负责人
        Long deptOwnerUserIdByCompanyCode = departmentService.getDeptOwnerIdByCompanyCode(companyCode);
        if (deptOwnerUserIdByCompanyCode != null) {
            log.info("distribute themis to deptOwnerUserId,bpmNo:{},companyCode::{},deptOwnerUserIdByCompanyCode:{}", bpmNo, companyCode, deptOwnerUserIdByCompanyCode);
            plcWorkOrder.setOperatorId(deptOwnerUserIdByCompanyCode);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
            plcWorkOrder.setGroupType(groupType);
            return true;
        }
        // 待分配
        log.info("unassigned themis,bpmNo:{},companyCode:{},userIdList:{}", bpmNo, companyCode, userIdList);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
        return true;
    }

    /**
     * 分发资处工单至反委托
     *
     * @param plcWorkOrder 工单
     * @param uid          uid
     * @param groupType    分组
     * @return boolean true 成功 false 失败
     */
    public boolean distributeWorkOrder2CounterDelegation(PlcWorkOrder plcWorkOrder, String uid, String groupType) {
        String bpmNo = plcWorkOrder.getBpmNo();
        // 根据客户号获取反委托公司Code
        String featureKey = configs.getCounterDelegationFeatureKey();
        String companyCode = featureStoreService.getFeatureValueByUid(bpmNo, uid, featureKey);
        if (StringUtils.isBlank(companyCode)) {
            log.info("no counterDelegation companyCode try distribute other,bpmNo:{},uid:{}", bpmNo, uid);
            return false;
        }
        // 异常处理
        if (Constants.DEFAULT_ERROR.equals(companyCode)) {
            // 待分配
            log.info("unassigned counterDelegation companyCode D#999,bpmNo:{},companyCode:{}", bpmNo, companyCode);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return true;
        }
        // 是否启用
        int count = plcOutSourceCompanyMapper.countByCompanyCodeAndCompanyStatus(companyCode, CommonState.ENABLED.name());
        if (count == 0) {
            // 待分配
            log.info("unassigned counterDelegation companyCode not enable,bpmNo:{},companyCode:{}", bpmNo, companyCode);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return true;
        }
        // 根据公司Code、工单类型获取人员Id
        String orderType = plcWorkOrder.getOrderType();
        List<Long> userIdList = this.getUserIdByCompanyCodeAndOrderType(companyCode, orderType);
        if (CollectionUtils.isNotEmpty(userIdList)) {
            // 分配
            log.info("distribute counterDelegation to userId,bpmNo:{},companyCode:{},userIdList:{}", bpmNo, companyCode, userIdList);
            this.distributeWorkOrderByUserIdList(plcWorkOrder, WorkOrderDistributeScene.COUNTER_DELEGATION.getCode() + companyCode, userIdList, groupType);
            return true;
        }
        // 获得机构负责人
        Long deptOwnerUserIdByCompanyCode = departmentService.getDeptOwnerIdByCompanyCode(companyCode);
        if (deptOwnerUserIdByCompanyCode != null) {
            log.info("distribute counterDelegation to deptOwnerUserId,bpmNo:{},companyCode:{},deptOwnerUserId:{}", bpmNo, companyCode, deptOwnerUserIdByCompanyCode);
            plcWorkOrder.setOperatorId(deptOwnerUserIdByCompanyCode);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
            plcWorkOrder.setGroupType(groupType);
            return true;
        }
        // 待分配
        log.info("unassigned counterDelegation,bpmNo:{},companyCode:{}", bpmNo, companyCode);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
        return true;
    }

    /**
     * 投诉处理分配
     *
     * @param plcWorkOrder 工单
     */
    public void distributeWorkOrderForComplaintDeal(PlcWorkOrder plcWorkOrder) {
        // 工单号
        String bpmNo = plcWorkOrder.getBpmNo();
        // 根据工单类型获取权限Id
        Long resourceId = this.getResourceIdByOrderType(plcWorkOrder.getOrderType());
        // 根据权限Id获取人员Id
        List<Long> userIdList = plcUserMapper.findByUserResourceId(resourceId);
        if (CollectionUtils.isEmpty(userIdList)) {
            // 待分配
            log.info("unassigned complaintDeal,bpmNo:{},resourceId:{}", bpmNo, resourceId);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        // 过滤得出“投诉组”人员
        userIdList = plcUserMapper.findByUserIdAndUserType(userIdList, UserType.personnelType34.getCode());
        if (CollectionUtils.isEmpty(userIdList)) {
            // 待分配
            log.info("unassigned complaintDeal,bpmNo:{},resourceId:{},userType:{}", bpmNo, resourceId, UserType.personnelType34.getCode());
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        // 过滤得出当日存在班或加班的人员
        userIdList = plcUserSchedulingMapper.selectWorkUserIdByUserId(userIdList, DateUtils.getTimeAtStartOfDay(new Date()));
        if (CollectionUtils.isEmpty(userIdList)) {
            // 待分配
            log.info("unassigned complaintDeal no scheduling,bpmNo:{}", bpmNo);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        log.info("complaintDeal distribute to userId,bpmNo:{},userIdList:{}", bpmNo, userIdList);
        // 分配
        this.distributeWorkOrderByUserIdList(plcWorkOrder, WorkOrderDistributeScene.COMPLAINT_DEAL.getCode(), userIdList, null);
    }

    /**
     * 投诉处理分配
     *
     * @param plcWorkOrder 工单
     * @param userIdList   人员
     */
    public boolean distributeWorkOrderForComplaintDeal(PlcWorkOrder plcWorkOrder, List<Long> userIdList) {
        // 工单号
        String bpmNo = plcWorkOrder.getBpmNo();
        // 过滤得出当日存在班或加班的人员
        userIdList = plcUserSchedulingMapper.selectWorkUserIdByUserId(userIdList, DateUtils.getTimeAtStartOfDay(new Date()));
        if (CollectionUtils.isEmpty(userIdList)) {
            // 待分配
            log.info("unassigned complaintDeal no scheduling,bpmNo:{}", bpmNo);
            return false;
        }
        // 分配
        String cacheKey = RedisCacheKey.WORK_ORDER_USER.getCode() + plcWorkOrder.getOrderType();
        this.distributeWorkOrderByUserIdList(plcWorkOrder, cacheKey, userIdList, null);
        return true;
    }

    /**
     * 工单按照人来分配
     *
     * @param plcWorkOrder             工单
     * @param workOrderDistributeScene 分配场景
     * @param userIdList               人员
     * @param groupType                分组类型
     */
    public void distributeWorkOrderByUserIdList(PlcWorkOrder plcWorkOrder, String workOrderDistributeScene,
                                                List<Long> userIdList, String groupType) {
        // 组装key
        String orderType = plcWorkOrder.getOrderType();
        String cacheKey = RedisCacheKey.WORK_ORDER_USER.getCode() + orderType + Constants.COLON_EN + workOrderDistributeScene;
        // 工单号
        String bpmNo = plcWorkOrder.getBpmNo();
        if (CollectionUtils.isEmpty(userIdList)) {
            // 待分配
            log.info("userIdList is null,bpmNo:{}", bpmNo);
            plcWorkOrder.setOrderStatus(WorkOrderStatus.UNASSIGNED.getCode());
            return;
        }
        // 排序
        userIdList.sort(Comparator.comparing(Long::intValue));
        // 取出缓存中现有的工单处理人
        Long currentUserId = null;
        try {
            String value = jsonRedisTemplate.opsForValue().get(cacheKey);
            if (StringUtils.isNotBlank(value)) {
                currentUserId = Long.valueOf(value);
            }
        } catch (Exception e) {
            log.error("error,cacheKey:{}", cacheKey, e);
        }
        if (currentUserId == null) {
            currentUserId = userIdList.get(0);
        } else {
            Long finalValue = currentUserId;
            // 剩余的工单处理人
            List<Long> leftUserList = userIdList.stream().filter(userId -> userId > finalValue).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(leftUserList)) {
                // 分配了一圈，从头开始分配
                currentUserId = userIdList.get(0);
            } else {
                // 目的为了循环分配工单
                currentUserId = leftUserList.get(0);
            }
        }
        // 分配
        plcWorkOrder.setOperatorId(currentUserId);
        plcWorkOrder.setOrderStatus(WorkOrderStatus.INIT.getCode());
        plcWorkOrder.setGroupType(groupType);
        log.info("distribute suc,bpmNo:{},currentUserId:{},groupType:{}", bpmNo, currentUserId, groupType);
        jsonRedisTemplate.opsForValue().set(cacheKey, currentUserId.toString(), RedisCacheKey.WORK_ORDER_USER.getExpire(), RedisCacheKey.WORK_ORDER_USER.getTimeUnit());
    }

}