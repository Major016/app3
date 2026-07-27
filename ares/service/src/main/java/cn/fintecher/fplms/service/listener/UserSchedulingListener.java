package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.model.UserSchedulingExcelModel;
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
 * 排班导入
 *
 * @Author: chenyuhu
 * @Date: 2021/11/1 9:40
 * @Description:
 */
@Component
public class UserSchedulingListener extends AnalysisEventListener<UserSchedulingExcelModel> {

    private static final Logger logger = LoggerFactory.getLogger(UserSchedulingListener.class);

    public static List<UserSchedulingExcelModel> userExcelModel = new ArrayList<>();

    public static StringBuilder errorText = new StringBuilder();

    private static final SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private static final String eL = "^\\d{4}([-/.])\\d{1,2}\\1\\d{1,2}$";
    private static final Pattern p = Pattern.compile(eL);

    @Override
    public void invoke(UserSchedulingExcelModel data, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();

        if (StringUtils.isEmpty(data.getUserName())) {
            errorText.append("第").append(currentRowNum).append("行的【用户名】为空");
            errorText.append(",");
            return;
        }

        String schedulingDate = data.getSchedulingDate();
        Date date = parseDate(schedulingDate);
        String format = sdf.format(new Date());
        Date parse;
        try {
            parse = sdf.parse(format);
        } catch (ParseException e) {
            errorText.append("第").append(currentRowNum).append("行的【排班日期】不符合规范");
            errorText.append(",");
            return;
        }
        if (Objects.isNull(parse)) {
            errorText.append("第").append(currentRowNum).append("行的【排班日期】为空");
            errorText.append(",");
            return;
        } else if (date == null) {
            errorText.append("第").append(currentRowNum).append("行的【排班日期】不符合规范");
            errorText.append(",");
            return;
        } else if (parse.after(date)) {
            errorText.append("第").append(currentRowNum).append("行的排班日期必须大于等于当前日期");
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

    public boolean judge(String str) {
        return !"Y".equals(str) && !"N".equals(str);
    }
}
