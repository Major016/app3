package cn.caijiajia.aresplus.application.listener;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import com.alibaba.excel.context.AnalysisContext;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * SingleShiftSchedulingListener
 */
@Component
public class SingleShiftSchedulingListener extends PersonSchedulingListener{
    @Override
    public void invoke(PersonSchedulingExcelModel data, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();

        String firstPerson = data.getFirstPerson();
        String firstSchedulingDate = data.getFirstSchedulingDate();
        String secondSchedulingDate = data.getSecondSchedulingDate();

        if(StringUtils.isEmpty(firstPerson)
                || StringUtils.isEmpty(firstSchedulingDate) || StringUtils.isEmpty(secondSchedulingDate)){
            errorText.append("第").append(currentRowNum).append("行的存在空值");
            errorText.append(",");
            return;
        }

        super.invoke(data, analysisContext);
    }
}
