package cn.fintecher.fplms.service.utils;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.afterturn.easypoi.handler.inter.IExcelVerifyHandler;
import cn.caijiajia.collectionbase.enums.LoginWay;
import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.entity.managentment.UserField;
import cn.fintecher.fplms.service.model.UserExcelModel;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.UserFieldRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.resource.CaseInfoRecordResource;
import cn.fintecher.fplms.service.service.ConstantConfigService;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

@Log4j2
@Component
public class UserExcelVerifyHandlerCover implements IExcelVerifyHandler<UserExcelModel> {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private CaseInfoRecordResource caseInfoRecordResource;

    @Autowired
    private ConstantConfigService constantConfigService;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserFieldRepository userFieldRepository;

    public static final ThreadLocal<List<UserExcelModel>> threadLocal = new ThreadLocal<>();

    @Override
    public ExcelVerifyHandlerResult verifyHandler(UserExcelModel userExcelModel) {
        StringJoiner joiner = new StringJoiner(",");
        User user = null;
        Role role = null;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
        boolean notNull = true;
        String reg="^[a-zA-Z0-9]{0,10000}$";
        List<User> userList = this.getUserList(userExcelModel);
        if(StringUtils.isNotEmpty(userExcelModel.getUserName())){
            if(userExcelModel.getUserName().length()>40){
                joiner.add("【用户名】长度超出限制");
                notNull=false;
            }else if(!userExcelModel.getUserName().matches(reg)){
                joiner.add(" 【用户名】必须是数字或字母组成");
                notNull=false;
            }else {
                boolean notExistsByUserName = CollectionUtils.isEmpty(userList) ?
                        Boolean.TRUE : userList.stream().noneMatch(item -> item.getUserName().equals(userExcelModel.getUserName()));
                if (notExistsByUserName) {
                    joiner.add(" 【用户名】不存在");
                    notNull=false;
                }
            }
        }else{
            joiner.add(" 【用户名】未填写");
            notNull=false;
        }
        if(StringUtils.isNotEmpty(userExcelModel.getEmployeeNumber())){
            boolean notExistsByEmployeeNumber = CollectionUtils.isEmpty(userList) ?
                    Boolean.TRUE : userList.stream().noneMatch(item -> item.getEmployeeNumber().equals(userExcelModel.getEmployeeNumber()));
            if (notExistsByEmployeeNumber) {
                joiner.add(" 【工号】不存在");
                notNull=false;
            }
            if(userExcelModel.getEmployeeNumber().length()>40){
                joiner.add(" 【工号】长度超出限制，长度限制为40位以内当前为:"+userExcelModel.getEmployeeNumber().length()+"位");
                notNull=false;
            }
            if(!userExcelModel.getEmployeeNumber().matches(reg)){
                joiner.add(" 【工号】必须是数字或字母组成");
                notNull=false;
            }
        }else{
            joiner.add(" 【工号】未填写");
            notNull=false;
        }
        // 检查用户名、工号一致
        if (notNull) {
            user = userList.stream()
                    .filter(item -> item.getUserName().equals(userExcelModel.getUserName()) && item.getEmployeeNumber().equals(userExcelModel.getEmployeeNumber()))
                    .findFirst()
                    .orElse(null);
            if (user == null) {
                joiner.add(" 【用户名】【工号】不一致，请检查后重试");
                notNull = false;
            }
        }
        if (notNull) {
            boolean isDimission = user.getUserStatus() == ProfessionalStatus.ONTHEJOB && userExcelModel.getUserStatus() == ProfessionalStatus.DIMISSION;
            boolean isCaseClose = user.getCaseSwitch() == SwitchState.CLOSE && userExcelModel.getCaseSwitch() == SwitchState.CLOSE;
            if (isDimission || isCaseClose) {
                boolean isExistCaseInfo = caseInfoRecordResource.existCaseInfoByUserId(user.getId());
                if (isDimission && isExistCaseInfo) {
                    joiner.add("该用户存在案件，请处理完成案件再离职");
                }
                if (isCaseClose && isExistCaseInfo) {
                    joiner.add("该用户存在案件，请处理完成案件再关闭分案");
                }
            }
            if(joiner.length() == 0){
                userExcelModel.setId(user.getId());
            }
            //覆盖情况下：为了省事，某些必填字段 不填就是不变：需要自动填充/填null就表示清除该字段
            if(StringUtils.isNotEmpty(userExcelModel.getDeptName())){
                if("null".equals(userExcelModel.getDeptName())){
                    joiner.add(" 【组织机构】不可清空");
                }else {
                    Long deptId = departmentRepository.queryDeptIdByDeptName(userExcelModel.getDeptName());
                    if (null == deptId) {
                        joiner.add(" 【组织机构】不存在");
                    } else {
                        userExcelModel.setDeptId(deptId);
                    }
                }
            }else{
                userExcelModel.setDeptName(user.getDepartment().getDeptName());
                userExcelModel.setDeptId(user.getDepartment().getId());
            }

            if(StringUtils.isNotEmpty(userExcelModel.getRealName())){
                if(userExcelModel.getRealName().length()>40){
                    joiner.add(" 【姓名】长度超出限制");
                }
            } else {
                userExcelModel.setRealName(user.getRealName());
            }


            if(ObjectUtil.isEmpty(userExcelModel.getUserStatus())){
                userExcelModel.setUserStatus(user.getUserStatus());
            }


            if(ObjectUtil.isEmpty(userExcelModel.getCaseSwitch())){
                userExcelModel.setCaseSwitch(user.getCaseSwitch());
            }

            if(ObjectUtil.isEmpty(userExcelModel.getCallAssistTypeStr())){
                userExcelModel.setCallAssistType(user.getCallAssistType());
            }else{
                userExcelModel.setCallAssistType(CallAssistType.valueOf(userExcelModel.getCallAssistTypeStr().replace("-","_")));
            }

            if(StringUtils.isEmpty(userExcelModel.getProportion())){
                userExcelModel.setProportion(user.getProportion().toString());
            }else {
                if("null".equals(userExcelModel.getProportion())){
                    joiner.add("【分案系数】不可清空");
                }else {
                    if(!CheckVerifyUtils.checkDECIMALS(userExcelModel.getProportion())){
                        joiner.add("【分案系数】格式错误");
                    }
                }
            }

            if(StringUtils.isNotEmpty(userExcelModel.getUserType())){
                if("null".equals(userExcelModel.getUserType())){
                    userExcelModel.setUserType("");
                }else {
                    constantConfigExists(userExcelModel, "setUserType", "personnelType", userExcelModel.getUserType(), "【人员类型】格式错误", joiner);
                }
            }else {
                userExcelModel.setUserType(user.getUserType());
            }

            if(StringUtils.isNotEmpty(userExcelModel.getJobMarket())){
                if("null".equals(userExcelModel.getJobMarket())){
                    userExcelModel.setJobMarket("");
                }else {
                    constantConfigExists(userExcelModel, "setJobMarket", "workplace", userExcelModel.getJobMarket(), "【工作城市】格式错误", joiner);
                }

            }else {
                userExcelModel.setJobMarket(user.getJobMarket());
            }

            if(StringUtils.isEmpty(userExcelModel.getIsAdmin())){
                userExcelModel.setIsAdmin(user.getIsAdmin().toString());
            }else {
                if("null".equals(userExcelModel.getIsAdmin())){
                    joiner.add(" 【是否管理员】不可清空");
                }
            }

            if(ObjectUtil.isNotEmpty(userExcelModel.getPhone())){
                if("null".equals(userExcelModel.getPhone())){
                    userExcelModel.setPhone("");
                }else {
                    if(!CheckVerifyUtils.isChinaPhoneLegal(userExcelModel.getPhone())){
                        joiner.add(" 【手机号码】格式错误");
                    }
                }
            }else {
                userExcelModel.setPhone(user.getPhone());
            }
            if(ObjectUtil.isNotEmpty(userExcelModel.getUserEmail())){
                if("null".equals(userExcelModel.getUserEmail())){
                    userExcelModel.setUserEmail("");
                }else {
                    if(!CheckVerifyUtils.checkEmail(userExcelModel.getUserEmail())){
                        joiner.add(" 【邮箱】格式错误");
                    }
                }
            }else {
                userExcelModel.setUserEmail(user.getUserEmail());
            }

            if(ObjectUtil.isNotEmpty(userExcelModel.getEntryTime())){
                if("null".equals(userExcelModel.getEntryTime())){
                    joiner.add(" 【入职时间】不可清空");
                }else {
                    checkDate(userExcelModel.getEntryTime(), dateFormat, "【入职时间】格式错误", joiner);
                }
            }else{
                userExcelModel.setEntryTime(dateFormat.format(user.getEntryTime()));
            }

            if(StringUtils.isNotEmpty(userExcelModel.getRoleName())){
                String[] roleNames = userExcelModel.getRoleName().split("、");
                Set<Role> roles = new HashSet<>();
                if(!"null".equals(userExcelModel.getRoleName())){
                    for(int i=0;i<roleNames.length;i++){
                        role = roleRepository.findByRoleName(roleNames[i]);
                        if(ObjectUtil.isEmpty(role)){
                            joiner.add("第"+(i+1)+" 个【角色】不存在");
                        }else {
                            roles.add(role);
                        }
                    }
                }
                userExcelModel.setRoles(roles);//
            }else {//不填
                Optional.ofNullable(user).ifPresent(item -> userExcelModel.setRoles(item.getRoles()));
            }

            if(StringUtils.isNotEmpty(userExcelModel.getDept())){
                if("null".equals(userExcelModel.getDept())){
                    userExcelModel.setDept("");
                }else {
                    constantConfigExists(userExcelModel, "setDept", "dept", userExcelModel.getDept(), "【部门】格式错误", joiner);
                }
            }else {
                userExcelModel.setDept(user.getDept());
            }

            List<UserField> fields = userFieldRepository.findByUserId(user.getId());

            if(StringUtils.isNotEmpty(userExcelModel.getModule())){
                if("null".equals(userExcelModel.getModule())){
                    userExcelModel.setModule("");
                }else {
                    constantConfigExists(userExcelModel, "setModule", "module", userExcelModel.getModule(), "【模块】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("module".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setModule(userField.getFieldValue());
                            }
                        }
                    }
                }
            }

