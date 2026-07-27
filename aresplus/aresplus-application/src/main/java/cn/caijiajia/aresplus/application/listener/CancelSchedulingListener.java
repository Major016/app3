package cn.caijiajia.aresplus.application.listener;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import com.alibaba.excel.context.AnalysisContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * CancelSchedulingListener
 */
@Component
public class CancelSchedulingListener extends PersonSchedulingListener{
    @Override
    public void invoke(PersonSchedulingExcelModel data, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();

        String secondPartScheduling = data.getSecondPartScheduling();
        String firstPerson = data.getFirstPerson();
        String firstSchedulingDate = data.getFirstSchedulingDate();
        String secondSchedulingDate = data.getSecondSchedulingDate();

        if(StringUtils.isEmpty(secondPartScheduling)
                || StringUtils.isEmpty(firstPerson)
                || StringUtils.isEmpty(firstSchedulingDate) || StringUtils.isEmpty(secondSchedulingDate)){
            errorText.append("第").append(currentRowNum).append("行的存在空值");
            errorText.append(",");
        }

        super.invoke(data, analysisContext);

        try {
            Date startDate = sdf.parse(secondSchedulingDate);
            Date endDate = sdf.parse(secondSchedulingDate);

            if(startDate.after(endDate)){
                errorText.append("第").append(currentRowNum).append("行【结束日期】应大于【开始日期】");
                errorText.append(",");
            }
        } catch (ParseException e) {
            errorText.append("第").append(currentRowNum).append("行 日期转换失败，请检查日期格式");
            errorText.append(",");
        }

    }
}
