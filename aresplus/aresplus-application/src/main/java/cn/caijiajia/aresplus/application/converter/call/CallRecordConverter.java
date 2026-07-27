package cn.caijiajia.aresplus.application.converter.call;

import cn.caijiajia.aresplus.domain.bo.call.CaseFollowupRecordBo;
import cn.caijiajia.aresplus.domain.vo.call.AiAutoRecordQueryVo;
import cn.caijiajia.aresplus.dto.req.call.FollowupRecordReq;
import cn.caijiajia.aresplus.dto.resp.call.FollowupQueryResp;
import cn.caijiajia.aresplus.dto.vo.caseinfo.FollowupAttributeVO;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCallRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseFollowupAttribute;
import cn.caijiajia.collectioncore.domain.bo.WorkPhoneCallRecordResultMsg;
import org.mapstruct.*;

import java.util.List;

/**
 * CallRecordConverter
 * @desc
 * @author Vinson
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CallRecordConverter {

    /**
     * 转换
     * @param req FollowupRecordReq
     * @return AiAutoRecordQueryVo
     */
    @Mapping(target = "phoneCode", ignore = true)
    AiAutoRecordQueryVo toAiAutoRecordQueryVo(FollowupRecordReq req);

    /**
     * 转换
     * @param bo bo
     * @return AiAutoRecordQueryResp
     */
    FollowupQueryResp toAiAutoRecordQueryResp(CaseFollowupRecordBo bo);

    /**
     * 映射
     * @param msg WorkPhoneCallRecordResultMsg
     * @return PlcCallRecord
     */
    @Mapping(source = "externalCallId",target = "callUuid")
    @Mapping(target = "ringingResult", ignore = true)
    PlcCallRecord toPlcCallRecord(WorkPhoneCallRecordResultMsg msg);

    /**
     * toFollowupAttributeVO
     *
     * @param plcCaseFollowupAttributeList plcCaseFollowupAttributeList
     * @return List<FollowupAttributeVO>
     */
    List<FollowupAttributeVO> toFollowupAttributeVO(List<PlcCaseFollowupAttribute> plcCaseFollowupAttributeList);

}
