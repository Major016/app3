package cn.caijiajia.themis.application.converter.approval;

import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.enums.ApplyStatus;
import cn.caijiajia.themis.application.utils.INameConvertEnumUtils;
import cn.caijiajia.themis.dto.req.approval.ApprovalMyRecordReq;
import cn.caijiajia.themis.dto.resp.approval.ApprovalMyRecordResp;
import org.mapstruct.*;

import java.util.List;
import java.util.Objects;

/**
 * 审批
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApprovalConverter {

    /**
     * req2Req
     *
     * @param req req
     * @return ApprovalMyRecordReq cn . caijiajia . aresplus . dto . req . approval . approval my record req
     */
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "applyCategory", ignore = true)
    @Mapping(target = "size", source = "pageSize")
    @Mapping(target = "page", source = "pageNum")
    cn.caijiajia.aresplus.dto.req.approval.ApprovalMyRecordReq req2Req(ApprovalMyRecordReq req);

    /**
     * resp2Resp
     *
     * @param respList respList
     * @return List<ApprovalMyRecordResp> list
     */
    List<ApprovalMyRecordResp> resp2Resp(List<cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp> respList);

    /**
     * Resp 2 resp after.
     *
     * @param source the source
     * @param target the target
     */
    @AfterMapping
    default void resp2RespAfter(cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp source, @MappingTarget ApprovalMyRecordResp target) {
        ApplyCategory applyCategory = INameConvertEnumUtils.convertToEnum(ApplyCategory.class, source.getApplyCategory());
        if (Objects.nonNull(applyCategory)) {
            target.setApplyCategoryDesc(applyCategory.getDesc());
        }
        ApplyStatus applyStatus = INameConvertEnumUtils.convertToEnum(ApplyStatus.class, source.getApplyStatus());
        if (Objects.nonNull(applyStatus)) {
            target.setApplyStatusDesc(applyStatus.getDesc());
        }
    }

}
