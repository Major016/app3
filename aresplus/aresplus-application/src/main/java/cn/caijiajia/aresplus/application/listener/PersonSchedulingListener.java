package cn.caijiajia.aresplus.application.listener;


import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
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

/**
 * 人员管理 - 班表调整
 *
 * @Author: wudi
 * @Date: 2023/05/24 19:40
 * @Description:
 */
@Component
public class PersonSchedulingListener extends AnalysisEventListener<PersonSchedulingExcelModel> {

    private static final Logger logger = LoggerFactory.getLogger(PersonSchedulingListener.class);

    /**
     * 静态集合用于存储PersonSchedulingExcelModel类型的实例。
     * 这是一个全局变量，可以在类中的任何地方访问，用于存储人员调度的Excel模型数据。
     */
    public static List<PersonSchedulingExcelModel> personSchedulingExcelModels = new ArrayList<>();
    /**
     * 定义一个静态的StringBuilder变量errorText，用于收集错误信息。
     * 这个变量是类级别的，意味着它在整个类中都可以访问，方便地收集和处理错误信息。
     */
    public static StringBuilder errorText = new StringBuilder();

    protected static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    protected static final String eL = "^\\d{4}([-/.])\\d{1,2}\\1\\d{1,2}$";
    protected static final Pattern p = Pattern.compile(eL);

    /**
     * 解析Excel流程，子流程校验是否为空，父流程校验输入是否合法
     * @param data
     *            one row value. Is is same as {@link AnalysisContext#readRowHolder()}
     * @param analysisContext
     *            analysis context
     */
    @Override
    public void invoke(PersonSchedulingExcelModel data, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();
        data.setRowNum(currentRowNum + 1);

        if (StringUtils.isEmpty(data.getFirstPerson())) {
            errorText.append("第").append(currentRowNum).append("行的【人员】存在空值");
            errorText.append(",");
        }

        /**
         * 检查日期格式是否正确
         */
        String firstSchedulingDate = data.getFirstSchedulingDate();
        String secondSchedulingDate = data.getSecondSchedulingDate();

        if(StringUtils.isNotEmpty(firstSchedulingDate)) {
            checkScheduleDate(firstSchedulingDate, currentRowNum);
        }

        if(StringUtils.isNotEmpty(secondSchedulingDate)){
            checkScheduleDate(secondSchedulingDate, currentRowNum);
        }


        /**
         * 检查是否分案格式是否正确
         */
        //String firstPartScheduling = data.getFirstPartScheduling();
        String secondPartScheduling = data.getSecondPartScheduling();

//        if(StringUtils.isNotEmpty(firstPartScheduling)) {
//            checkPartScheduling(firstPartScheduling, currentRowNum);
//        }

        if(StringUtils.isNotEmpty(secondPartScheduling)){
            checkPartScheduling(secondPartScheduling, currentRowNum);
        }


        /**
         * 检查半天是否正确
         */
        String firstHalfDay = data.getFirstHalfDay();
        String secondHalfDay = data.getSecondHalfDay();

        if(StringUtils.isNotEmpty(firstHalfDay)){
            checkHalfDay(currentRowNum, firstHalfDay);
        }

        if(StringUtils.isNotEmpty(secondHalfDay)){
            checkHalfDay(currentRowNum, secondHalfDay);
        }
        personSchedulingExcelModels.add(data);
    }

    private Boolean checkHalfDay(Integer currentRowNum, String firstHalfDay) {
        if (StringUtils.isNotEmpty(firstHalfDay)) {
            if (firstHalfDay.equals("上半天") || firstHalfDay.equals("下半天")) {

                return true;
            }
            errorText.append("第").append(currentRowNum).append("行的【上下半天】不符合规范");
            errorText.append(",");

            return false;
        } else {
            errorText.append("第").append(currentRowNum).append("行的【上下半天】不符合规范");
            errorText.append(",");
            return false;
        }
    }

    private boolean checkPartScheduling(String partScheduling, Integer currentRowNum) {
        if (StringUtils.isNotEmpty(partScheduling)) {
            if (judge(partScheduling)) {
                errorText.append("第").append(currentRowNum).append("行的【参与分案】不符合规范");
                errorText.append(",");
                return false;
            }
        } else {
            errorText.append("第").append(currentRowNum).append("行的【参与分案】不符合规范");
            errorText.append(",");
            return false;
        }
        return true;
    }

    private boolean checkScheduleDate(String schedulingDate, Integer currentRowNum) {
        Date date = parseDate(schedulingDate);
        String format = sdf.format(new Date());
        Date parse;
        try {
            parse = sdf.parse(format);
        } catch (ParseException e) {
            errorText.append("第").append(currentRowNum).append("行的【排班日期】不符合规范");
            errorText.append(",");
            return false;
        }
        if (Objects.isNull(parse)) {
            errorText.append("第").append(currentRowNum).append("行的【排班日期】为空");
            errorText.append(",");
            return false;
        } else if (date == null) {
            errorText.append("第").append(currentRowNum).append("行的【排班日期】不符合规范");
            errorText.append(",");
            return false;
        } else if (parse.after(date)) {
            errorText.append("第").append(currentRowNum).append("行的排班日期必须大于等于当前日期");
            errorText.append(",");
            return true;
        }
        return true;
    }
    /**
     * 在所有分析完成后执行的逻辑。
     * 这个方法会利用分析上下文context来执行一些终态的处理或者整理工作。
     *
     * @param context 分析上下文，包含了分析过程中收集的所有信息。
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        logger.info("排班导入数据解析完成，排班数量：{}", personSchedulingExcelModels.size());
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
            if (!dateFlag) {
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

    /**
     * 检查两个日期的先后顺序是否正确
     * @param currentRowNum
     * @param firstHalfDay
     * @param secondHalfDay
     * @param secondSchedulingDate
     */
    protected void checkBothDate(Integer currentRowNum, String firstHalfDay, String secondHalfDay, String firstSchedulingDate, String secondSchedulingDate) {
        try {
            Date startDate = sdf.parse(firstSchedulingDate);
            Date endDate = sdf.parse(secondSchedulingDate);

            if(startDate.after(endDate)){
                errorText.append("第").append(currentRowNum).append("行【结束日期】应大于【开始日期】");
                errorText.append(",");
            }
            if(startDate.compareTo(endDate) == 0 && firstHalfDay.equals("下半天") && secondHalfDay.equals("上半天")){
                errorText.append("第").append(currentRowNum).append("行【结束日期】应大于【开始日期】");
                errorText.append(",");
            }
        } catch (ParseException e) {
            errorText.append("第").append(currentRowNum).append("行 日期转换失败，请检查日期格式");
            errorText.append(",");
        }
    }
}

