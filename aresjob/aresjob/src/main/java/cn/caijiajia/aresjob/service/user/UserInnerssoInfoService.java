package cn.caijiajia.aresjob.service.user;

import cn.caijiajia.aresjob.ares.domain.*;
import cn.caijiajia.aresjob.ares.mapper.*;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.converter.InnerssoUserConverter;
import cn.caijiajia.aresjob.converter.MsgNoticeConverter;
import cn.caijiajia.aresjob.converter.UserConverter;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.feign.idaas.client.IdaasFeignClient;
import cn.caijiajia.aresjob.feign.idaas.vo.DeptInfo;
import cn.caijiajia.aresjob.feign.idaas.vo.StaffInfo;
import cn.caijiajia.aresjob.model.InnerssoConfigDTO;
import cn.caijiajia.aresjob.model.InnerssoSyncDTO;
import cn.caijiajia.aresjob.repository.*;
import cn.caijiajia.aresjob.util.DateUtils;
import cn.caijiajia.aresjob.util.JsonUtil;
import cn.caijiajia.aresplus.dto.enums.MsgNoticeType;
import cn.caijiajia.aresplus.dto.enums.NoticeMsgName;
import cn.caijiajia.aresplus.dto.enums.NoticeMsgStatus;
import cn.caijiajia.aresplus.dto.enums.NoticeMsgType;
import cn.caijiajia.collectionbase.common.Constants;
import cn.caijiajia.collectionbase.common.SystemParamKey;
import cn.caijiajia.collectionbase.encrypt.EncryptUtil;
import cn.caijiajia.collectionbase.enums.*;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 北森同步
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class UserInnerssoInfoService {
    @Resource
    private IdaasFeignClient idaasFeignClient;
    @Resource
    private UserFieldRepository userFieldRepository;
    @Resource
    private UserRepository userRepository;
    @Resource
    private UserAgentRepository userAgentRepository;
    @Resource
    private ConstantConfigRepository constantConfigRepository;
    @Resource
    private PlcSystemParamMapper plcSystemParamMapper;
    @Resource
    private PlcCaseInfoRecordExtMapper plcCaseInfoRecordExtMapper;
    @Resource
    private PlcInnerssoUserExtMapper plcInnerssoUserExtMapper;
    @Resource
    private PlcUserRoleExtMapper plcUserRoleExtMapper;
    @Resource
    private UserConverter userConverter;
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcMsgNoticePushExtMapper plcMsgNoticePushExtMapper;
    @Resource
    private PlcMsgNoticeExtMapper plcMsgNoticeExtMapper;
    @Resource
    private InnerssoUserConverter innerssoUserConverter;
    @Resource
    private Configs configs;
    @Resource
    private MsgNoticeConverter msgNoticeConverter;
    @Resource
    private PlcCloudMobileAccountRepository plcCloudMobileAccountRepository;
    @Resource
    private MobileAccountRepository mobileAccountRepository;

    /**
     * 同步北森用户
     *
     * @return JobResult
     */
    public JobResult syncInnerssoUser() {
        log.info("innersso sync start");
        // 获取配置
        List<InnerssoConfigDTO> innerssoConfigDTOList = configs.getInnerssoConfigDTOList();
        // 获取对应配置下的，所有员工信息
        List<InnerssoSyncDTO> innerssoSyncDTOList = this.getInnerssoSyncDTO(innerssoConfigDTOList);
        if (CollectionUtils.isEmpty(innerssoSyncDTOList)) {
            log.error("innersso data is null");
            // Job执行失败
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        // 按照业务类型遍历处理
        innerssoSyncDTOList.forEach(innerssoSyncDTO -> {
            // 获取对应业务类型的配置
            InnerssoConfigDTO innerssoConfigDTO = innerssoSyncDTO.getInnerssoConfigDTO();
            String businessType = innerssoConfigDTO.getBusinessType();
            try {
                // 待同步员工
                List<StaffInfo> staffInfoList = innerssoSyncDTO.getStaffInfoList();
                if (CollectionUtils.isEmpty(staffInfoList)) {
                    log.error("innersso data is null,innerssoConfigDTO:{}", JsonUtil.writeValueAsString(innerssoConfigDTO));
                    return;
                }
                log.debug("innersso sync start,innerssoConfigDTO:{}", JsonUtil.writeValueAsString(innerssoConfigDTO));
                // 同步对应业务类型下的用户
                UserInnerssoContext userInnerssoContext = this.trySyncInnerssoUserByBusinessType(innerssoConfigDTO, staffInfoList);
                // 发送对应业务类型的系统消息
                this.sendSysMessage(innerssoConfigDTO, userInnerssoContext);
                log.info("innersso sync end,businessType:{},syncInnerssoDeptId:{}", businessType, innerssoConfigDTO.getSyncInnerssoDeptId());
            } catch (Exception e) {
                log.error("innersso sync error,innerssoConfigDTO:{}", JsonUtil.writeValueAsString(innerssoConfigDTO), e);
            }
        });
        log.info("innersso sync end");
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 获取同步部门下所有员工
     *
     * @param innerssoConfigDTOList 北森员工信息同步配置
     * @return List<InnerssoSyncDTO>
     */
    private List<InnerssoSyncDTO> getInnerssoSyncDTO(List<InnerssoConfigDTO> innerssoConfigDTOList) {
        // 查出业务类型对应的所有部门
        List<InnerssoSyncDTO> innerssoSyncDTOList = this.getInnerssoOrgIdMap(innerssoConfigDTOList);
        if (CollectionUtils.isEmpty(innerssoSyncDTOList)) {
            log.error("innersso sync error,innerssoSyncDTOList is empty");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_SYNC_DEPT_FILTER_RESULT_EMPTY);
        }
        // 获取所有部门下的员工
        this.getInnerssoStaffMap(innerssoSyncDTOList);
        return innerssoSyncDTOList;
    }

    /**
     * 查出业务类型对应的所有部门
     *
     * @param innerssoConfigDTOList 北森员工信息同步配置
     * @return List<InnerssoSyncDTO>
     */
    private List<InnerssoSyncDTO> getInnerssoOrgIdMap(List<InnerssoConfigDTO> innerssoConfigDTOList) {
        // 查出所有部门
        List<DeptInfo> allDeptInfoList = idaasFeignClient.getAllDept();
        log.info("innersso sync get dept,allDeptInfoList:{}", JSONObject.toJSONString(allDeptInfoList));
        if (CollectionUtils.isEmpty(allDeptInfoList)) {
            log.error("innersso sync error,dept is empty");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_DEPT_ERROR);
        }
        // 调解同步的部门Id
        Set<String> mediationSyncInnerssoDeptIdSet = innerssoConfigDTOList.stream()
                .filter(innerssoConfigDto -> BusinessType.MEDIATION.name().equals(innerssoConfigDto.getBusinessType()))
                .map(InnerssoConfigDTO::getSyncInnerssoDeptId)
                .collect(Collectors.toSet());
        // 遍历
        return innerssoConfigDTOList.stream().map(innerssoConfigDto -> {
            InnerssoSyncDTO innerssoSyncDTO = new InnerssoSyncDTO();
            innerssoSyncDTO.setInnerssoConfigDTO(innerssoConfigDto);
            // 业务类型
            String businessType = innerssoConfigDto.getBusinessType();
            // 需要同步的机构Id
            String syncInnerssoDeptId = innerssoConfigDto.getSyncInnerssoDeptId();
            if (syncInnerssoDeptId == null) {
                log.error("innersso sync error,syncInnerssoDeptId is null,businessType:{}", businessType);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_SYNC_INNERSSO_DEPTID_CONFIG_ERROR);
            }
            // 筛选出需要同步的机构Id
            Optional<DeptInfo> deptInfoOptional = allDeptInfoList.stream()
                    .filter(deptInfo -> syncInnerssoDeptId.equals(deptInfo.getOrgId()))
                    .findFirst();
            if (!deptInfoOptional.isPresent()) {
                log.error("innersso sync error,no target innerssoDeptId,businessType:{},syncInnerssoDeptId:{}", businessType, syncInnerssoDeptId);
                return innerssoSyncDTO;
            }
            // 需要同步的机构信息
            DeptInfo syncDeptInfo = deptInfoOptional.get();
            String syncDeptInfoPathId = syncDeptInfo.getPathId();
            // 催收部门是否需要移除调解部门：当前在同步催收业务类型 且 存在调解同步部门Id
            boolean isNeedRemoveMediation = BusinessType.COLLECTION.name().equals(businessType);
            // 汇总其子级机构
            Map<String, String> orgIdAndOrgNameMap = allDeptInfoList.stream()
                    .filter(deptInfo -> {
                        // 部门路径Id为空，则不处理
                        if (StringUtils.isBlank(deptInfo.getPathId())) {
                            return false;
                        }
                        // 催收部门数据同步时，如果包含调解机构Id，则移除
                        String pathId = deptInfo.getPathId();
                        if (isNeedRemoveMediation && this.containsSyncInnerssoDeptId(pathId, mediationSyncInnerssoDeptIdSet)) {
                            return false;
                        }
                        // 是否是催收部门及子部门
                        return pathId.startsWith(syncDeptInfoPathId);
                    })
                    .collect(Collectors.toMap(DeptInfo::getOrgId, DeptInfo::getOrgName, (k1, k2) -> k2));
            // 添加当前机构
            orgIdAndOrgNameMap.put(syncDeptInfo.getOrgId(), syncDeptInfo.getOrgName());
            // 每个业务类型，对应的需要同步的机构Id
            innerssoSyncDTO.setOrgIdAndOrgNameMap(orgIdAndOrgNameMap);
            log.info("innersso sync get dept,innerssoSyncDTO:{}", JSONObject.toJSONString(innerssoSyncDTO));
            return innerssoSyncDTO;
        }).collect(Collectors.toList());
    }

    /**
     * 获取对应业务类型下的员工
     *
     * @param innerssoSyncDTOList 北森员工信息同步
     */
    private void getInnerssoStaffMap(List<InnerssoSyncDTO> innerssoSyncDTOList) {
        // 查询出所有员工信息:数据量 千
        List<StaffInfo> allStaffInfoList = idaasFeignClient.getAllStaffInfo();
        log.debug("innersso sync get staff,allStaffInfoList:{}", JSONObject.toJSONString(allStaffInfoList));
        if (CollectionUtils.isEmpty(allStaffInfoList)) {
            log.error("innersso sync error,allStaffInfoList is empty");
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_DEPT_ERROR);
        }
        // 过滤需要的员工信息
        allStaffInfoList.forEach(staffInfo -> {
            log.info("innersso sync get staff,staffInfo:{}", JSONObject.toJSONString(staffInfo));
            // 当前员工的机构Id
            String currentStaffOrgId = staffInfo.getOrgId();
            // 遍历配置
            for (InnerssoSyncDTO innerssoSyncDTO : innerssoSyncDTOList) {
                InnerssoConfigDTO innerssoConfigDTO = innerssoSyncDTO.getInnerssoConfigDTO();
                String businessType = innerssoConfigDTO.getBusinessType();
                // 获取对应业务类型下的机构:orgId、orgName
                Map<String, String> orgIdAndOrgNameMap = innerssoSyncDTO.getOrgIdAndOrgNameMap();
                if (orgIdAndOrgNameMap == null || orgIdAndOrgNameMap.isEmpty()) {
                    log.error("innersso sync error,no org match by config,businessType:{}", businessType);
                    continue;
                }
                // 是否在对应的机构中
                if (StringUtils.isNotBlank(currentStaffOrgId) && orgIdAndOrgNameMap.containsKey(currentStaffOrgId)) {
                    // 使用部门名称，填充员工上的部门名称
                    staffInfo.setDeptName(orgIdAndOrgNameMap.get(currentStaffOrgId));
                    // 添加同步对象里
                    innerssoSyncDTO.getStaffInfoList().add(staffInfo);
                    break;
                }
                // 如果不在对应机构中，则看是否离职 & 在贷后
                boolean isDimission = UserStatus.DIMISSION.getActive().equals(staffInfo.getActive())
                        && userRepository.existsByUserUid(staffInfo.getUserId(), businessType);
                if (isDimission) {
                    // 添加同步对象里
                    innerssoSyncDTO.getStaffInfoList().add(staffInfo);
                    break;
                }
            }
        });
    }

    /**
     * 按照业务类型，同步用户
     *
     * @param innerssoConfigDTO 北森员工信息同步配置
     * @param staffInfoList     用户信息
     */
    private UserInnerssoContext trySyncInnerssoUserByBusinessType(InnerssoConfigDTO innerssoConfigDTO, List<StaffInfo> staffInfoList) {
        // Job上下文
        UserInnerssoContext userInnerssoContext = new UserInnerssoContext();
        // 入职数量
        userInnerssoContext.setDimissionNum(new AtomicInteger(0));
        // 离职数量
        userInnerssoContext.setEntryNum(new AtomicInteger(0));
        // 遍历处理
        staffInfoList.forEach(staffInfo -> {
            try {
                // 同步用户信息
                this.syncInnerssoUserByBusinessType(innerssoConfigDTO, userInnerssoContext, staffInfo);
                // 保存北森信息
                this.insertInnerssoUser(staffInfo);
                // 预约权限关闭处理
                this.dealPermissionClosing(innerssoConfigDTO, staffInfo);
            } catch (Exception e) {
                if (e instanceof CjjClientException) {
                    log.warn("innersso data error,staffInfo:{}", staffInfo, e);
                    return;
                }
                log.error("innersso data error,staffInfo:{}", staffInfo, e);
            }
        });
        return userInnerssoContext;
    }

    /**
     * 同步用户信息
     *
     * @param staffInfo           staffInfo
     * @param userInnerssoContext userInnerssoContext
     */
    private void syncInnerssoUserByBusinessType(InnerssoConfigDTO innerssoConfigDTO, UserInnerssoContext userInnerssoContext, StaffInfo staffInfo) {
        // 当前用户
        String currentUserUid = staffInfo.getUserId();
        String currentEmployeeNo = staffInfo.getEmployeeNo();
        Integer currentActive = staffInfo.getActive();
        // 获取昨日数据
        PlcInnerssoUser yesterdayPlcInnerssoUser = plcInnerssoUserExtMapper.selectByUserUidAndIsDeleted(currentUserUid, CommonFlag.NO.getCodeIntValue());
        if (yesterdayPlcInnerssoUser == null) {
            // 异常情况：判断贷后用户是否存在，存在则更新
            boolean userExist = this.tryUpdateUser(staffInfo);
            // 是否需要新建用户
            if (userExist || UserStatus.DIMISSION.getActive().equals(currentActive)) {
                // 贷后存在该用户 || 北森员工离职
                return;
            }
            // 贷后不存在该用户 & 北森员工在职
            // 新入职员工
            this.createUser(innerssoConfigDTO, staffInfo);
            // 新入职员工人数+1
            userInnerssoContext.getEntryNum().incrementAndGet();
            return;
        }
        // 逻辑删除老的北森同步数据
        int row = this.deleteOldPlcInnerssoUser(currentUserUid);
        log.debug("innersso sync,delete old innersso user,employeeNo:{},row:{}", currentEmployeeNo, row);
        if (CommonFlag.YES.getCodeIntValue().equals(currentActive)) {
            // 在职同步处理
            boolean userExist = this.tryUpdateUser(staffInfo);
            // 旧数据是离职，说明重新入职了
            boolean isEnterSecondTime = null != yesterdayPlcInnerssoUser.getActive()
                    && UserStatus.DIMISSION.getActive().byteValue() == yesterdayPlcInnerssoUser.getActive()
                    && userExist;
            if (isEnterSecondTime) {
                // 入职消息人数+1
                userInnerssoContext.getEntryNum().incrementAndGet();
            }
            return;
        }
        // 离职处理
        // 昨日北森员工是否为离职状态
        boolean isYesterdayDismiss = null == yesterdayPlcInnerssoUser.getActive()
                || UserStatus.DIMISSION.getActive().byteValue() == yesterdayPlcInnerssoUser.getActive();
        if (isYesterdayDismiss) {
            log.debug("innersso sync,dismiss no need deal,employeeNo:{}", currentEmployeeNo);
            return;
        }
        // 昨日北森员工入职状态，则进行离职操作
        this.dimissionUser(innerssoConfigDTO, staffInfo, true);
        // 需要发送离职消息人数+1
        userInnerssoContext.getDimissionNum().incrementAndGet();
    }

    /**
     * 创建用户
     *
     * @param innerssoConfigDTO 北森员工信息同步配置
     * @param staffInfo         staffInfo
     */
    private void createUser(InnerssoConfigDTO innerssoConfigDTO, StaffInfo staffInfo) {
        // 转换
        PlcUser newPlcUser = innerssoUserConverter.toPlcUser(staffInfo);
        // 入职默认机构
        Long entryDeptId = innerssoConfigDTO.getEntryDeptId();
        newPlcUser.setDeptId(entryDeptId);
        // 用户状态
        String userStatus = CommonFlag.YES.getCodeIntValue().equals(staffInfo.getActive()) ? ProfessionalStatus.ONTHEJOB.name() : ProfessionalStatus.DIMISSION.name();
        newPlcUser.setUserStatus(userStatus);
        // 部门处理
        String deptName = staffInfo.getDeptName();
        if (StringUtils.isNotBlank(deptName)) {
            // 尝试翻译部门,得到Code
            PlcConstantConfig plcConstantConfig = constantConfigRepository.findByParamNameAndParentParamCode(deptName, Constants.dept);
            newPlcUser.setDept(plcConstantConfig == null ? deptName : plcConstantConfig.getParamCode());
        }
        // 密码
        PlcSystemParam plcSystemParam = plcSystemParamMapper.selectByParamCode(SystemParamKey.DEFAULT_PASSWORD);
        newPlcUser.setPassword(EncryptUtil.encrypt(EncryptArithmetic.MD5, EncryptUtil.encrypt(EncryptArithmetic.MD5, plcSystemParam.getParamValue())));
        // 是否管理员
        newPlcUser.setIsAdmin(CommonFlag.NO.getCodeIntValue().shortValue());
        // 分案开关
        newPlcUser.setCaseSwitch(SwitchState.OPEN.name());
        // 分案系数
        newPlcUser.setProportion(BigDecimal.ONE);
        // 机构修改时间
        newPlcUser.setDeptChangeDate(new Date());
        // 业务类型
        newPlcUser.setBusinessType(innerssoConfigDTO.getBusinessType());
        // 登录方式
        newPlcUser.setLoginWay(LoginWay.FACE.getCode());
        // 操作人
        newPlcUser.setOperatorId(1L);
        newPlcUser.setOperatorRealName(Constants.SYSTEM_JOB);
        newPlcUser.setIsDel(CommonFlag.YES.getCodeIntValue());
        // 用户变更记录
        PlcUserChangeLog plcUserChangeLog = userConverter.toPlcUserChangeLog(newPlcUser);
        // 创建用户
        userRepository.createUser(newPlcUser, plcUserChangeLog);
        log.info("innersso sync,create user suc,employeeNo:{}", staffInfo.getEmployeeNo());
    }

    /**
     * 同步更新用户
     *
     * @param staffInfo 员工
     * @return boolean true 同步成功 false 同步失败
     */
    private boolean tryUpdateUser(StaffInfo staffInfo) {
        // 校验并获取userId
        Long userId = this.checkAndGetUserId(staffInfo);
        if (userId == null) {
            // 走新增逻辑
            return false;
        }
        // 同步数据:仅按需更新部分字段
        PlcUser updatePlcUser = new PlcUser();
        updatePlcUser.setId(userId);
        // 姓名
        updatePlcUser.setRealName(staffInfo.getCommonName());
        // 邮箱
        updatePlcUser.setUserEmail(staffInfo.getEmail());
        // 职场
        updatePlcUser.setJobMarket(staffInfo.getPlace());
        // 用户状态
        String userStatus = CommonFlag.YES.getCodeIntValue().equals(staffInfo.getActive()) ? ProfessionalStatus.ONTHEJOB.name() : ProfessionalStatus.DIMISSION.name();
        updatePlcUser.setUserStatus(userStatus);
        // 入职时间
        updatePlcUser.setEntryTime(staffInfo.getEntryDate());
        // 部门处理
        String deptName = staffInfo.getDeptName();
        if (StringUtils.isNotBlank(deptName)) {
            // 尝试翻译部门,得到Code
            PlcConstantConfig plcConstantConfig = constantConfigRepository.findByParamNameAndParentParamCode(deptName, Constants.dept);
            updatePlcUser.setDept(plcConstantConfig == null ? deptName : plcConstantConfig.getParamCode());
        }
        // 用户uid
        updatePlcUser.setUserUid(staffInfo.getUserId());
        int row = plcUserMapper.updateByPrimaryKeySelective(updatePlcUser);
        log.info("innersso sync,update user suc,userId:{},row:{}", userId, row);
        return true;
    }

    /**
     * 离职用户
     *
     * @param innerssoConfigDTO 北森员工信息同步配置
     * @param staffInfo         员工信息
     * @param updateDept        是否更新离职部门
     */
    private void dimissionUser(InnerssoConfigDTO innerssoConfigDTO, StaffInfo staffInfo, boolean updateDept) {
        // 校验
        String userUid = staffInfo.getUserId();
        PlcUser plcUser = userRepository.findByUserUid(userUid);
        if (plcUser == null) {
            log.info("innersso sync,dimission user not find,userUid:{}", userUid);
            return;
        }
        // 校验是否名下有案件
        Long userId = plcUser.getId();
        boolean isCurrentUserHasCase = this.isCurrentUserHasCase(userId);
        if (isCurrentUserHasCase) {
            log.info("innersso sync,dimission user has case,userUid:{}", userUid);
            return;
        }
        // 离职
        userRepository.dimissionUser(innerssoConfigDTO, plcUser, staffInfo, updateDept);
        // 坐席号处理：移除亿讯、度言
        userAgentRepository.deleteAllAgentRecord(userId);
        // 移除云手机账号
        plcCloudMobileAccountRepository.removePlcCloudMobileAccount(plcUser.getUserName(), Constants.SYSTEM_JOB);
        // 删除工作手机配置
        this.deleteMobileAccount(plcUser.getUserName());
        log.info("innersso sync,dimisson user suc,userId:{}", userId);
    }

    /**
     * 校验并获取userId
     *
     * @param staffInfo 员工
     * @return Long
     */
    private Long checkAndGetUserId(StaffInfo staffInfo) {
        // 校验工号
        String employeeNo = staffInfo.getEmployeeNo();
        if (StringUtils.isBlank(employeeNo)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_USER_EMPLOYEE_ERROR);
        }
        // 根据工号查询用户
        List<PlcUser> byEmployeeNumberList = userRepository.findByEmployeeNumber(employeeNo);
        if (CollectionUtils.isEmpty(byEmployeeNumberList)) {
            log.debug("innersso sync,update user fail,employeeNo:{}", employeeNo);
            // 用户不存在,走新增用户
            return null;
        }
        // 异常用户: 同一个工号存在多个用户
        if (byEmployeeNumberList.size() > 1) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_EMPLOYEE_NUMBER_MULTIPLE_ERROR);
        }
        PlcUser plcUser = byEmployeeNumberList.get(0);
        // 校验用户名是否一致
        if (!plcUser.getUserName().equals(staffInfo.getUsername())) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_USER_NAME_NOT_EQUAL_ERROR);
        }
        return plcUser.getId();
    }

    /**
     * 当前用户名下是否还有案件
     *
     * @param userId 用户Id
     * @return boolean true 是 false 否
     */
    private boolean isCurrentUserHasCase(Long userId) {
        // 主催
        PlcCaseInfoRecordExample example = new PlcCaseInfoRecordExample();
        PlcCaseInfoRecordExample.Criteria criteria = example.createCriteria();
        criteria.andCurrentCollectorIdEqualTo(userId);
        // 协催
        PlcCaseInfoRecordExample.Criteria criteria2 = example.createCriteria();
        criteria2.andAssistCollectorIdEqualTo(userId);
        example.or(criteria);
        example.or(criteria2);
        int currentCount = plcCaseInfoRecordExtMapper.countByExample(example);
        return currentCount > 0;
    }

    /**
     * 判断部门路径Id是否包含需要同步的部门Id
     *
     * @param pathId                部门路径Id
     * @param syncInnerssoDeptIdSet 需要同步的部门Id
     * @return boolean ：true-包含，false-不包含
     */
    private boolean containsSyncInnerssoDeptId(String pathId, Set<String> syncInnerssoDeptIdSet) {
        return syncInnerssoDeptIdSet.stream().anyMatch(pathId::contains);
    }

    /**
     * 逻辑删除老的北森同步数据
     *
     * @param userUid userUid
     * @return int
     */
    private int deleteOldPlcInnerssoUser(String userUid) {
        // 条件
        PlcInnerssoUserExample plcInnerssoUserExample = new PlcInnerssoUserExample();
        plcInnerssoUserExample.createCriteria().andUserUidEqualTo(userUid)
                .andIsDeletedEqualTo(CommonFlag.NO.getCodeIntValue().byteValue());
        // 更新数据
        PlcInnerssoUser newPlcInnerssoUser = new PlcInnerssoUser();
        newPlcInnerssoUser.setIsDeleted(CommonFlag.YES.getCodeIntValue().byteValue());
        return plcInnerssoUserExtMapper.updateByExampleSelective(newPlcInnerssoUser, plcInnerssoUserExample);
    }

    /**
     * 保存北森信息
     *
     * @param staffInfo staffInfo
     */
    private void insertInnerssoUser(StaffInfo staffInfo) {
        PlcInnerssoUser plcInnerssoUser = innerssoUserConverter.toPlcInnerssoUser(staffInfo);
        // 用户状态
        Integer active = staffInfo.getActive();
        if (active != null) {
            plcInnerssoUser.setActive(active.byteValue());
        }
        // 同步时间
        Date now = new Date();
        plcInnerssoUser.setSyncDate(now);
        // 默认未删除
        plcInnerssoUser.setIsDeleted(CommonFlag.NO.getCodeIntValue().byteValue());
        // 默认操作人
        plcInnerssoUser.setOperatorId(0L);
        plcInnerssoUser.setOperatorRealName(Constants.SYSTEM_JOB);
        plcInnerssoUserExtMapper.insertSelective(plcInnerssoUser);
    }

    /**
     * 预约权限关闭处理
     *
     * @param staffInfo staffInfo
     */
    private void dealPermissionClosing(InnerssoConfigDTO innerssoConfigDTO, StaffInfo staffInfo) {
        String userUid = staffInfo.getUserId();
        // 查询用户
        Long userId = plcUserMapper.findUserIdByUserUid(userUid);
        // 查询用户权限关闭时间
        if (!this.isPermissionClosingDateExpire(userId)) {
            log.debug("innersso sync,permissionClosingDate not expire,userId:{}", userId);
            return;
        }
        // 离职:预约权限到期
        log.info("innersso sync,permissionClosingDate expire,userId:{}", userId);
        this.dimissionUser(innerssoConfigDTO, staffInfo, false);
    }

    /**
     * 判断用户是否到预约的权限关闭时间
     *
     * @param userId 用户Id
     * @return boolean true 是 false 否
     */
    private boolean isPermissionClosingDateExpire(Long userId) {
        // 查询用户权限关闭时间
        PlcUserField plcUserField = userFieldRepository.findByUserIdAndFieldCode(userId, UserFieldCode.permissionClosingDate.name());
        if (plcUserField == null) {
            return false;
        }
        // 获取权限关闭时间
        String permissionClosingDateStr = plcUserField.getFieldValue();
        if (StringUtils.isBlank(permissionClosingDateStr)) {
            return false;
        }
        Date permissionClosingDate = DateUtils.parseDateTime(permissionClosingDateStr, DateUtils.YMD3);
        if (permissionClosingDate == null) {
            return false;
        }
        Date currentDay = DateUtils.currentDay();
        // 是否到期
        return !permissionClosingDate.after(currentDay);
    }

    /**
     * 发送系统消息
     *
     * @param innerssoConfigDTO   北森员工信息同步配置
     * @param userInnerssoContext 上下文
     */
    private void sendSysMessage(InnerssoConfigDTO innerssoConfigDTO, UserInnerssoContext userInnerssoContext) {
        // 发送通知
        List<Long> msgNoticeRoleIds = innerssoConfigDTO.getMsgNoticeRoleIds();
        if (CollectionUtils.isEmpty(msgNoticeRoleIds)) {
            log.info("innersso sync,no user to send notice,msgNoticeRoleIds:{}", msgNoticeRoleIds);
            return;
        }
        // 查询需要通知的用户Id
        List<Long> noticeUserIdList = plcUserRoleExtMapper.selectUserIdByRoleIdList(msgNoticeRoleIds);
        if (CollectionUtils.isEmpty(noticeUserIdList)) {
            log.info("innersso sync,no user to send notice,msgNoticeRoleIds:{}", msgNoticeRoleIds);
            return;
        }
        // 组装消息
        String businessType = innerssoConfigDTO.getBusinessType();
        String businessTypeDesc = BusinessType.getDescByCode(businessType);
        // 发送新入职消息
        int entryNum = userInnerssoContext.getEntryNum().intValue();
        if (entryNum > 0) {
            PlcMsgNotice entryNotice = this.assembleEntryNotice(businessTypeDesc, entryNum);
            // 发送消息
            this.sendSystemMessage(noticeUserIdList, entryNotice);
            log.info("innersso sync,send entry notice suc,noticeUserIdList:{}", noticeUserIdList);
        }
        // 发送离职消息
        int dimissionNum = userInnerssoContext.getDimissionNum().intValue();
        if (dimissionNum > 0) {
            PlcMsgNotice dimissionNotice = this.assembleDimissionNotice(businessTypeDesc, dimissionNum);
            // 发送消息
            this.sendSystemMessage(noticeUserIdList, dimissionNotice);
            log.info("innersso sync,send dimission notice suc,noticeUserIdList:{}", noticeUserIdList);
        }
    }

    /**
     * 发送消息
     *
     * @param userIdList         userId
     * @param publicPlcMsgNotice publicPlcMsgNotice
     */
    private void sendSystemMessage(List<Long> userIdList, PlcMsgNotice publicPlcMsgNotice) {
        // 消息
        List<PlcMsgNotice> plcMsgNoticeList = userIdList.stream().map(userId -> {
            // 拷贝消息
            PlcMsgNotice privatePlcMsgNotice = msgNoticeConverter.toMsgNotice(publicPlcMsgNotice);
            privatePlcMsgNotice.setUserId(userId);
            return privatePlcMsgNotice;
        }).collect(Collectors.toList());
        // 分组插入
        Lists.partition(plcMsgNoticeList, configs.getAresJobSqlBatchSize())
                .forEach(item -> plcMsgNoticeExtMapper.batchInsertSimple(item));
        // 消息推送任务
        List<PlcMsgNoticePush> plcMsgNoticePushList = plcMsgNoticeList.stream().map(plcMsgNotice -> {
            PlcMsgNoticePush plcMsgNoticePush = msgNoticeConverter.toPlcMsgNoticePush(plcMsgNotice);
            // 默认
            plcMsgNoticePush.setCaseNumber(Constants.DEFAULT_CASE_NUMBER);
            plcMsgNoticePush.setPushStatus(PushStatus.NOT_PUSHED.name());
            return plcMsgNoticePush;
        }).collect(Collectors.toList());
        // 分组插入
        Lists.partition(plcMsgNoticePushList, configs.getAresJobSqlBatchSize())
                .forEach(item -> plcMsgNoticePushExtMapper.batchInsertSimple(item));
    }

    /**
     * 组装在职消息
     *
     * @param businessTypeDesc 业务类型
     * @param humanTotal       总人数
     * @return PlcMsgNotice
     */
    private PlcMsgNotice assembleEntryNotice(String businessTypeDesc, Integer humanTotal) {
        Date now = new Date();
        PlcMsgNotice plcMsgNotice = new PlcMsgNotice();
        plcMsgNotice.setNoticeType(MsgNoticeType.BUSINESS.name());
        plcMsgNotice.setMsgType(NoticeMsgType.STAFF_ENTRY.name());
        plcMsgNotice.setMsgName(NoticeMsgName.STAFF_ENTRY.name());
        plcMsgNotice.setMsgContent(businessTypeDesc + "新员工入职,请尽快确认信息。入职人数:" + humanTotal + "。请跟进!");
        plcMsgNotice.setMsgStatus(NoticeMsgStatus.UNREAD.name());
        plcMsgNotice.setNoticeTime(now);
        plcMsgNotice.setIsDelete(CommonFlag.NO.getCodeIntValue());
        return plcMsgNotice;
    }

    /**
     * 组装离职消息
     *
     * @param businessTypeDesc 业务类型
     * @param humanTotal       总人数
     * @return PlcMsgNotice
     */
    private PlcMsgNotice assembleDimissionNotice(String businessTypeDesc, Integer humanTotal) {
        Date now = new Date();
        PlcMsgNotice plcMsgNotice = new PlcMsgNotice();
        plcMsgNotice.setNoticeType(MsgNoticeType.BUSINESS.name());
        plcMsgNotice.setMsgType(NoticeMsgType.STAFF_LEAVE.name());
        plcMsgNotice.setMsgName(NoticeMsgName.STAFF_LEAVE.name());
        plcMsgNotice.setMsgContent(businessTypeDesc + "员工离职,请尽快确认信息。离职人数:" + humanTotal + "。请跟进!");
        plcMsgNotice.setMsgStatus(NoticeMsgStatus.UNREAD.name());
        plcMsgNotice.setNoticeTime(now);
        plcMsgNotice.setIsDelete(CommonFlag.NO.getCodeIntValue());
        return plcMsgNotice;
    }

    /**
     * 删除工作手机配置
     * 通过 Feign 调用 Ares 服务删除离职员工的工作手机配置
     * 若删除失败，仅记录警告日志，不中断离职流程
     *
     * @param userName 员工用户名
     */
    private void deleteMobileAccount(String userName) {
        try {
            UserModel systemUser = new UserModel();
            systemUser.setUserName(Constants.SYSTEM_JOB);
            mobileAccountRepository.deleteMobileAccountsByUserName(userName, systemUser);
            log.info("innersso sync,delete mobile account suc,userName:{}", userName);
        } catch (Exception e) {
            log.warn("innersso sync,delete mobile account fail,userName:{}", userName, e);
        }
    }
}
