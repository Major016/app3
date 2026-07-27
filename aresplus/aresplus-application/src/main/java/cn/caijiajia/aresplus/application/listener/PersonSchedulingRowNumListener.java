package cn.caijiajia.aresplus.application.listener;

import cn.caijiajia.aresplus.dto.model.PersonSchedulingExcelModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * PersonSchedulingRowNumListener
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/6/26
 */
@Slf4j
public class PersonSchedulingRowNumListener extends AnalysisEventListener<PersonSchedulingExcelModel> {
    @Override
    public void invoke(PersonSchedulingExcelModel personSchedulingExcelModel, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();
        personSchedulingExcelModel.setRowNum(currentRowNum + 1);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        log.info("排班导入数据解析完成");
    }
}
