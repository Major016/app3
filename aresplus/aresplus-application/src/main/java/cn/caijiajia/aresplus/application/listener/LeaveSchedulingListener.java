package cn.caijiajia.aresplus.application.listener;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import com.alibaba.excel.context.AnalysisContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * LeaveSchedulingListener
 */
@Component
public class LeaveSchedulingListener extends PersonSchedulingListener{
    @Override
    public void invoke(PersonSchedulingExcelModel data, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();

        String secondPartScheduling = data.getSecondPartScheduling();
        String firstPerson = data.getFirstPerson();
        String firstHalfDay = data.getFirstHalfDay();
        String secondHalfDay = data.getSecondHalfDay();
        String firstSchedulingDate = data.getFirstSchedulingDate();
        String secondSchedulingDate = data.getSecondSchedulingDate();
        String secondScheduleStatus = data.getSecondScheduleStatus();

        if(StringUtils.isEmpty(secondPartScheduling) || StringUtils.isEmpty(secondScheduleStatus)
                || StringUtils.isEmpty(firstPerson)
                || StringUtils.isEmpty(firstHalfDay) || StringUtils.isEmpty(secondHalfDay)
                || StringUtils.isEmpty(firstSchedulingDate) || StringUtils.isEmpty(secondSchedulingDate)
            ){
            errorText.append("第").append(currentRowNum).append("行的存在空值");
            errorText.append(",");
        }

        if(StringUtils.isNotEmpty(secondScheduleStatus) && secondScheduleStatus.length() > 10){
            errorText.append("第").append(currentRowNum).append("行的排班状态2，长度大于10");
            errorText.append(",");
        }

        super.invoke(data, analysisContext);

        super.checkBothDate(currentRowNum, firstHalfDay, secondHalfDay, firstSchedulingDate, secondSchedulingDate);
    }
}
