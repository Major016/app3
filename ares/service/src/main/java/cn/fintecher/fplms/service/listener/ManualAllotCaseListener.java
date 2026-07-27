package cn.fintecher.fplms.service.listener;

import cn.fintecher.fplms.service.model.ManualCaseNumberModel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 案件分配 - 上传分配
 *
 * @Author: chenyuhu
 * @Date: 2021/7/22 19:08
 * @Description:
 */
@Slf4j
public class ManualAllotCaseListener extends AnalysisEventListener<ManualCaseNumberModel> {
    /**
     * 解析参数
     */
    public List<ManualCaseNumberModel> manualCaseNumberModelList = new ArrayList<>();

    @Override
    public void invoke(ManualCaseNumberModel manualCaseNumberModel, AnalysisContext analysisContext) {
        // 客户号
        String caseNumber = manualCaseNumberModel.getCaseNumber();
        // 用户名
        String userName = manualCaseNumberModel.getUserName();
        // 组装数据
        manualCaseNumberModelList.add(ManualCaseNumberModel.builder()
                .rowIndex(analysisContext.readRowHolder().getRowIndex())
                .caseNumber(caseNumber)
                .userName(userName)
                .build());
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
    }

    /**
     * 获取解析结果
     *
     * @return List<ManualCaseNumberModel>
     */
    public List<ManualCaseNumberModel> getManualCaseNumberModelList() {
        return manualCaseNumberModelList;
    }
}
