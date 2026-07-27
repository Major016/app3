package cn.caijiajia.aresplus.application.converter.approval;

import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.domain.bo.approval.ApprovalExtraBo;
import cn.caijiajia.aresplus.domain.bo.approval.ApprovalMyRecordBo;
import cn.caijiajia.aresplus.dto.enums.ApplyCategory;
import cn.caijiajia.aresplus.dto.req.approval.ApprovalCreateReq;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalDetailResp;
import cn.caijiajia.aresplus.dto.resp.approval.ApprovalMyRecordResp;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseApplyRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseApplyRecordDistribute;
import org.mapstruct.*;

import java.util.List;
import java.util.Objects;

/**
 * ApprovalConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApprovalConverter {

    /**
     * req2PlcCaseApplyRecord
     *
     * @param req req
     * @return PlcCaseApplyRecord
     */
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "taskCode", ignore = true)
    @Mapping(target = "step", ignore = true)
    @Mapping(target = "roleId", ignore = true)
    @Mapping(target = "overdueTime", ignore = true)
    @Mapping(target = "operatorRealName", ignore = true)
    @Mapping(target = "operatorId", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "checkTime", ignore = true)
    @Mapping(target = "applyUserDynamicDeptName", ignore = true)
    @Mapping(target = "applyUserDeptName", ignore = true)
    @Mapping(target = "applyUserDeptId", ignore = true)
    @Mapping(target = "applyTime", ignore = true)
    @Mapping(target = "applyStatus", ignore = true)
    @Mapping(target = "applyRealName", ignore = true)
    @Mapping(target = "applyNo", ignore = true)
    PlcCaseApplyRecord req2PlcCaseApplyRecord(ApprovalCreateReq req);

    /**
     * ApprovalExtraBo
     *
     * @param req req
     * @return ApprovalExtraBo
     */
    @Mapping(target = "applyNo", ignore = true)
    ApprovalExtraBo req2ApprovalExtraBo(ApprovalCreateReq req);

    /**
     * myReocrdBo2Resp
     *
     * @param bo bo
     * @return ApprovalMyRecordResp
     */
    ApprovalMyRecordResp myRecordBo2Resp(ApprovalMyRecordBo bo);

    /**
     * myReocrdBo2Resp
     *
     * @param boList boList
     * @return List<ApprovalMyRecordResp>
     */
    List<ApprovalMyRecordResp> myRecordBo2Resp(List<ApprovalMyRecordBo> boList);

    /**
     * toApprovalDetailResp
     *
     * @param plcCaseApplyRecord plcCaseApplyRecord
     * @return ApprovalDetailResp
     */
    ApprovalDetailResp toApprovalDetailResp(PlcCaseApplyRecord plcCaseApplyRecord);

    /**
     * toApprovalDetailResp
     *
     * @param plcCaseApplyRecord plcCaseApplyRecord
     * @param approvalDetailResp approvalDetailResp
     */
    @AfterMapping
    default void toApprovalDetailResp(PlcCaseApplyRecord plcCaseApplyRecord, @MappingTarget ApprovalDetailResp approvalDetailResp) {
        // 审批类型
        ApplyCategory applyCategory = INameConvertEnumUtils.convertToEnum(ApplyCategory.class, plcCaseApplyRecord.getApplyCategory());
        if (Objects.nonNull(applyCategory)) {
            approvalDetailResp.setApplyCategoryDesc(applyCategory.getDesc());
        }
    }

    /**
     * toPlcCaseApplyRecordDistribute
     *
     * @param publicPlcCaseApplyRecordDistribute publicPlcCaseApplyRecordDistribute
     * @return PlcCaseApplyRecordDistribute
     */
    PlcCaseApplyRecordDistribute toPlcCaseApplyRecordDistribute(PlcCaseApplyRecordDistribute publicPlcCaseApplyRecordDistribute);
}
