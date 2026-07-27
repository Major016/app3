package cn.caijiajia.aresjob.listener;

import cn.caijiajia.aresjob.model.OutFollowupRecordModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class OutFollowupRecordListener extends AnalysisEventListener<OutFollowupRecordModel> {


    @Override
    public void invoke(OutFollowupRecordModel outFollowupRecordModel, AnalysisContext context) {

    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("委外催记回传解析完成。。。");
    }


}
