package cn.caijiajia.collectionmeasure.application.service.constantconfig;

import cn.caijiajia.collectionmeasure.application.converter.ConstantConfigConverter;
import cn.caijiajia.collectionmeasure.application.manager.constantconfig.ConstantConfigManager;
import cn.caijiajia.collectionmeasure.dto.resp.QueryConstantConfigResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.ConstantConfig;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * ConstantConfigService
 *
 * @author fanwenhao
 */
@Service
public class ConstantConfigService {
    @Resource
    private ConstantConfigManager constantConfigManager;
    @Resource
    private ConstantConfigConverter constantConfigConverter;

    /**
     * 根据paramCode查询
     *
     * @param paramCode paramCode
     * @return List<QueryConstantConfigResp>
     */
    public List<QueryConstantConfigResp> queryByParentParamCode(String paramCode) {
        List<ConstantConfig> constantConfigs = constantConfigManager.queryByParentParamCode(paramCode);
        return constantConfigConverter.toQueryConstantConfigResp(constantConfigs);
    }
}
