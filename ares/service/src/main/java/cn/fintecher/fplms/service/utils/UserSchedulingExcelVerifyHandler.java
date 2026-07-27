package cn.fintecher.fplms.service.utils;

import cn.afterturn.easypoi.excel.entity.result.ExcelVerifyHandlerResult;
import cn.afterturn.easypoi.handler.inter.IExcelVerifyHandler;
import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.common.enums.SwitchState;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.service.model.UserExcelModel;
import cn.fintecher.fplms.service.model.UserSchedulingExcelModel;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.resource.CaseInfoRecordResource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.apache.commons.lang3.time.DateUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class UserSchedulingExcelVerifyHandler implements IExcelVerifyHandler<UserSchedulingExcelModel> {

    @Autowired
    private UserRepository userRepository;

    private final ThreadLocal<List<UserSchedulingExcelModel>> threadLocal = new ThreadLocal<>();


    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    @Override
    public ExcelVerifyHandlerResult verifyHandler(UserSchedulingExcelModel userExcelModel) {
        StringJoiner joiner = new StringJoiner(",");
        boolean notNull = true;
        if(StringUtils.isNotEmpty(userExcelModel.getUserName())){
            boolean existsByUserName = userRepository.existsByUserName(userExcelModel.getUserName());
            if (!existsByUserName) {
                joiner.add(" 【用户名】不存在");
            }
            Long status = userRepository.findstatusByUserName(userExcelModel.getUserName());
            if (status>0) {
                joiner.add(" 【用户名】该用户处于停职状态");
            }
        }else{
            joiner.add(" 【用户名】为空");
            notNull=false;
        }
        String schedulingDate = userExcelModel.getSchedulingDate();
        Date date = parseDate(schedulingDate);
        String format = sdf.format(new Date());
        Date parse =null;
        try {
             parse = sdf.parse(format);
        } catch (ParseException e) {
            joiner.add("【排班日期】不符合规范”");
        }
        if(StringUtils.isEmpty(schedulingDate)) {
            joiner.add(" 【排班日期】为空");
            notNull = false;
        }else if (date==null){
            joiner.add("【排班日期】不符合规范”");
        }else if(date.compareTo(parse)<0){
            joiner.add("排班日期必须大于等于当前日期");
            notNull=false;
        }
        if(StringUtils.isNotEmpty(userExcelModel.getPartScheduling())){
            if (judge(userExcelModel.getPartScheduling())) {
                joiner.add(" 【参与分案】不符合规范”");
            }
        }else{
            joiner.add(" 【参与分案】不符合规范”");
            notNull=false;
        }
        int count =0;
        if(StringUtils.isNotBlank(userExcelModel.getScheduling())){
            if(!"Y".equals(userExcelModel.getScheduling())) {
                joiner.add(" 【班】不符合规范");
            }else{
                count++;
            }
        }
        if(StringUtils.isNotBlank(userExcelModel.getSchedulingRest())){
            if(!"Y".equals(userExcelModel.getSchedulingRest())) {
                joiner.add(" 【休】不符合规范");
            }else{
                count++;
            }
        }
        if(StringUtils.isNotBlank(userExcelModel.getAnnualLeave())){
            if(!"Y".equals(userExcelModel.getAnnualLeave())) {
                joiner.add(" 【年假】不符合规范");
            }else{
                count++;
            }
        }
        if(StringUtils.isNotBlank(userExcelModel.getCompassionateLeave())){
            if(!"Y".equals(userExcelModel.getCompassionateLeave())) {
                joiner.add(" 【事假】不符合规范");
            }else{
                count++;
            }
        }
        if(StringUtils.isNotBlank(userExcelModel.getSickLeave())){
            if(!"Y".equals(userExcelModel.getSickLeave())) {
                joiner.add(" 【病假】不符合规范");
            }else{
                count++;
            }
        }
        if(StringUtils.isNotBlank(userExcelModel.getSchedulingOther())){
            if(!"Y".equals(userExcelModel.getSchedulingOther())) {
                joiner.add(" 【其他】不符合规范");
            }else{
                count++;
            }
        }
        if(StringUtils.isNotBlank(userExcelModel.getRemake())){
            if(userExcelModel.getRemake().length()>10) {
                joiner.add(" 【备注】长度超出限制，长度限制为10位以内当前为:"+userExcelModel.getRemake().length()+"位");
            }
            if(StringUtils.isBlank(userExcelModel.getSchedulingOther())) {
                joiner.add(" 【备注】其他必须填写");
            }
        }
        if(count>2){
            joiner.add(" 【排班排休】最多仅可选择2个");
        }
        List<UserSchedulingExcelModel> threadLocalVal = threadLocal.get();
        if (threadLocalVal == null) {
            threadLocalVal = new ArrayList<>();
        }
        // 添加本行数据对象到ThreadLocal中
        StringJoiner finalJoiner = joiner;
        threadLocalVal.forEach(e -> {
            if(StringUtils.isNotEmpty(userExcelModel.getUserName())&&StringUtils.isNotEmpty(userExcelModel.getSchedulingDate())) {
                if (e.getUserName().equals(userExcelModel.getUserName())&&e.getSchedulingDate().equals(userExcelModel.getSchedulingDate())) {
                    int lineNumber = e.getRowNum() + 1;
                    finalJoiner.add("数据【用户名】【排班日期】" + e.getUserName() + "与第" + lineNumber + "行重复");
                }
            }
        });
        threadLocalVal.add(userExcelModel);
        threadLocal.set(threadLocalVal);
        if (joiner.length() != 0) {
            return new ExcelVerifyHandlerResult(false, joiner.toString());
        }
        return new ExcelVerifyHandlerResult(true);
    }

    public  Date parseDate(String string) {
        if (string == null) {
            return null;
        }
        try {
            String eL = "^\\d{4}(\\-|\\/|\\.)\\d{1,2}\\1\\d{1,2}$";
            Pattern p = Pattern.compile(eL);
            Matcher m = p.matcher(string);
            boolean dateFlag = m.matches();
            if (!dateFlag) {
                return null;
            }
            return sdf.parse(string);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * if("Y".equals(str)||"N".equals(str)){
     *     return false;
     * }
     * return true;
     * @param str
     * @return
     */
    public boolean judge(String str){


        return !"Y".equals(str) && !"N".equals(str);
    }
}
