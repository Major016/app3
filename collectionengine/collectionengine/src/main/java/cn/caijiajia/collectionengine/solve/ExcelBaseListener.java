package cn.caijiajia.collectionengine.solve;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;


import java.util.ArrayList;
import java.util.List;

public class ExcelBaseListener<T extends ExcelBaseData> extends AnalysisEventListener<T> {

    public ExcelBaseListener() {
    }

    private final List<T> rows = new ArrayList<>();



    public List<T> getRows() {
        return rows;
    }

    @Override
    public void invoke(T t, AnalysisContext analysisContext) {
        rows.add(t);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {

    }
}
