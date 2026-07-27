package cn.fintecher.fplms.service.utils;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.afterturn.easypoi.handler.inter.IExcelVerifyHandler;
import cn.caijiajia.collectionbase.enums.LoginWay;
import cn.fintecher.fplms.common.enums.CallAssistType;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.service.model.UserExcelModel;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.RoleRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.service.ConstantConfigService;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

@Log4j2
@Component
public class UserExcelVerifyHandler implements IExcelVerifyHandler<UserExcelModel> {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private ConstantConfigService constantConfigService;

    @Autowired
    private RoleRepository roleRepository;

    public static final ThreadLocal<List<UserExcelModel>> threadLocal = new ThreadLocal<>();

    @Override
    public ExcelVerifyHandlerResult verifyHandler(UserExcelModel userExcelModel) {
        StringJoiner joiner = new StringJoiner("，");
        Role role = null;
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd");
        String reg="^[a-zA-Z0-9]{0,10000}$";
        if(StringUtils.isNotEmpty(userExcelModel.getRoleName())){
            String[] roleNames = userExcelModel.getRoleName().split("、");
            Set<Role> roles = new HashSet<>();
            for(int i=0;i<roleNames.length;i++){
                role = roleRepository.findByRoleName(roleNames[i]);
                if(ObjectUtil.isEmpty(role)){
                    joiner.add("第"+(i+1)+" 个【角色】不存在");
                }else {
                    roles.add(role);
                }
            }
            userExcelModel.setRoles(roles);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getDeptName())){
            if("null".equals(userExcelModel.getDeptName())){
                joiner.add(" 【组织机构】格式错误");
            }else {
                Long deptId = departmentRepository.queryDeptIdByDeptName(userExcelModel.getDeptName());
                if (null == deptId) {
                    joiner.add(" 【组织机构】不存在");
                } else {
                    userExcelModel.setDeptId(deptId);
                }
            }
        }else{
            joiner.add(" 【组织机构】未填写");
        }
        if(StringUtils.isNotEmpty(userExcelModel.getUserName())){
            if("null".equals(userExcelModel.getUserName())){
                joiner.add(" 【用户名】格式错误");
            }else if(!userExcelModel.getUserName().matches(reg)){
                joiner.add(" 【用户名】必须是数字或字母组成");
            }else if(userExcelModel.getUserName().length()>40){
                joiner.add("【用户名】长度超出限制");
            } else {
                boolean existsByUserName = userRepository.existsByUserName(userExcelModel.getUserName());
                if (existsByUserName) {
                    joiner.add(" 【用户名】存在");
                }
            }
        }else{
            joiner.add(" 【用户名】未填写");
        }

        if(StringUtils.isNotEmpty(userExcelModel.getRealName())){
            if("null".equals(userExcelModel.getRealName())){
                joiner.add("【姓名】格式错误");
            }else if(userExcelModel.getRealName().length()>40){
                joiner.add("【姓名】长度超出限制");
            }
        } else {
            joiner.add(" 【姓名】未填写");
        }
        if(StringUtils.isNotEmpty(userExcelModel.getEmployeeNumber())){
            if("null".equals(userExcelModel.getEmployeeNumber())){
                joiner.add(" 【工号】格式错误");
            }else {
                boolean existsByEmployeeNumber = userRepository.existsByEmployeeNumber(userExcelModel.getEmployeeNumber());
                if (existsByEmployeeNumber) {
                    joiner.add(" 【工号】存在");
                }
                if(userExcelModel.getEmployeeNumber().length()>40){
                    joiner.add(" 【工号】长度超出限制，长度限制为10位以内当前为:"+userExcelModel.getEmployeeNumber().length()+"位");
                }
                if(!userExcelModel.getEmployeeNumber().matches(reg)){
                    joiner.add(" 【工号】必须是数字或字母组成");
                }
            }
        }else{
            joiner.add(" 【工号】未填写");
        }
        if(null!=userExcelModel.getPhone()&&!CheckVerifyUtils.isChinaPhoneLegal(userExcelModel.getPhone())){//null isChinaPhoneLegal 过不了
            joiner.add(" 【手机号码】格式错误");
        }
        if (null!=userExcelModel.getUserEmail()&&!CheckVerifyUtils.checkEmail(userExcelModel.getUserEmail())){//null checkEmail 过不了
            joiner.add(" 【邮箱】格式错误");
        }

        if(StringUtils.isEmpty(userExcelModel.getIsAdmin())){
            joiner.add(" 【是否管理員】未填写");
        }else {
            if("null".equals(userExcelModel.getIsAdmin())){
                joiner.add(" 【是否管理員】格式错误");
            }
        }

        if(userExcelModel.getUserStatus() == null){
            joiner.add("【状态】未填写");
        }

        if(userExcelModel.getCaseSwitch() == null){
            joiner.add("【分案开关】未填写");
        }

        if(ObjectUtil.isNotEmpty(userExcelModel.getCallAssistTypeStr())){
            userExcelModel.setCallAssistType(CallAssistType.valueOf(userExcelModel.getCallAssistTypeStr().replace("-","_")));
        }else {
            joiner.add("【辅助类型】未填写");
        }

        if(StringUtils.isEmpty(userExcelModel.getProportion())){
            joiner.add("【分案系数】未填写");
        }else {
            if(!CheckVerifyUtils.checkDECIMALS(userExcelModel.getProportion())){
                joiner.add("【分案系数】格式错误");
            }
        }

