package cn.caijiajia.collectioncore.dataintegration.service;

import cn.caijiajia.collectioncore.common.resp.dataintegration.DataIntegrationTemplateResp;
import cn.caijiajia.collectioncore.dataintegration.mapper.DataIntegrationTemplateMapper;
import cn.caijiajia.collectioncore.dataintegration.pojo.bo.DataIntegrationTemplate;
import cn.caijiajia.collectioncore.dataintegration.structmap.DataIntegrationStructMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 数据集成服务
 *
 * @author zengfan
 * @date 2024/10/21
 */
@Service
@Slf4j
public class DataIntegrationService {

    @Autowired
    private DataIntegrationTemplateMapper dataIntegrationTemplateMapper;

    @Autowired
    private DataIntegrationStructMapper dataIntegrationStructMapper;

    /**
     * 获取数据集成模板
     *
     * @param context 上下文
     * @return {@link DataIntegrationTemplateResp }
     */
    public List<DataIntegrationTemplateResp> queryAvailableTemplateListByContext(String context) {
        if (StringUtils.isBlank(context)) {
            log.warn("查询数据组合模版列表 - 应用名为空");
            return Collections.emptyList();
        }
        Condition<DataIntegrationTemplate> condition = new Condition<>(DataIntegrationTemplate.class);
        condition.and().andEqual(DataIntegrationTemplate::getContext, context)
                .andEqual(DataIntegrationTemplate::getStatus, 1)
                .andEqual(DataIntegrationTemplate::getDeletedFlag, 0);
        List<DataIntegrationTemplate> templateList = dataIntegrationTemplateMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(templateList)) {
            log.warn("查询应用{}有效数据组合模版列表为空", context);
            return Collections.emptyList();
        }

        return templateList.stream()
                .map(e -> dataIntegrationStructMapper.toDataIntegrationTemplateResp(e))
                .collect(Collectors.toList());
    }

    /**
     * 按键查询可用模板
     *
     * @param tmpKey 模版key
     * @return {@link DataIntegrationTemplateResp }
     */
    public DataIntegrationTemplateResp queryAvailableTemplateByKey(String tmpKey) {
        if (StringUtils.isBlank(tmpKey)) {
            log.warn("查询数据组合模版列表 - 模版为空");
            return null;
        }
        Condition<DataIntegrationTemplate> condition = new Condition<>(DataIntegrationTemplate.class);
        condition.and().andEqual(DataIntegrationTemplate::getTemplateKey, tmpKey)
                .andEqual(DataIntegrationTemplate::getStatus, 1)
                .andEqual(DataIntegrationTemplate::getDeletedFlag, 0);
        Hints<DataIntegrationTemplate> hints = new Hints<>();
        hints.addSort(DataIntegrationTemplate::getVersion, Direction.DESC);
        hints.limit(1);
        List<DataIntegrationTemplate> templates = dataIntegrationTemplateMapper.findAllByConditionHints(condition, hints);
        return !CollectionUtils.isEmpty(templates) ? dataIntegrationStructMapper.toDataIntegrationTemplateResp(templates.get(0)) : null;
    }
}
