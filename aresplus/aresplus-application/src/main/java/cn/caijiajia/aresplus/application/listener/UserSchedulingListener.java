package cn.caijiajia.aresplus.application.listener;


import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static cn.caijiajia.aresplus.application.utils.DateUtils.YMD2;
import static cn.caijiajia.aresplus.application.utils.DateUtils.getNextMonthMaxDate;

/**
 * 排班导入
 *
 * @Author: chenyuhu
 * @Date: 2021/11/1 9:40
 * @Description:
 */
@Component
public class UserSchedulingListener extends AnalysisEventListener<UserSchedulingExcelModel> {

    private static final Logger logger = LoggerFactory.getLogger(UserSchedulingListener.class);

    /**
     * 用户Excel模型列表，用于存储从Excel文件中读取的用户调度信息。
     * 这是一个静态变量，在整个类中都可以访问。
     */
    public static List<UserSchedulingExcelModel> userExcelModel = new ArrayList<>();
    /**
     * 定义一个静态的StringBuilder变量errorText，用于收集错误信息。
     * 这个变量是类级别的，意味着它在整个类中都可以访问，方便地收集和处理错误信息。
     */
    public static StringBuilder errorText = new StringBuilder();

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private static final String eL = "^\\d{4}([-/.])\\d{1,2}\\1\\d{1,2}$";
    private static final Pattern p = Pattern.compile(eL);

    @Override
    public void invoke(UserSchedulingExcelModel data, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();
        data.setRowNum(currentRowNum);

        if (StringUtils.isEmpty(data.getUserName())) {
            errorText.append("第").append(currentRowNum).append("行的【用户名】为空");
            errorText.append(",");
            return;
        }

        /**
         * 排班日期校验
         */
        String schedulingDate = data.getSchedulingDate();
        Date date = parseDate(schedulingDate);
        String format = sdf.format(new Date());
        Date nowDate;
        Date nextMaxMonthDate;

        try {
            nowDate = sdf.parse(format);
            nextMaxMonthDate  = sdf.parse(getNextMonthMaxDate());
        } catch (ParseException e) {
            errorText.append("第").append(currentRowNum).append("行的【排班日期】不符合规范");
            errorText.append(",");
            return;
        }

        if (Objects.isNull(date)) {
            errorText.append("第").append(currentRowNum).append("行的【排班日期】不符合规范");
            errorText.append(",");
            return;
        } else if (date.before(nowDate)) {
            errorText.append("第").append(currentRowNum).append("行的排班日期必须大于等于当前日期");
            errorText.append(",");
            return;
        }else if (date.after(nextMaxMonthDate)){
            errorText.append("第").append(currentRowNum).append("行，存在班表日期超出范围的记录！");
            errorText.append(",");
            return;
        }

        if (StringUtils.isNotEmpty(data.getPartScheduling())) {
            if (judge(data.getPartScheduling())) {
                errorText.append("第").append(currentRowNum).append("行的【参与分案】不符合规范");
                errorText.append(",");
                return;
            }
        } else {
            errorText.append("第").append(currentRowNum).append("行的【参与分案】不符合规范");
            errorText.append(",");
            return;
        }

        int count = 0;
        if (StringUtils.isNotBlank(data.getScheduling())) {
            if (!"Y".equals(data.getScheduling())) {
                errorText.append("第").append(currentRowNum).append("行的【班】不符合规范");
                errorText.append(",");
                return;
            } else {
                count++;
            }
        }
        if (StringUtils.isNotBlank(data.getSchedulingRest())) {
            if (!"Y".equals(data.getSchedulingRest())) {
                errorText.append("第").append(currentRowNum).append("行的【休】不符合规范");
                errorText.append(",");
                return;
            } else {
                count++;
            }
        }
        if (StringUtils.isNotBlank(data.getAnnualLeave())) {
            if (!"Y".equals(data.getAnnualLeave())) {
                errorText.append("第").append(currentRowNum).append("行的【年假】不符合规范");
                errorText.append(",");
            } else {
                count++;
            }
        }
        if (StringUtils.isNotBlank(data.getCompassionateLeave())) {
            if (!"Y".equals(data.getCompassionateLeave())) {
                errorText.append("第").append(currentRowNum).append("行的【事假】不符合规范");
                errorText.append(",");
                return;
            } else {
                count++;
            }
        }
        if (StringUtils.isNotBlank(data.getSickLeave())) {
            if (!"Y".equals(data.getSickLeave())) {
                errorText.append("第").append(currentRowNum).append("行的【病假】不符合规范");
                errorText.append(",");
                return;
            } else {
                count++;
            }
        }
        if (StringUtils.isNotBlank(data.getSchedulingOther())) {
            if (!"Y".equals(data.getSchedulingOther())) {
                errorText.append("第").append(currentRowNum).append("行的【其他】不符合规范");
                errorText.append(",");
                return;
            } else {
                count++;
            }
        }
        if (StringUtils.isNotBlank(data.getRemake())) {
            if (data.getRemake().length() > 10) {
                errorText.append("第").append(currentRowNum).append("行的【备注】长度超出限制，长度限制为10位以内当前为:").append(data.getRemake().length()).append("位");
                errorText.append(",");
                return;
            }
            if (StringUtils.isBlank(data.getSchedulingOther())) {
                errorText.append("第").append(currentRowNum).append("行的【备注】其他必须填写");
                errorText.append(",");
                return;
            }
        }
        if (count > 2) {
            errorText.append("第").append(currentRowNum).append("行的【排班排休】最多仅可选择2个");
            errorText.append(",");
            return;
        }

        userExcelModel.forEach(e -> {
            if (e.getUserName().equals(data.getUserName()) && e.getSchedulingDate().equals(data.getSchedulingDate())) {
                int lineNumber = userExcelModel.indexOf(e) + 1;
                errorText.append("第").append(currentRowNum).append("行的数据【用户名】【排班日期】").append(e.getUserName()).append("与第").append(lineNumber).append("行重复");
                errorText.append(",");
            }
        });
        userExcelModel.add(data);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        logger.info("排班导入数据解析完成，排班数量：{}", userExcelModel.size());
    }
    /**
     * 解析字符串为日期对象。
     *
     * @param string 待解析成日期的字符串。
     * @return 返回解析后的日期对象。如果解析失败，则返回null。
     */
    public Date parseDate(String string) {
        if (string == null) {
            return null;
        }
        try {
            Matcher m = p.matcher(string);
            boolean dateFlag = m.matches();
            if (dateFlag) {
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat(YMD2);
                Date date = simpleDateFormat.parse(string);
                if(date != null) return date;
                return null;
            }
            return sdf.parse(string);
        } catch (Exception e) {
            return null;
        }
    }
    /**
     * 判断给定的字符串是否满足某种条件。
     *
     * @param str 待判断的字符串。
     * @return 返回 boolean 类型，如果满足条件返回 true，否则返回 false。
     */
    public boolean judge(String str) {
        return !"Y".equals(str) && !"N".equals(str);
    }
}

