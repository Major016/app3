package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.CallBackRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallRecordResp;
import cn.caijiajia.collectioncore.common.vo.AiCallRecordVo;
import cn.caijiajia.collectioncore.domain.bo.AICallTaskPushBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AgentsAiCallTaskPushLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecordPush;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/14 19:55
 */

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class AiCallRecordStructMapper {

    @Mapping(target = "hangupRole", source = "exp1", qualifiedByName = "mapHangupRole")
    @Mapping(target = "communicationDesc", source = "exp4")
    public abstract AiCallRecordResp mapAiCallRecordResp(AiCallRecord aiCallRecord);

    @Mapping(target = "hangupRole", source = "exp1", qualifiedByName = "mapHangupRole")
    @Mapping(target = "communicationDesc", source = "exp4")
    public abstract AiCallRecordResp mapAiCallRecordResp2(DxAiCallRecord dxAiCallRecord);

    public abstract AICallTaskPushBo mapPushBoByAiCallRecordPush(AiCallRecordPush aiCallRecord);

    public abstract AICallTaskPushBo mapPushBoByAgentsAiCallTaskPushLog(AgentsAiCallTaskPushLog agentsAiCallTaskPushLog);

    public abstract CallBackRequest mapCallBackRequest(AiCallRecordVo aiCallRecordVo);

    @Named("mapHangupRole")
    protected String mapHangupRole(String hangupRole) {
        if ("0".equals(hangupRole)) {
            return "机器人";
        }
        if ("1".equals(hangupRole)) {
            return "客户";
        }
        return null;
    }
}
