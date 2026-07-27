package cn.caijiajia.collectionmeasure.application.listener;

import cn.caijiajia.collectionmeasure.application.listener.model.BehaviorUploadModel;
import cn.caijiajia.collectionmeasure.application.service.perform.BehaviorCommonService;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBehaviorInfo;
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

@Slf4j
public class BehaviorUploadListener extends AnalysisEventListener<BehaviorUploadModel> {

    /**
     * 每隔2000条数据一存储 最大2000条 一条失败全部失败
     */
    private int BATCH_COUNT;
    private List<PerformBehaviorInfo> cachedDataList = ListUtils.newArrayListWithExpectedSize(BATCH_COUNT);
    private BehaviorCommonService behaviorCommonService;

    private Map<String, String> tenantCodeMap;
    
    /**
     * 构造方法传入service校验
     * @param behaviorCommonService 校验服务
     * @param batchCount 批次
     * @param tenantCodeMap 业务线
     */
    public BehaviorUploadListener(BehaviorCommonService behaviorCommonService, int batchCount, Map<String, String> tenantCodeMap) {
        this.behaviorCommonService = behaviorCommonService;
        this.BATCH_COUNT = batchCount;
        this.tenantCodeMap = tenantCodeMap;
    }

    /**
     * 这个每一条数据解析都会来调用
     */
    @Override
    public void invoke(BehaviorUploadModel behaviorUploadModel, AnalysisContext context) {
        log.info("解析到一条数据:{}", JSON.toJSONString(behaviorUploadModel));
        PerformBehaviorInfo performBehaviorInfo = behaviorCommonService.checkBehavior(behaviorUploadModel, tenantCodeMap);
        cachedDataList.add(performBehaviorInfo);
        if (cachedDataList.size() >= BATCH_COUNT) {
            throw new CjjClientException(ResponseCode.FILE_EXCEED_MAX_COUNT.getCode(), ResponseCode.FILE_EXCEED_MAX_COUNT.getMsg());
        }
    }

    /**
     * 所有数据解析完成了 都会来调用
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        if (!CollectionUtils.isEmpty(cachedDataList)) {
            behaviorCommonService.batchInsert(cachedDataList);
        }
        log.info("奖惩文件导入完成，size：{}", cachedDataList.size());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        ReadRowHolder readRowHolder = context.readRowHolder();
        Integer rowIndex = readRowHolder.getRowIndex();
        log.info("奖惩导入解析失败，行数：{}", rowIndex, exception);
        throw new CjjClientException(ResponseCode.BEHAVIOR_UPLOAD_ERROR.getCode(),
                String.format(ResponseCode.BEHAVIOR_UPLOAD_ERROR.getMsg(), rowIndex, exception.getMessage()));
    }

}