            if(StringUtils.isNotEmpty(userExcelModel.getAssessmentType())){
                if("null".equals(userExcelModel.getAssessmentType())){
                    userExcelModel.setAssessmentType("");
                }else {
                    constantConfigExists(userExcelModel, "setAssessmentType", "assessmentType", userExcelModel.getAssessmentType(), "【考核方式】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("assessmentType".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setAssessmentType(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getSpecialHoliday())){
                if("null".equals(userExcelModel.getSpecialHoliday())){
                    userExcelModel.setSpecialHoliday("");
                }else {
                    constantConfigExists(userExcelModel, "setSpecialHoliday", "specialHoliday", userExcelModel.getSpecialHoliday(), "【特殊假勤】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("specialHoliday".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setSpecialHoliday(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getRecruitmentChannel())){
                if("null".equals(userExcelModel.getRecruitmentChannel())){
                    userExcelModel.setRecruitmentChannel("");
                }else {
                    constantConfigExists(userExcelModel, "setRecruitmentChannel", "recruitmentChannel", userExcelModel.getRecruitmentChannel(), "【招聘渠道】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("recruitmentChannel".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setRecruitmentChannel(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getFirstEntry())){
                if("null".equals(userExcelModel.getFirstEntry())){
                    userExcelModel.setFirstEntry("");
                }else {
                    checkDate(userExcelModel.getFirstEntry(), dateFormat, "【首次入组时间】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("firstEntry".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setFirstEntry(userField.getFieldValue());
                            }
                        }
                    }
                }
            }

            if(StringUtils.isNotEmpty(userExcelModel.getPermissionClosingDate())){
                if("null".equals(userExcelModel.getPermissionClosingDate())){
                    userExcelModel.setPermissionClosingDate("");
                }else {
                    checkDate(userExcelModel.getPermissionClosingDate(), dateFormat, "【权限关闭日期】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("permissionClosingDate".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setPermissionClosingDate(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getPredictDepartureDate())){
                if("null".equals(userExcelModel.getPredictDepartureDate())){
                    userExcelModel.setPredictDepartureDate("");
                }else {
                    checkDate(userExcelModel.getPredictDepartureDate(), dateFormat, "【预计离职日期】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("predictDepartureDate".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setPredictDepartureDate(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getDepartureClassification())){
                if("null".equals(userExcelModel.getDepartureClassification())){//离职分类 清空 ，两个都清空
                    userExcelModel.setDepartureClassification("");
                    if("null".equals(userExcelModel.getDepartureType())){
                        userExcelModel.setDepartureType("");
                    }else {
                        joiner.add(" 【离职类型】需要设值为null");
                    }
                }else {
                    if(!StringUtils.equalsAny(userExcelModel.getDepartureClassification(), "主动离职", "被动离职")){
                        joiner.add("【离职分类】格式错误");
                    }else {//离职分类 有值且格式正确
                        constantConfigExists(userExcelModel, "setDepartureClassification", "departureClassification", userExcelModel.getDepartureClassification(), "【离职分类】格式错误", joiner);
                        if(StringUtils.isNotEmpty(userExcelModel.getDepartureType())){//离职类型有值
                            if("null".equals(userExcelModel.getDepartureType())){
                                userExcelModel.setDepartureType("");//离职类型可以清空
                            }else {//离职类型重新赋值
                                constantConfigExists(userExcelModel, "setDepartureType", userExcelModel.getDepartureClassification(), userExcelModel.getDepartureType(), "【离职类型】格式错误", joiner);
                            }
                        }else {//离职类型 不填，保持原来的值
                            for(UserField userField:fields){//获取原来的值
                                if("departureType".equals(userField.getFieldCode())){
                                    if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                        userExcelModel.setDepartureType(userField.getFieldValue());
                                    }
                                }
                            }
                        }
                    }
                }
            }else {//不填:离职分类、离职类型可以填
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("departureClassification".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setDepartureClassification(userField.getFieldValue());
                            }
                        }
                    }
                }
                if(StringUtils.isNotEmpty(userExcelModel.getDepartureType())){//离职类型有值校验,null清空
                    if("null".equals(userExcelModel.getDepartureType())){
                        userExcelModel.setDepartureType("");
                    }else {
                        constantConfigExists(userExcelModel, "setDepartureType", userExcelModel.getDepartureClassification(), userExcelModel.getDepartureType(), "【离职类型】格式错误", joiner);
                    }
                }else {//离职类型没有值：保持原样
                    for(UserField userField:fields){
                        if("departureType".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setDepartureType(userField.getFieldValue());
                            }
                        }
                    }
                }
            }

            if(ObjectUtil.isEmpty(userExcelModel.getSuperior())){
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("superior".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setSuperior(userField.getFieldValue());
                            }
                        }
                    }
                }
            }else {
                if("null".equals(userExcelModel.getSuperior())){
                    userExcelModel.setSuperior("");
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getWorkingCycle())){
                if("null".equals(userExcelModel.getWorkingCycle())){
                    userExcelModel.setWorkingCycle("");
                }else {
                    constantConfigExists(userExcelModel, "setWorkingCycle", "workingCycle", userExcelModel.getWorkingCycle(), "【在职周期】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("workingCycle".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setWorkingCycle(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getPdpFirstDisposition())){
                if("null".equals(userExcelModel.getPdpFirstDisposition())){
                    userExcelModel.setPdpFirstDisposition("");
                }else {
                    checkLength(userExcelModel.getPdpFirstDisposition(), 50, "【PDP测评第一性格】格式错误", joiner);
                }

            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("pdpFirstDisposition".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setPdpFirstDisposition(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getPdpSecondDisposition())){
                if("null".equals(userExcelModel.getPdpSecondDisposition())){
                    userExcelModel.setPdpSecondDisposition("");
                }else {
                    checkLength(userExcelModel.getPdpSecondDisposition(), 50, "【PDP测评第二性格】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("pdpSecondDisposition".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setPdpSecondDisposition(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getPdpEfficiency())){
                if("null".equals(userExcelModel.getPdpEfficiency())){
                    userExcelModel.setPdpEfficiency("");
                }else {
                    checkLength(userExcelModel.getPdpEfficiency(), 50, "【PDP测评效率】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("pdpEfficiency".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setPdpEfficiency(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getCollectionStartDate())){
                if("null".equals(userExcelModel.getCollectionStartDate())){
                    userExcelModel.setCollectionStartDate("");
                }else {
                    checkDate(userExcelModel.getCollectionStartDate(), dateFormat, "【从事催收起始日期】格式错误", joiner);
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("collectionStartDate".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setCollectionStartDate(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getM1Experience())){
                if("null".equals(userExcelModel.getM1Experience())){
                    userExcelModel.setM1Experience("");
                }else {
                    if(!StringUtils.equalsAny(userExcelModel.getM1Experience(), "是", "否")){
                        joiner.add("【是否有M1经验】格式错误");
                    }
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("m1Experience".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setM1Experience(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(StringUtils.isNotEmpty(userExcelModel.getM2Experience())){
                if("null".equals(userExcelModel.getM2Experience())){
                    userExcelModel.setM2Experience("");
                }else {
                    if(!StringUtils.equalsAny(userExcelModel.getM2Experience(),  "是", "否")){
                        joiner.add("【是否有M2+经验】格式错误");
                    }
                }
            }else {
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("m2Experience".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setM2Experience(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(ObjectUtil.isEmpty(userExcelModel.getDepartureReason())){
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("departureReason".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setDepartureReason(userField.getFieldValue());
                            }
                        }
                    }
                }
            }
            if(ObjectUtil.isEmpty(userExcelModel.getWorkingTime())){
                if(ObjectUtil.isNotEmpty(fields)){
                    for(UserField userField:fields){
                        if("workingTime".equals(userField.getFieldCode())){
                            if(ObjectUtil.isNotEmpty(userField.getFieldValue())){
                                userExcelModel.setWorkingTime(userField.getFieldValue());
                            }
                        }
                    }
                }
            }

            if(StringUtils.isNotEmpty(userExcelModel.getJobLabel())){
                if("null".equals(userExcelModel.getJobLabel())){
                    userExcelModel.setJobLabel(user.getJobLabel());
                }else {
                    constantConfigExists(userExcelModel, "setJobLabel", "jlb", userExcelModel.getJobLabel(), "【作业标签】格式错误", joiner);
                }
            }else {
                userExcelModel.setJobLabel(user.getJobLabel());
            }

        }
        // 登录方式
        String loginWayDesc = userExcelModel.getLoginWay();
        if (StringUtils.isNotBlank(loginWayDesc)) {
            LoginWay loginWay = LoginWay.findByDesc(loginWayDesc);
            if (loginWay != null) {
                userExcelModel.setLoginWay(loginWay.getCode());
            }
        }
        List<UserExcelModel> threadLocalVal = threadLocal.get();
        if (threadLocalVal == null) {
            threadLocalVal = new ArrayList<>();
        }
        threadLocalVal.forEach(e -> {
            if(StringUtils.isNotEmpty(userExcelModel.getUserName())&&StringUtils.isNotEmpty(userExcelModel.getEmployeeNumber())) {
                if (null!=e.getUserName()&&e.getUserName().equals(userExcelModel.getUserName())) {
                    int lineNumber = e.getRowNum() + 1;
                    joiner.add("数据【用户名】:" + e.getUserName() + "与第" + lineNumber + "行重复");
                }
                if (null!=e.getEmployeeNumber()&&e.getEmployeeNumber().equals(userExcelModel.getEmployeeNumber())) {
                    int lineNumber = e.getRowNum() + 1;
                    joiner.add("数据【工号】:" + e.getEmployeeNumber() + "与第" + lineNumber + "行重复");
                }
            }
        });
        // 添加本行数据对象到ThreadLocal中
        threadLocalVal.add(userExcelModel);
        threadLocal.set(threadLocalVal);
        if (joiner.length() > 0 ){
            return new ExcelVerifyHandlerResult(false, joiner.toString());
        }
        return new ExcelVerifyHandlerResult(true);
    }

    /**
     * 根据输入查询
     *
     * @param userExcelModel userExcelModel
     * @return List<User>
     */
    private List<User> getUserList(UserExcelModel userExcelModel) {
        boolean isUserNameBlank = StringUtils.isBlank(userExcelModel.getUserName());
        boolean isEmployeeNumberBlank = StringUtils.isBlank(userExcelModel.getEmployeeNumber());
        if (isUserNameBlank && isEmployeeNumberBlank) {
            return null;
        }
        if (!isUserNameBlank && !isEmployeeNumberBlank) {
            return userRepository.queryByEmployeeNumberOrUserName(userExcelModel.getEmployeeNumber(),
                    userExcelModel.getUserName());
        }
        if (!isUserNameBlank) {
            return userRepository.queryByUserName(userExcelModel.getUserName());
        }
        return userRepository.queryByEmployeeNumber(userExcelModel.getEmployeeNumber());
    }

    private void constantConfigExists(UserExcelModel userExcelModel, String method, String parentParamCode, String paramName, String error, StringJoiner joiner){
        String paramCode = constantConfigService.getConstantConfigFromCache(parentParamCode, paramName);
        if (StringUtils.isBlank(paramCode)) {
            joiner.add(error);
            return;
        }
        try {
            UserExcelModel.class.getDeclaredMethod(method, String.class).invoke(userExcelModel, paramCode);
        } catch (Exception e) {
            joiner.add(error);
            log.error("导入失败，field：{}, value:{}", method, paramCode, e);
        }
    }

    private boolean dateFormat(SimpleDateFormat dateFormat, String data){
        try {
            Date parse = dateFormat.parse(data);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void checkLength(String str, Integer liegtn, String error, StringJoiner joiner){
        if(str.length() > liegtn){
            joiner.add(error);
        }
    }

    private void checkDate(String date,SimpleDateFormat dateFormat, String error, StringJoiner joiner){
        if(!dateFormat(dateFormat, date)){
            joiner.add(error);
        }

    }

}
