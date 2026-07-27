package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.AiCallSendGetwayRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallSendGetWayResp;
import cn.caijiajia.robotdispatcher.common.req.SingleImportReq;
import cn.caijiajia.robotdispatcher.common.resp.SingleImportResp;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.HashMap;
import java.util.Map;

/**
 * RobotDispatcher 对象映射器
 * 用于 collectioncore 与 robotdispatcher 之间的对象转换
 *
 * @author auto-generated
 * @date 2026/02/28
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class RobotDispatcherMapper {

    /**
     * 将 AiCallSendGetwayRequest 转换为 SingleImportReq
     *
     * @param aiCallSendGetwayRequest AI外呼发送网关请求
     * @return 单条导入请求
     */
    public abstract SingleImportReq toSingleImportReq(AiCallSendGetwayRequest aiCallSendGetwayRequest);

    /**
     * 将 SingleImportResp 转换为 AiCallSendGetWayResp
     *
     * @param singleImportResp 单条导入响应
     * @return AI外呼发送网关响应
     */
    public abstract AiCallSendGetWayResp toAiCallSendGetWayResp(SingleImportResp singleImportResp);

    /**
     * 将 robotdispatcher 的 AiCallRecordVo 转换为 collectioncore 的 AiCallRecordVo
     *
     * @param source robotdispatcher 的 AiCallRecordVo
     * @return collectioncore 的 AiCallRecordVo
     */
    public abstract cn.caijiajia.collectioncore.common.vo.AiCallRecordVo toAiCallRecordVo(
            cn.caijiajia.robotdispatcher.common.vo.AiCallRecord source);

    /**
     * 将 Map<String, Object> 转换为 Map<String, String>
     * 用于 ttsChannelProperties 字段的映射
     *
     * @param value 源 Map
     * @return 转换后的 Map
     */
    protected Map<String, String> map(Map<String, Object> value) {
        if (value == null) {
            return null;
        }
        Map<String, String> result = new HashMap<>(value.size());
        for (Map.Entry<String, Object> entry : value.entrySet()) {
            if (entry.getValue() != null) {
                result.put(entry.getKey(), entry.getValue().toString());
            } else {
                result.put(entry.getKey(), null);
            }
        }
        return result;
    }

}
