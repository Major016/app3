package cn.caijiajia.collectioncore.config.structmap.aisms;

import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateAddRequest;
import cn.caijiajia.collectioncore.common.req.aisms.AiSmsStrategyTemplateEditRequest;
import cn.caijiajia.collectioncore.common.resp.aisms.AiSmsStrategyTemplateResp;
import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsStrategyTemplate;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * 交互式短信策略模板映射类
 * @author pengfeng
 * @version 1.0
 * @date 2024/4/22 16:04
 */

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class AiSmsStrategyTemplateStructMapper {

    /**
     * 添加短信策略模板类转换
     * @param addRequest 请求参数
     * @return 短信策略模板类
     */
    public abstract AiSmsStrategyTemplate mapStrategyTemplateBo(AiSmsStrategyTemplateAddRequest addRequest);

    /**
     * 编辑短信策略模板类转换
     * @param editRequest 请求参数
     * @return 短信策略模板类
     */
    public abstract AiSmsStrategyTemplate mapStrategyTemplateUpdateBo(AiSmsStrategyTemplateEditRequest editRequest);

    /**
     * 编辑短信策略响应类类转换
     * @param aiSmsStrategyTemplate 交互式短信模板
     * @return 短信策略模板响应类
     */
    public abstract AiSmsStrategyTemplateResp mapStrategyTemplateResp(AiSmsStrategyTemplate aiSmsStrategyTemplate);

}
