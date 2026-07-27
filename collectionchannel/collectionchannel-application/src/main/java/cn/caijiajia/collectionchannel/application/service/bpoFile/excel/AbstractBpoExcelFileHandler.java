package cn.caijiajia.collectionchannel.application.service.bpoFile.excel;

import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelData;
import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelExtraData;
import cn.caijiajia.collectionchannel.domain.bpo.BpoExcelRowData;
import cn.caijiajia.collectionchannel.dto.constant.file.BpoFileType;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * BpoExcel文件抽象处理器
 *
 * @param <T> the type parameter
 * @author shijianpeng
 */
public abstract class AbstractBpoExcelFileHandler<T extends BpoExcelRowData> {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 是否支持
     *
     * @param fileType 文件类型
     * @return boolean true 是 false 否
     */
    public boolean isSupport(String fileType) {
        return fileType.equals(this.getBpoFileType().name());
    }

    /**
     * 解析并校验数据
     *
     * @param bpoExcelMappingConfig Excel字段映射配置
     * @param bpoFileModelList      数据
     * @return BpoExcelData<T>  结果
     */
    public BpoExcelData<T> parseAndCheckExcelData(Map<String, Map<String, String>> bpoExcelMappingConfig,
                                                  List<LinkedHashMap<Integer, String>> bpoFileModelList) {
        BpoExcelData<T> bpoExcelData = this.parseAndPreHandleData(bpoExcelMappingConfig, bpoFileModelList);
        this.checkData(bpoExcelData);
        return bpoExcelData;
    }

    /**
     * 解析&预处理数据
     *
     * @param bpoExcelMappingConfig Excel字段映射配置
     * @param bpoFileModelList      数据
     * @return the bpo excel data
     */
    public BpoExcelData<T> parseAndPreHandleData(Map<String, Map<String, String>> bpoExcelMappingConfig,
                                                 List<LinkedHashMap<Integer, String>> bpoFileModelList) {
        String fileType = this.getBpoFileType().name();
        final Map<String, String> bpoFileTypeExcelMappingConfig = bpoExcelMappingConfig.get(fileType);
        if (bpoFileTypeExcelMappingConfig == null) {
            logger.info("config miss,fileType:{},bpoExcelMappingConfig:{}", fileType, bpoExcelMappingConfig);
            return null;
        }
        List<T> bpoModellist = new ArrayList<>(bpoFileModelList.size() - 1);
        LinkedHashMap<Integer, String> headRowIndexMap = bpoFileModelList.get(0);
        for (int i = 1; i < bpoFileModelList.size(); i++) {
            Map<Integer, String> rowIndexMap = bpoFileModelList.get(i);
            Map<String, String> bpoModelMap = new HashMap<>(rowIndexMap.size());
            Map<String, String> extendInfoMap = new HashMap<>(4);
            rowIndexMap.forEach((k, v) -> {
                String headTitle = headRowIndexMap.get(k);
                String headFieldName = bpoFileTypeExcelMappingConfig.get(headTitle);
                if (StringUtils.isNotBlank(headFieldName)) {
                    // 扩展字段处理
                    if (headFieldName.startsWith("extendInfo")) {
                        extendInfoMap.put(headFieldName.replaceAll("extendInfo.", ""), v);
                    } else {
                        bpoModelMap.put(headFieldName, v);
                    }
                }
            });
            bpoModelMap.put("extendInfo", JSONObject.toJSONString(extendInfoMap));
            T bpoModel = JSONObject.parseObject(JSONObject.toJSONString(bpoModelMap), this.getModelClazz());
            bpoModel.setIndex(i + 1);
            this.preHandleData(bpoModel);
            bpoModellist.add(bpoModel);
        }
        BpoExcelData<T> bpoExcelData = new BpoExcelData<>();
        bpoExcelData.setFileType(fileType);
        bpoExcelData.setList(bpoModellist);
        return bpoExcelData;
    }

    /**
     * 预处理数据
     *
     * @param bpoModel Excel单行数据
     */
    protected abstract void preHandleData(T bpoModel);

    /**
     * 校验数据
     *
     * @param bpoExcelData Excel数据
     */
    protected abstract void checkData(BpoExcelData<T> bpoExcelData);

    /**
     * 保存数据
     *
     * @param bpoExcelData      Excel数据
     * @param bpoExcelExtraData 扩展数据
     */
    public abstract void saveData(BpoExcelData<T> bpoExcelData, BpoExcelExtraData bpoExcelExtraData);

    /**
     * 获取文件类型
     *
     * @return BpoFileType bpo file type
     */
    protected abstract BpoFileType getBpoFileType();

    /**
     * 获取对应Class
     *
     * @return Class<T> model clazz
     */
    protected abstract Class<T> getModelClazz();

}
