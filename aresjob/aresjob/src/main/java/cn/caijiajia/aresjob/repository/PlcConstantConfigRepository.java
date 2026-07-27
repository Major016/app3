package cn.caijiajia.aresjob.repository;


import cn.caijiajia.aresjob.ares.domain.PlcConstantConfig;
import cn.caijiajia.aresjob.ares.domain.PlcConstantConfigExample;
import cn.caijiajia.aresjob.ares.mapper.PlcConstantConfigMapper;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class PlcConstantConfigRepository {

    @Resource
    private PlcConstantConfigMapper plcConstantConfigMapper;


    public PlcConstantConfig findByParentParamCodeAndParamCode(String parentParamCode, String paramCode) {
        PlcConstantConfigExample example = new PlcConstantConfigExample();
        example.createCriteria().andParentParamCodeEqualTo(parentParamCode).
                andParamCodeEqualTo(paramCode).
                andParamStatusEqualTo(1);
        List<PlcConstantConfig> plcConstantConfigs = plcConstantConfigMapper.selectByExample(example);
        if (CollectionUtils.isNotEmpty(plcConstantConfigs)) {
            return plcConstantConfigs.get(0);
        }
        return null;
    }

    /**
     * findByParentParamCode
     *
     * @param parentParamCode parentParamCode
     * @return List<PlcConstantConfig>
     */
    public List<PlcConstantConfig> findByParentParamCode(List<String> parentParamCode) {
        PlcConstantConfigExample example = new PlcConstantConfigExample();
        example.createCriteria()
                .andParentParamCodeIn(parentParamCode)
                .andParamStatusEqualTo(CommonFlag.YES.getCodeIntValue());
        return plcConstantConfigMapper.selectByExample(example);
    }

    /**
     * assembleParamNameAndParamValueMap
     *
     * @param plcConstantConfigList plcConstantConfigList
     * @return Map<String, Map < String, String>> parentParamCode paramName paramCode
     */
    public Map<String, Map<String, String>> assembleParamNameAndParamValueMap(List<PlcConstantConfig> plcConstantConfigList) {
        if (CollectionUtils.isEmpty(plcConstantConfigList)) {
            return new HashMap<>();
        }
        return plcConstantConfigList.stream()
                .collect(Collectors.groupingBy(PlcConstantConfig::getParentParamCode, Collectors.toMap(PlcConstantConfig::getParamName, PlcConstantConfig::getParamValue, (k1, k2) -> k2)));
    }

}

