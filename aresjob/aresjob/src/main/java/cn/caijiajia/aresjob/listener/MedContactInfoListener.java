package cn.caijiajia.aresjob.listener;

import cn.caijiajia.aresjob.model.MedContactInfoModel;
import cn.caijiajia.aresjob.model.MedCustInfoModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

/**
 * The type Med cust info listener.
 */
@Slf4j
public class MedContactInfoListener extends AnalysisEventListener<MedContactInfoModel> {


    @Override
    public void invoke(MedContactInfoModel model, AnalysisContext context) {

    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("MedContactInfoModel解析完成。。。");
    }


}
