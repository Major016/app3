package cn.caijiajia.aresjob.listener;

import cn.caijiajia.aresjob.model.MedCustInfoModel;
import cn.caijiajia.aresjob.model.OutFollowupRecordModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

/**
 * The type Med cust info listener.
 */
@Slf4j
public class MedCustInfoListener extends AnalysisEventListener<MedCustInfoModel> {


    @Override
    public void invoke(MedCustInfoModel model, AnalysisContext context) {

    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("MedCustInfoListener解析完成。。。");
    }


}
