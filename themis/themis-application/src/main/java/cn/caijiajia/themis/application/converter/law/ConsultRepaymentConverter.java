package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.application.utils.BigDecimalUtil;
import cn.caijiajia.themis.domain.constant.Constants;
import cn.caijiajia.themis.domain.enums.ConsultRepayStatusEnum;
import cn.caijiajia.themis.domain.law.ConsultRepaymentExportBO;
import cn.caijiajia.themis.domain.law.ConsultRepaymentRealTimeDebtInfoBO;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentAutoCalculateResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentDetailResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentPageResp;
import cn.caijiajia.themis.dto.resp.law.ConsultRepaymentResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.ConsultRepayment;
import cn.caijiajia.themis.infrastructure.themis.pojo.ConsultRepaymentDetail;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.util.List;


/**
 * The interface Consult repayment converter.
 *
 * @author andone1024
 */
@Mapper(builder = @Builder(disableBuilder = true), componentModel = MappingConstants.ComponentModel.SPRING)
public interface ConsultRepaymentConverter {


    /**
     * To consult repayment page resp consult repayment page resp.
     *
     * @param consultRepayment the consult repayment
     * @return the consult repayment page resp
     */
    ConsultRepaymentPageResp toConsultRepaymentPageResp(ConsultRepayment  consultRepayment);

    /**
     * To case consult detail resp consult repayment resp.
     *
     * @param consultRepayment the consult repayment
     * @return the consult repayment resp
     */
    ConsultRepaymentResp toCaseConsultDetailResp(ConsultRepayment  consultRepayment);

    /**
     * To consult repayment detail resp consult repayment detail resp.
     *
     * @param consultRepayment the consult repayment
     * @return the consult repayment detail resp
     */
    @Mapping(target = "detailId", source = "id")
    ConsultRepaymentDetailResp toConsultRepaymentDetailResp(ConsultRepaymentDetail consultRepayment);

    /**
     * toConsultRepaymentDetailResp
     *
     * @param consultRepaymentDetailList consultRepaymentDetailList
     * @return List<ConsultRepaymentDetailResp> list
     */
    List<ConsultRepaymentDetailResp> toConsultRepaymentDetailResp(List<ConsultRepaymentDetail> consultRepaymentDetailList);

    /**
     * To auto calculate resp consult repayment auto calculate resp.
     *
     * @param consultRepaymentRealTimeDebtInfoBO the consult repayment real time debt info bo
     * @return the consult repayment auto calculate resp
     */
    ConsultRepaymentAutoCalculateResp toAutoCalculateResp(ConsultRepaymentRealTimeDebtInfoBO consultRepaymentRealTimeDebtInfoBO);

    /**
     * consultRepayment2ConsultRepaymentExportBo
     *
     * @param consultRepayment consultRepayment
     * @return ConsultRepaymentExportBO
     */
    ConsultRepaymentExportBO consultRepayment2ConsultRepaymentExportBo(ConsultRepayment consultRepayment);

    /**
     * toConsultRepaymentDetailRespAfter
     *
     * @param consultRepaymentDetail     consultRepaymentDetail
     * @param consultRepaymentDetailResp consultRepaymentDetailResp
     */
    @AfterMapping
    default void toConsultRepaymentDetailRespAfter(ConsultRepaymentDetail consultRepaymentDetail, @MappingTarget ConsultRepaymentDetailResp consultRepaymentDetailResp) {
        consultRepaymentDetailResp.setRepayStatusDesc(ConsultRepayStatusEnum.getDescByCode(consultRepaymentDetail.getRepayStatus()));
    }

    /**
     * consultRepayment2ConsultRepaymentExportBoAfter
     *
     * @param consultRepayment consultRepayment
     * @param consultRepaymentExportBO consultRepaymentExportBO
     */
    @AfterMapping
    default void consultRepayment2ConsultRepaymentExportBoAfter(ConsultRepayment consultRepayment, @MappingTarget ConsultRepaymentExportBO consultRepaymentExportBO) {
        BigDecimal consultAmtProportion = consultRepayment.getConsultAmtProportion();
        if (consultAmtProportion != null) {
            // 比例展示
            String consultAmtProportionStr = BigDecimalUtil.getString(consultAmtProportion.multiply(BigDecimalUtil.ONE_HUNDRED)) + Constants.LIKE;
            consultRepaymentExportBO.setConsultAmtProportionStr(consultAmtProportionStr);
        }
    }
}
