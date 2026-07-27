package cn.caijiajia.collectionengine.listener;

import cn.caijiajia.collectionengine.common.constant.Constants;
import cn.caijiajia.collectionengine.entity.ImportModel;
import cn.caijiajia.collectionengine.enums.ErrorResponseEnum;
import cn.caijiajia.collectionengine.service.ImportService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ImportListener extends AnalysisEventListener<ImportModel> {

    private ImportService importService;

    private Map<String, Object> extendMap;

    public ImportListener(ImportService importService, Map<String, Object> extendMap) {
        this.importService = importService;
        this.extendMap = extendMap;
    }



    @Override
    public void invoke(ImportModel data, AnalysisContext context) {
        Integer rowIndex = context.readRowHolder().getRowIndex();
        if(rowIndex == 1){
            importService.preCheck(extendMap);
        }
        importService.importCheck(data, context.readRowHolder().getRowIndex(), extendMap);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        try {
            importService.hasErrorMsg();
            importService.saveDate();
        }finally {
            importService.clear();
        }
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        importService.clear();
        super.onException(exception, context);
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        List<String> heads = (List<String>) extendMap.get(Constants.HEADS);
        if (Objects.nonNull(heads)) {
            Collection<String> values = headMap.values();
            values.forEach(v -> {
                if (!heads.contains(v)) {
                    throw new CjjClientException(ErrorResponseEnum.TEMPLATE_FILE_ERROR.getCode(),
                            ErrorResponseEnum.TEMPLATE_FILE_ERROR.getMessage());
                }
            });
        }
    }
}
