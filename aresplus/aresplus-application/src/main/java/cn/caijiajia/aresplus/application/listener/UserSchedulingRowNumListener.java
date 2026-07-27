package cn.caijiajia.aresplus.application.listener;

import cn.caijiajia.aresplus.dto.model.UserSchedulingExcelModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

/**
 * UserSchedulingRowNumListener
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/7/3
 */
@Slf4j
public class UserSchedulingRowNumListener extends AnalysisEventListener<UserSchedulingExcelModel> {

    @Override
    public void invoke(UserSchedulingExcelModel userSchedulingExcelModel, AnalysisContext analysisContext) {
        Integer currentRowNum = analysisContext.readRowHolder().getRowIndex();
        userSchedulingExcelModel.setRowNum(currentRowNum + 1);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        log.info("班表调整导入数据解析完成");
    }
}
