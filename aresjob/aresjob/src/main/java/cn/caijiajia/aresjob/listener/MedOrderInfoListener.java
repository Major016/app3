package cn.caijiajia.aresjob.listener;

import cn.caijiajia.aresjob.model.MedOrderInfoModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

/**
 * The type Med cust info listener.
 */
@Slf4j
public class MedOrderInfoListener extends AnalysisEventListener<MedOrderInfoModel> {


    @Override
    public void invoke(MedOrderInfoModel model, AnalysisContext context) {

    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("MedOrderInfoModel解析完成。。。");
    }


}
