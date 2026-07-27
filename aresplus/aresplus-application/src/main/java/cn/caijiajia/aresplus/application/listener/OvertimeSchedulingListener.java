package cn.caijiajia.aresplus.application.listener;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import com.alibaba.excel.context.AnalysisContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * OvertimeSchedulingListener
 */
@Component
public class OvertimeSchedulingListener  extends PersonSchedulingListener{
    @Override
    public void invoke(PersonSchedulingExcelModel data, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();

        String secondPartScheduling = data.getSecondPartScheduling();
        String firstPerson = data.getFirstPerson();
        String firstHalfDay = data.getFirstHalfDay();
        String secondHalfDay = data.getSecondHalfDay();
        String firstSchedulingDate = data.getFirstSchedulingDate();
        String secondSchedulingDate = data.getSecondSchedulingDate();

        if(StringUtils.isEmpty(secondPartScheduling)
                || StringUtils.isEmpty(firstPerson)
                || StringUtils.isEmpty(firstHalfDay) || StringUtils.isEmpty(secondHalfDay)
                || StringUtils.isEmpty(firstSchedulingDate) || StringUtils.isEmpty(secondSchedulingDate)){
            errorText.append("第").append(currentRowNum).append("行的存在空值");
            errorText.append(",");
        }

        super.invoke(data, analysisContext);

        super.checkBothDate(currentRowNum, firstHalfDay, secondHalfDay, firstSchedulingDate, secondSchedulingDate);
    }

}
