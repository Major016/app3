package cn.caijiajia.collectionmeasure.application.listener;

import cn.caijiajia.collectionmeasure.application.listener.model.FeePriceUploadModel;
import cn.caijiajia.collectionmeasure.application.service.fees.FeePriceService;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.dto.vo.FeePriceVo;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeePriceInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.metadata.holder.ReadRowHolder;
import com.alibaba.excel.util.ListUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
public class FeePriceUploadListener extends AnalysisEventListener<FeePriceUploadModel> {
    /**
     * 每隔1000条数据一存储 最大1000条
     */
    private int BATCH_COUNT;
    private List<FeePriceVo> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
    private FeePriceService feePriceService;

    /**
     * 构造方法传入service校验
     */
    public FeePriceUploadListener(FeePriceService feePriceService, int batchCount) {
        this.feePriceService = feePriceService;
        this.BATCH_COUNT = batchCount;
    }

    @Override
    public void invokeHeadMap(Map<Integer, String> headMap, AnalysisContext context) {
        if (headMap.isEmpty()) {
            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_HEAD.getCode(), "上传文件格式有误，请使用下载的模板！");
        }
        if(headMap.size()!=4){
            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_HEAD.getCode(), "上传文件格式有误，请使用下载的模板！");
        }
        if(Objects.isNull(headMap.get(0)) || Objects.isNull(headMap.get(1)) || Objects.isNull(headMap.get(2)) || Objects.isNull(headMap.get(3))|| !headMap.get(0).equals("费用类型编码") || !headMap.get(1).equals("单价")
                || !headMap.get(2).equals("生效日") || !headMap.get(3).equals("失效日")){
            throw new CjjClientException(ResponseCode.FEE_PRICE_UPLOAD_MODEL_HEAD.getCode(), "上传文件格式有误，请使用下载的模板！");
        }
    }

    @Override
    public void invoke(FeePriceUploadModel feePriceUploadModel, AnalysisContext analysisContext) {
        log.info("解析到一条数据:{}", JSON.toJSONString(feePriceUploadModel));
        Integer rowIndex = analysisContext.readRowHolder().getRowIndex();
        feePriceUploadModel.setRowId(rowIndex);
        FeePriceVo feePriceVo = feePriceService.checkImportPrice(feePriceUploadModel);
        cachedDataList.add(feePriceVo);
        if (cachedDataList.size() >= BATCH_COUNT) {
            throw new CjjClientException(ResponseCode.FILE_EXCEED_MAX_COUNT.getCode(), ResponseCode.FILE_EXCEED_MAX_COUNT.getMsg());
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        if (!CollectionUtils.isEmpty(cachedDataList)) {
            feePriceService.batchImportPrice(cachedDataList);
        }
        log.info("单价文件导入完成，size：{}", cachedDataList.size());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        ReadRowHolder readRowHolder = context.readRowHolder();
        Integer rowIndex = readRowHolder.getRowIndex();
        log.info("单价导入解析失败，行数：{}", rowIndex, exception);
        throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_ERROR.getCode(),
                String.format(ResponseCode.BEHAVIOR_UPLOAD_ERROR.getMsg(), rowIndex, exception.getMessage()));
    }
}
