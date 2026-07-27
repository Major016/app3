package cn.caijiajia.aresjob.listener;

import cn.caijiajia.aresjob.model.MedCaseInfoModel;
import cn.caijiajia.aresjob.model.MedContactInfoModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

/**
 * The type Med cust info listener.
 */
@Slf4j
public class MedCaseInfoListener extends AnalysisEventListener<MedCaseInfoModel> {


    @Override
    public void invoke(MedCaseInfoModel model, AnalysisContext context) {

    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("MedCaseInfoModel解析完成。。。");
    }


}
