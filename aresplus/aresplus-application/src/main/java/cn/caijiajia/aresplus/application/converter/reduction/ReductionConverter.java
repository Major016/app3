package cn.caijiajia.aresplus.application.converter.reduction;

import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.req.accountadjust.customer.StartWorkOrderReq;
import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryCustomerOrderInfoResp;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.dto.resp.reduction.ApplyDetailResp;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcReductionApply;
import org.mapstruct.*;

/**
 * ReductionConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ReductionConverter {

    /**
     * toAccountAdjustTrial
     *
     * @param resp resp
     * @return StartWorkOrderReq.AccountAdjustTrial
     */
    @Mapping(source = "totalLeftPrepaymentFee", target = "totalLeftEarlySettle")
    StartWorkOrderReq.AccountAdjustTrial toAccountAdjustTrial(QueryCustomerOrderInfoResp.OrderInfoResp resp);

    /**
     * toApplyDetailResp
     *
     * @param plcReductionApply plcReductionApply
     * @return ApplyDetailResp
     */
    ApplyDetailResp toApplyDetailResp(PlcReductionApply plcReductionApply);

    /**
     * 将 {@code PlcReductionApply} 的信息应用到 {@code ApplyDetailResp} 实例中。
     * 该方法通过映射的方式将 {@code plcReductionApply} 的数据更新到 {@code applyDetailResp} 实例中。
     * 适用于需要在处理完特定业务逻辑后，更新响应对象的场景。
     *
     * @param plcReductionApply 包含申请减损信息的对象。此对象的数据将被映射到 {@code applyDetailResp} 中。
     * @param applyDetailResp 需要被更新的申请详情响应对象。该对象通过使用 {@code @MappingTarget} 注解标识，
     *                        允许数据从 {@code plcReductionApply} 映射到其属性中。
     */
    @AfterMapping
    default void toApplyDetailRespAfter(PlcReductionApply plcReductionApply, @MappingTarget ApplyDetailResp applyDetailResp) {
        applyDetailResp.setAdjustExceedCode(plcReductionApply.getAdjustExceed());
        AdjustExceedEnum adjustExceedEnum = INameConvertEnumUtils.convertToEnum(AdjustExceedEnum.class, plcReductionApply.getAdjustExceed());
        applyDetailResp.setAdjustExceedDesc(adjustExceedEnum == null ? plcReductionApply.getAdjustExceed() : adjustExceedEnum.getDesc());
    }

}
