package cn.fintecher.fplms.service.service.node;

import com.yomahub.liteflow.annotation.LiteflowComponent;
import com.yomahub.liteflow.core.NodeCondComponent;

/**
 * 查找催收者
 */
@LiteflowComponent("workCallInQueryCollector")
public class WorkCallInQueryCollectorNodeCond extends NodeCondComponent {
    @Override
    public String processCond() throws Exception {

        return "updateCallRecordAndNoticeXml";
    }
}
