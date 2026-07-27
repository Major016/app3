package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistConfigAddRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistConfigQueryRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistConfigUpdateRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistQueueRequest;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistConfigCopyResponse;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistConfigGetResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.AiAssistConfigQuery;
import cn.caijiajia.aresplus.infrastructure.pojo.AiAssistQueueQuery;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAiAssistConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * ai辅助转换
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlcAiAssistConfigConverter {

    /**
     * 根据给定的PLC人工智能辅助配置，获取相应的配置响应信息。
     *
     * @param config PlcAiAssistConfig对象，包含需要获取配置信息的PLC人工智能辅助配置参数。
     * @return AiAssistConfigGetResponse对象，包含从PLC人工智能辅助配置中获取到的响应信息。
     */
    AiAssistConfigGetResponse plcAiAssistConfig2Get(PlcAiAssistConfig config);
    /**
     * 将PLC人工智能辅助配置进行复制的操作。
     * 该方法接收一个PLC人工智能辅助配置对象，并返回一个复制后的配置对象。
     *
     * @param config 配置参数，类型为PlcAiAssistConfig，代表待复制的原始配置。
     * @return 返回一个AiAssistConfigCopyResponse对象，包含复制后的配置信息。
     */
    AiAssistConfigCopyResponse plcAiAssistConfig2Copy(PlcAiAssistConfig config);
    /**
     * 将AI辅助配置查询请求转换为查询对象。
     *
     * @param request AI辅助配置查询请求，包含查询所需的全部参数。
     * @return AiAssistConfigQuery 返回一个AI辅助配置的查询对象，该对象可用于执行具体的查询操作。
     */
    AiAssistConfigQuery aiAssistConfigQueryRequest2Query(AiAssistConfigQueryRequest request);
    /**
     * 将AI辅助配置添加请求转换为配置对象。
     *
     * @param request AI辅助配置的添加请求，包含所需的配置信息。
     * @return 转换后的AI辅助配置对象，用于进一步的处理或存储。
     */
    PlcAiAssistConfig aiAssistConfigAddRequest2Config(AiAssistConfigAddRequest request);
    /**
     * 将AI辅助配置更新请求转换为AI辅助配置。
     *
     * @param request AI辅助配置的更新请求对象，包含了需要更新的配置信息。
     * @return 返回更新后的AI辅助配置对象。
     */
    PlcAiAssistConfig aiAssistConfigUpdateRequest2Config(AiAssistConfigUpdateRequest request);
    /**
     * 根据AiAssist队列请求转换为查询。
     *
     * @param request AiAssist队列的请求参数，包含需要查询的队列信息。
     * @return AiAssistQueueQuery对象，封装了根据请求参数生成的查询条件。
     */
    AiAssistQueueQuery aiAssistQueueQuery2Query(AiAssistQueueRequest request);



}
