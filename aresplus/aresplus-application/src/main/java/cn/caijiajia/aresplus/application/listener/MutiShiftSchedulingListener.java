package cn.caijiajia.aresplus.application.listener;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import com.alibaba.excel.context.AnalysisContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * MutiShiftSchedulingListener
 */
@Component
public class MutiShiftSchedulingListener extends PersonSchedulingListener{
    @Override
    public void invoke(PersonSchedulingExcelModel data, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();

        String firstPerson = data.getFirstPerson();
        String secondPerson = data.getSecondPerson();
        String firstSchedulingDate = data.getFirstSchedulingDate();
        String secondSchedulingDate = data.getSecondSchedulingDate();


        if(StringUtils.isEmpty(firstPerson) || StringUtils.isEmpty(secondPerson)
                || StringUtils.isEmpty(firstSchedulingDate) || StringUtils.isEmpty(secondSchedulingDate)){
            errorText.append("第").append(currentRowNum).append("行存在空值");
            errorText.append(",");
            return;
        }

        if(firstPerson.equals(secondPerson)){
            errorText.append("第").append(currentRowNum).append("行的人员1与人员2相同");
            errorText.append(",");
            return;
        }

        super.invoke(data, analysisContext);
    }
}
