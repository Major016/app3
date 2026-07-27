package cn.fintecher.fplms.service.converter;


import cn.caijiajia.aresplus.dto.req.call.FollowupRecordReq;
import cn.fintecher.fplms.service.model.request.CaseFollowupRecordQueryRequestBase;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * CaseFollowupConverter
 *
 * @author shijianpeng
 *
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CaseFollowupConverter {

    /**
     * toFollowupRecordReq
     *
     * @param caseFollowupRecordQueryRequest caseFollowupRecordQueryRequest
     * @return FollowupRecordReq
     */
    FollowupRecordReq toFollowupRecordReq(CaseFollowupRecordQueryRequestBase caseFollowupRecordQueryRequest);

}
