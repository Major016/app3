package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistCaseInfoVo;
import cn.caijiajia.aresplus.domain.vo.aiassist.AiAssistStrategyVo;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistQueueRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistStrategyAddRequest;
import cn.caijiajia.aresplus.dto.req.aiassist.AiAssistStrategyUpdateRequest;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistOperateStrategyResponse;
import cn.caijiajia.aresplus.dto.resp.aiassist.AiAssistStrategyCopyResponse;
import cn.caijiajia.aresplus.infrastructure.pojo.AiAssistQueueQuery;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAiAssistStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * ai辅助策略转换
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PlcAiAssistStrategyConverter {
    /**
     * 将PLC人工智能辅助策略列表转换为AI辅助策略视图对象列表。
     *
     * @param list 一个包含PLC人工智能辅助策略的列表。
     * @return 返回一个转换后的AI辅助策略视图对象列表。
     */
    List<AiAssistStrategyVo> aiAssistQueueQuery2vos(List<PlcAiAssistStrategy> list);
    /**
     * 将AI辅助策略添加请求转换为PLC（可编程逻辑控制器）可用的辅助策略。
     *
     * @param aiAssistStrategyAddRequest AI辅助策略的添加请求对象，包含了要添加的策略的详细信息。
     * @return 转换后的PLC AI辅助策略对象，供PLC使用以执行相应的辅助操作。
     */
    PlcAiAssistStrategy aiAssistStrategyAddRequest2Plc(AiAssistStrategyAddRequest aiAssistStrategyAddRequest);
    /**
     * 将PLC人工智能辅助策略对象转换为策略视图对象。
     *
     * @param plcAiAssistStrategy PlcAiAssistStrategy对象，表示一个PLC人工智能辅助策略实例。
     * @return AiAssistStrategyVo对象，表示转换后的人工智能辅助策略视图对象。
     */
    AiAssistStrategyVo plcAiAssistStrategy2Vo(PlcAiAssistStrategy plcAiAssistStrategy);
    /**
     * 将AI辅助策略更新请求转换为PLC的AI辅助策略。
     *
     * @param aiAssistStrategyUpdateRequest AI辅助策略的更新请求对象，包含了需要更新的策略信息。
     * @return 转换后的PLC AI辅助策略对象，供PLC设备使用。
     */
    PlcAiAssistStrategy aiAssistStrategyUpdateRequest2Plc(AiAssistStrategyUpdateRequest aiAssistStrategyUpdateRequest);
    /**
     * 将PLC人工智能辅助策略进行复制的操作。
     *
     * @param plcAiAssistStrategy 需要被复制的PLC人工智能辅助策略对象。该对象包含了待复制的策略配置信息。
     * @return 返回一个新的PLC人工智能辅助策略对象，它是输入对象的深拷贝。
     */
    AiAssistStrategyCopyResponse  plcAiAssistStrategy2Copy(PlcAiAssistStrategy plcAiAssistStrategy);
    /**
     * 将AiAssistCaseInfoVo列表转换为AiAssistOperateStrategyResponse列表。
     *
     * @param aiAssistCaseInfoVos 一个包含AiAssistCaseInfoVo对象的列表，表示AI辅助案例的信息集合。
     * @return 返回一个包含AiAssistOperateStrategyResponse对象的列表，表示经过处理后的策略响应集合。
     */
    List<AiAssistOperateStrategyResponse> aiAssistCaseInfoVos2Responses(List<AiAssistCaseInfoVo> aiAssistCaseInfoVos);
}