        if(ObjectUtil.isNotEmpty(userExcelModel.getEntryTime())){
            checkDate(userExcelModel.getEntryTime(), dateFormat, "【入职时间】格式错误", joiner);
        }else {
            joiner.add("【入职时间】未填写");
        }

        if(StringUtils.isNotEmpty(userExcelModel.getJobMarket())){
            constantConfigExists(userExcelModel, "setJobMarket", "workplace", userExcelModel.getJobMarket(), "【工作城市】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getUserType())){
            constantConfigExists(userExcelModel, "setUserType", "personnelType", userExcelModel.getUserType(), "【人员类型】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getDept())){
            constantConfigExists(userExcelModel, "setDept", "dept", userExcelModel.getDept(), "【部门】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getModule())){
            constantConfigExists(userExcelModel, "setModule", "module", userExcelModel.getModule(), "【模块】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getAssessmentType())){
            constantConfigExists(userExcelModel, "setAssessmentType", "assessmentType", userExcelModel.getAssessmentType(), "【考核方式】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getSpecialHoliday())){
            constantConfigExists(userExcelModel, "setSpecialHoliday", "specialHoliday", userExcelModel.getSpecialHoliday(), "【特殊假勤】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getRecruitmentChannel())){
            constantConfigExists(userExcelModel, "setRecruitmentChannel", "recruitmentChannel", userExcelModel.getRecruitmentChannel(), "【招聘渠道】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getFirstEntry())){
            checkDate(userExcelModel.getFirstEntry(), dateFormat, "【首次入组时间】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getPermissionClosingDate())){
            checkDate(userExcelModel.getPermissionClosingDate(), dateFormat, "【权限关闭日期】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getPredictDepartureDate())){
            checkDate(userExcelModel.getPredictDepartureDate(), dateFormat, "【预计离职日期】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getDepartureClassification())){
            if(!StringUtils.equalsAny(userExcelModel.getDepartureClassification(), "主动离职", "被动离职")){
                joiner.add("【离职分类】格式错误");
            }else {
                if(StringUtils.isNotEmpty(userExcelModel.getDepartureType())){
                    constantConfigExists(userExcelModel, "setDepartureClassification", "departureClassification", userExcelModel.getDepartureClassification(), "【离职分类】格式错误", joiner);
                    constantConfigExists(userExcelModel, "setDepartureType", userExcelModel.getDepartureClassification(), userExcelModel.getDepartureType(), "【离职类型】格式错误", joiner);
                }else {
                    joiner.add("【离职类型】格式错误");
                }
            }
        }
        //汇报上级
        if(ObjectUtil.isNotEmpty(userExcelModel.getSuperior())){
            if("null".equals(userExcelModel.getSuperior())){
                joiner.add("【汇报上级】格式错误");
            }
        }

        //离职类型
        if(StringUtils.isNotEmpty(userExcelModel.getDepartureType())){
            if("null".equals(userExcelModel.getDepartureType())){
                joiner.add("【离职类型】格式错误");
            }
        }
        if(StringUtils.isNotEmpty(userExcelModel.getWorkingCycle())){
            constantConfigExists(userExcelModel, "setWorkingCycle", "workingCycle", userExcelModel.getWorkingCycle(), "【在职周期】格式错误", joiner);
        }

        if(StringUtils.isNotEmpty(userExcelModel.getPdpFirstDisposition())){
            if("null".equals(userExcelModel.getPdpFirstDisposition())){
                joiner.add("【PDP测评第一性格】格式错误");
            }else {
                checkLength(userExcelModel.getPdpFirstDisposition(), 50, "【PDP测评第一性格】格式错误", joiner);
            }

        }

        if(StringUtils.isNotEmpty(userExcelModel.getPdpSecondDisposition())){
            if("null".equals(userExcelModel.getPdpSecondDisposition())){
                joiner.add("【PDP测评第二性格】格式错误");
            }else {
                checkLength(userExcelModel.getPdpSecondDisposition(), 50, "【PDP测评第二性格】格式错误", joiner);
            }
        }

        if(StringUtils.isNotEmpty(userExcelModel.getPdpEfficiency())){
            if("null".equals(userExcelModel.getPdpEfficiency())){
                joiner.add("【PDP测评效率】格式错误");
            }else {
                checkLength(userExcelModel.getPdpEfficiency(), 50, "【PDP测评效率】格式错误", joiner);
            }
        }

        if(StringUtils.isNotEmpty(userExcelModel.getCollectionStartDate())){
            checkDate(userExcelModel.getCollectionStartDate(), dateFormat, "【从事催收起始日期】格式错误", joiner);
        }
        if(StringUtils.isNotEmpty(userExcelModel.getM1Experience())){
            if(!StringUtils.equalsAny(userExcelModel.getM1Experience(), "是", "否")){
                joiner.add("【是否有M1经验】格式错误");
            }
        }
        if(StringUtils.isNotEmpty(userExcelModel.getM2Experience())){
            if(!StringUtils.equalsAny(userExcelModel.getM2Experience(),  "是", "否")){
                joiner.add("【是否有M2+经验】格式错误");
            }
        }

        if(StringUtils.isNotEmpty(userExcelModel.getJobLabel())){
            if(!"null".equals(userExcelModel.getJobLabel())){
                constantConfigExists(userExcelModel, "setJobLabel", "jlb", userExcelModel.getJobLabel(), "【作业标签】格式错误", joiner);
            }
        }
        // 登录方式
        String loginWayDesc = userExcelModel.getLoginWay();
        if (StringUtils.isBlank(loginWayDesc)) {
            joiner.add("【登录方式】未填写");
        } else {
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
