package cn.caijiajia.collectionmeasure.application.manager.constantconfig;

import cn.caijiajia.collectionmeasure.domain.constant.RedisCacheKey;
import cn.caijiajia.collectionmeasure.infrastructure.dao.ConstantConfigDAO;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.ConstantConfig;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * ConstantConfigManager
 *
 * @author shijianpeng
 */
@Service
public class ConstantConfigManager {
    @Resource
    private ConstantConfigDAO constantConfigDAO;

    /**
     * 根据父级Code查询
     *
     * @param parentParamCode 父级Code
     * @return List<ConstantConfig>
     */
    @Cacheable(cacheNames = RedisCacheKey.CONSTANT_CONFIG, key = "#parentParamCode")
    public List<ConstantConfig> queryByParentParamCode(String parentParamCode) {
        // 查询
        return constantConfigDAO.selectByParentParamCode(parentParamCode);
    }

    /**
     * 根据常量，翻译Code
     *
     * @param constantConfigs 常量
     * @param paramCode       Code
     * @return String
     */
    public String getTargetParamName(List<ConstantConfig> constantConfigs, String paramCode) {
        // 校验参数
        if (StringUtils.isBlank(paramCode)) {
            return StringUtils.EMPTY;
        }
        if (CollectionUtils.isEmpty(constantConfigs)) {
            return StringUtils.EMPTY;
        }
        // 获取参数
        return constantConfigs.stream()
                .filter(constantConfig -> paramCode.equals(constantConfig.getParamCode()))
                .map(ConstantConfig::getParamName)
                .findFirst()
                .orElse(StringUtils.EMPTY);
    }
}
