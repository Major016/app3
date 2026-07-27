package cn.caijiajia.themis.application.excel.listener;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.read.listener.ReadListener;
import com.alibaba.excel.util.ConverterUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * The type Excel abstract listener.
 *
 * @param <T> the type parameter
 * @author liuxiang2640
 * @date 2023 /11/8 description: 定义excel公共逻辑抽象类
 */
@Slf4j
public abstract class ExcelAbstractListener<T> implements ReadListener<T> {

    /**
     * Invoke head.
     * @param headMap headMap
     * @param context context
     */
    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        log.info("excel headMap:{}", JSON.toJSONString(headMap));
        Map<Integer, String> headIndexMap = ConverterUtils.convertToStringMap(headMap, context);
        log.info("headIndexMap:{}", JSON.toJSONString(headIndexMap));
        List<String> headerDefinition = getHeaderDefinition();
        log.info("headerDefinition:{}", JSON.toJSONString(headerDefinition));
        if (headerDefinition.size() != headIndexMap.size()) {
            throw new CjjClientException(ResponseCode.TEMPLATE_HEADER_INCORRECT.getCode(), ResponseCode.TEMPLATE_HEADER_INCORRECT.getMsg());
        }
        for (int i = 0; i < headerDefinition.size(); i++) {
            if (!headerDefinition.get(i).equals(headIndexMap.get(i))){
                throw new CjjClientException(ResponseCode.TEMPLATE_HEADER_INCORRECT.getCode(), ResponseCode.TEMPLATE_HEADER_INCORRECT.getMsg());
            }
        }
    }

    /**
     * Gets header definition.
     *
     * @return the header definition
     */
    abstract List<String> getHeaderDefinition();

    /**
     * Gets data containers.
     *
     * @return the data containers
     */
    abstract List getDataContainers();


    /**
     * Check data count limit.
     *
     * @param dataList the data list
     * @param limit    the limit
     */
    public  void checkDataCountLimit(List dataList,Integer limit){
        if(CollectionUtils.isEmpty(dataList)){
            log.warn("dataList为空");
            throw new CjjClientException(ResponseCode.EXCEL_DATA_IS_NULL.getCode(), ResponseCode.EXCEL_DATA_IS_NULL.getMsg());
        }
        if(dataList.size() > limit){
            log.warn("excel条数大于配置最大条数:{}",limit);
            clearData();
            throw new CjjClientException(ResponseCode.EXCEL_DATA_EXTEND_MAX_LIMIT.getCode(), ResponseCode.EXCEL_DATA_EXTEND_MAX_LIMIT.getMsg()+limit);
        }
    }

    /**
     * Clear data.
     */
    public  void clearData(){
        List dataContainers = getDataContainers();
        if(CollectionUtils.isNotEmpty(dataContainers)){
            dataContainers.clear();
        }
    }


    /**
     * On exception.
     *
     * @param exception the exception
     * @param context   the context
     * @throws Exception the exception
     */
    @Override
    public void onException(Exception exception, AnalysisContext context) throws Exception {
        log.warn("解析出错:",exception);
        clearData();
        if (exception instanceof ExcelDataConvertException) {
            ExcelDataConvertException excelDataConvertException = (ExcelDataConvertException)exception;
            log.warn("第{}行，第{}列解析异常，数据为:{}", excelDataConvertException.getRowIndex(),
                    excelDataConvertException.getColumnIndex(), JSON.toJSONString(excelDataConvertException.getCellData()));
            throw new CjjClientException(ResponseCode.EXCEL_DATA_ILLEGAL.getCode(), "第" + (excelDataConvertException.getRowIndex()+1) + "行，第"+(excelDataConvertException.getColumnIndex()+1)+"列数据有问题，请检查" );
        }
        throw exception;
    }

    /**
     * Order no repeatability.
     *
     * @param orderNoContainers the order no containers
     * @param orderNo           the order no
     */
    public void orderNoRepeatability(Map<String, String> orderNoContainers, String orderNo) {
        if(orderNoContainers.get(orderNo) != null){
            orderNoContainers.clear();
            throw new CjjClientException(ResponseCode.ORDER_NO_IS_DUPLICATED.getCode(), orderNo+ ResponseCode.ORDER_NO_IS_DUPLICATED.getMsg());
        }
        orderNoContainers.put(orderNo, orderNo);
    }

}
