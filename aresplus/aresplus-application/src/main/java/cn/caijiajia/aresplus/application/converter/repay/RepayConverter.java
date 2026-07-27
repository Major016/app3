package cn.caijiajia.aresplus.application.converter.repay;

import cn.caijiajia.accountingoperation.common.constants.chargeup.ChargeStatusEnum;
import cn.caijiajia.accountingoperation.common.dto.AresQueryChargeDetailDto;
import cn.caijiajia.accountingoperation.common.dto.OfflineRepayPlanInfoDto;
import cn.caijiajia.accountingoperation.common.dto.OfflineReserveInfoDto;
import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.ares.*;
import cn.caijiajia.accountingoperation.common.resp.OfflineRepayReserveTrialResp;
import cn.caijiajia.accountingoperation.common.resp.ares.*;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.enjoy.EnjoyOfflineRepayTrialResp;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.application.utils.INameConvertEnumUtils;
import cn.caijiajia.aresplus.application.utils.PriceFormatUtils;
import cn.caijiajia.aresplus.application.utils.PrivacyUtil;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.OfflineRepayStatus;
import cn.caijiajia.aresplus.dto.enums.OfflineRepayBillStatus;
import cn.caijiajia.aresplus.dto.req.repay.*;
import cn.caijiajia.aresplus.dto.resp.repay.*;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * RepayConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RepayConverter {
    /**
     * toAresQueryChargeDetailsReq
     *
     * @param req source
     * @return AresQueryChargeDetailsReq
     */
    AresQueryChargeDetailsReq toAresQueryChargeDetailsReq(OfflineRepayChargeListReq req);

    /**
     * toAresQueryChargeDetailsReqAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toAresQueryChargeDetailsReqAfter(OfflineRepayChargeListReq source,
                                                  @MappingTarget AresQueryChargeDetailsReq.AresQueryChargeDetailsReqBuilder target) {
        // 转账开始日期
        Date transDateStart = source.getTransDateStart();
        if (transDateStart != null) {
            target.transDateStart(DateUtils.convert2Str(transDateStart, DateUtils.YMD));
        }
        // 转账结束日期
        Date transDateEnd = source.getTransDateEnd();
        if (transDateEnd != null) {
            target.transDateEnd(DateUtils.convert2Str(transDateEnd, DateUtils.YMD));
        }
        // 挂账开始日期
        Date chargeUpDateStart = source.getChargeUpDateStart();
        if (chargeUpDateStart != null) {
            target.chargeUpDateStart(DateUtils.convert2Str(chargeUpDateStart, DateUtils.YMD));
        }
        // 挂账结束日期
        Date chargeUpDateEnd = source.getChargeUpDateEnd();
        if (chargeUpDateEnd != null) {
            target.chargeUpDateEnd(DateUtils.convert2Str(chargeUpDateEnd, DateUtils.YMD));
        }
        // 销账开始日期
        Date chargeOffDateStart = source.getChargeOffDateStart();
        if (chargeOffDateStart != null) {
            target.chargeOffDateStart(DateUtils.convert2Str(chargeOffDateStart, DateUtils.YMD));
        }
        // 销账结束日期
        Date chargeOffDateEnd = source.getChargeOffDateEnd();
        if (chargeOffDateEnd != null) {
            target.chargeOffDateEnd(DateUtils.convert2Str(chargeOffDateEnd, DateUtils.YMD));
        }
        // 转账金额范围
        target.transMinAmount(PriceFormatUtils.getIntegerFormatValue(source.getTransAmountMin()));
        target.transMaxAmount(PriceFormatUtils.getIntegerFormatValue(source.getTransAmountMax()));
    }

    /**
     * toOfflineRepayChargeListResp
     *
     * @param chargeDetail source
     * @return OfflineRepayChargeListResp
     */
    List<OfflineRepayChargeListResp> toOfflineRepayChargeListResp(List<AresQueryChargeDetailDto> chargeDetail);

    /**
     * toOfflineRepayChargeListRespAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toOfflineRepayChargeListRespAfter(AresQueryChargeDetailDto source,
                                                   @MappingTarget OfflineRepayChargeListResp target) {
        // 摘要脱敏
        String abstr = source.getAbstr();
        target.setAbstr(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(abstr));
        // 流水备注脱敏
        String matchRemark = source.getMatchRemark();
        target.setMatchRemark(cn.caijiajia.collectionbase.util.PrivacyUtil.encryptRemark(matchRemark));
        // 付方账号内容需脱敏，只展示后4位
        String paymentAccount = source.getPaymentAccount();
        target.setPaymentAccount(PrivacyUtil.encryptBankAcct(paymentAccount));
        // 状态
        ChargeStatusEnum chargeStatusEnum = INameConvertEnumUtils.convertToEnum(ChargeStatusEnum.class, source.getStatus());
        if (chargeStatusEnum != null) {
            target.setStatusDesc(chargeStatusEnum.getDesc());
        }
        // 金额转换
        target.setTransAmount(PriceFormatUtils.transformRmb(source.getTransAmount()));
        target.setEnterAmount(PriceFormatUtils.transformRmb(source.getEnterAmount()));
        target.setRefundAmount(PriceFormatUtils.transformRmb(source.getRefundAmount()));
        target.setOverFlowAmount(PriceFormatUtils.transformRmb(source.getOverFlowAmount()));
    }

    /**
     * toQueryAresReserveInfoReq
     *
     * @param req source
     * @return QueryAresReserveInfoReq queryAresReserveInfoReq
     */
    QueryAresReserveInfoReq toQueryAresReserveInfoReq(OfflineRepayListReq req);

    /**
     * toOfflineRepayListRespAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toQueryAresReserveInfoReqAfter(OfflineRepayListReq source,
                                                @MappingTarget QueryAresReserveInfoReq.QueryAresReserveInfoReqBuilder target) {
        // 用户名
        target.userName(source.getCustomerName());
        // 预约状态
        String status = source.getStatus();
        if (StringUtils.isNotBlank(status)) {
            // 转化
            Set<String> aoReserveStatusSet = OfflineRepayStatus.getAoReserveStatusByCode(status);
            if (CollectionUtils.isEmpty(aoReserveStatusSet)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "非法的预约状态");
            }
            // 预约状态
            target.reserveStatus(new ArrayList<>(aoReserveStatusSet));
        }
    }

    /**
     * toOfflineRepayResp
     *
     * @param reserveInfoDto reserveInfoDto
     * @return OfflineRepayListResp
     */
    OfflineRepayListResp toOfflineRepayResp(OfflineReserveInfoDto reserveInfoDto);

    /**
     * toOfflineRepayListRespAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toOfflineRepayListRespAfter(OfflineReserveInfoDto source,
                                             @MappingTarget OfflineRepayListResp target) {
        // 客户姓名
        target.setCustomerName(source.getUserName());
        // 脱敏展示，仅保留后2位
        String phoneNum = source.getPhoneNum();
        target.setPhoneNum(PrivacyUtil.encryptMobile(phoneNum));
        // 状态
        String status = source.getStatus();
        // 状态转化
        OfflineRepayStatus offlineRepayStatus = OfflineRepayStatus.getOfflineRepayStatusByAoReserveStatus(status);
        if (offlineRepayStatus != null) {
            target.setStatusDesc(offlineRepayStatus.getDesc());
        }
        // 是否部分还款
        String parRepaymentFlag = source.getParRepaymentFlag();
        target.setParRepaymentFlagDesc(CommonFlag.YES.getCodeStringValue().equals(parRepaymentFlag) ?
                CommonFlag.YES.getDesc() : CommonFlag.NO.getDesc());
        // 金额转换
        target.setAmount(PriceFormatUtils.transformRmb(source.getAmount()));
        target.setRepayAmount(PriceFormatUtils.transformRmb(source.getRepayAmount()));
    }

    /**
     * toQueryReserveDetailReq
     *
     * @param req req
     * @return QueryReserveDetailReq
     */
    QueryReserveDetailReq toQueryReserveDetailReq(OfflineRepayGetReq req);

    /**
     * toOfflineRepayGetReservePlanInfo
     *
     * @param reservePlanInfoDtoList reservePlanInfoDtoList
     * @return OfflineRepayGetResp.ReservePlanInfo
     */
    List<OfflineRepayGetResp.ReservePlanInfo> toOfflineRepayGetReservePlanInfo(List<ReservePlanInfoDto> reservePlanInfoDtoList);

    /**
     * toOfflineRepayGetReservePlanInfoAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toOfflineRepayGetReservePlanInfoAfter(ReservePlanInfoDto source,
                                                       @MappingTarget OfflineRepayGetResp.ReservePlanInfo target) {
        // 金额转换
        target.setRepayAmount(PriceFormatUtils.transformRmb(source.getRepayAmount()));
        target.setAmount(PriceFormatUtils.transformRmb(source.getAmount()));
    }

    /**
     * toQueryOrderInfoReq
     *
     * @param req req
     * @return QueryOrderInfoReq
     */
    @Mapping(source = "caseNumber", target = "customerNo")
    QueryOrderInfoReq toQueryOrderInfoReq(OfflineRepayOrderGetReq req);

    /**
     * toOfflineRepayOrderGetPlanInfo
     *
     * @param planInfoDtoList planInfoDtoList
     * @return List<OfflineRepayOrderGetResp.PlanInfoDto>
     */
    List<OfflineRepayOrderGetResp.PlanInfo> toOfflineRepayOrderGetPlanInfo(List<OfflineRepayPlanInfoDto> planInfoDtoList);

    /**
     * toOfflineRepayOrderGetPlanInfoAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toOfflineRepayOrderGetPlanInfoAfter(OfflineRepayPlanInfoDto source,
                                                     @MappingTarget OfflineRepayOrderGetResp.PlanInfo target) {
        // 状态
        StageOrderStatus stageOrderStatus = INameConvertEnumUtils.convertToEnum(StageOrderStatus.class, source.getStatus());
        if (stageOrderStatus != null) {
            target.setStatusDesc(stageOrderStatus.getDescribe());
        }
        // 还款日期
        target.setRepayDate(source.getRepaymentDate());
        // 金额转换
        target.setLeftAmount(PriceFormatUtils.transformRmb(source.getLeftAmount()));
    }

    /**
     * toQueryEnjoyOrderReq
     *
     * @param req req
     * @return QueryEnjoyOrderReq
     */
    @Mapping(source = "caseNumber", target = "customerNo")
    QueryEnjoyOrderReq toQueryEnjoyOrderReq(OfflineRepayEnjoyGetReq req);

    /**
     * toOfflineRepayEnjoyGetEnjoyInfo
     *
     * @param enjoyInfoList enjoyInfoList
     * @return List<OfflineRepayEnjoyGetResp.EnjoyInfo>
     */
    List<OfflineRepayEnjoyGetResp.EnjoyInfo> toOfflineRepayEnjoyGetEnjoyInfo(List<QueryEnjoyOrderResp.EnjoyInfo> enjoyInfoList);

    /**
     * toOfflineRepayEnjoyGetEnjoyInfoAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toOfflineRepayEnjoyGetEnjoyInfoAfter(QueryEnjoyOrderResp.EnjoyInfo source,
                                                      @MappingTarget OfflineRepayEnjoyGetResp.EnjoyInfo target) {
        // 状态
        OfflineRepayBillStatus offlineRepayBillStatus = INameConvertEnumUtils.convertToEnum(OfflineRepayBillStatus.class, source.getStatus());
        if (offlineRepayBillStatus != null) {
            target.setStatusDesc(offlineRepayBillStatus.getDesc());
        }
        // 金额转换
        target.setLeftAmount(PriceFormatUtils.transformRmb(source.getLeftAmount()));
    }

    /**
     * toAresOfflineRepayTrialReq
     *
     * @param req req
     * @return AresOfflineRepayTrialReq
     */
    @Mapping(source = "planInfos", target = "trialPlanInfoList")
    AresOfflineRepayTrialReq toAresOfflineRepayTrialReq(OfflineRepayOrderTrialReq req);

    /**
     * toOfflineRepayOrderTrialPlanInfo
     *
     * @param trialResultPlanInfoList trialResultPlanInfoList
     * @return List<OfflineRepayOrderTrialResp.PlanInfo>
     */
    List<OfflineRepayOrderTrialResp.PlanInfo> toOfflineRepayOrderTrialPlanInfo(List<OfflineRepayReserveTrialResp.TrialResultPlanInfo> trialResultPlanInfoList);

    /**
     * toOfflineRepayOrderTrialPlanInfoAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toOfflineRepayOrderTrialPlanInfoAfter(OfflineRepayReserveTrialResp.TrialResultPlanInfo source,
                                                       @MappingTarget OfflineRepayOrderTrialResp.PlanInfo target) {
        // 金额转换
        target.setLeftAmount(PriceFormatUtils.transformRmb(source.getLeftAmount()));
        target.setRepayAmount(PriceFormatUtils.transformRmb(source.getRepayAmount()));
    }

    /**
     * toOfflineRepayEnjoyTrialEnjoyInfo
     *
     * @param enjoyOfflineRepayTrialRespList enjoyOfflineRepayTrialRespList
     * @return List<OfflineRepayEnjoyTrialResp.EnjoyInfo>
     */
    List<OfflineRepayEnjoyTrialResp.EnjoyInfo> toOfflineRepayEnjoyTrialEnjoyInfo(List<EnjoyOfflineRepayTrialResp> enjoyOfflineRepayTrialRespList);

    /**
     * toOfflineRepayEnjoyTrialEnjoyInfoAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toOfflineRepayEnjoyTrialEnjoyInfoAfter(EnjoyOfflineRepayTrialResp source,
                                                        @MappingTarget OfflineRepayEnjoyTrialResp.EnjoyInfo target) {
        // 金额转换
        target.setRepayAmount(PriceFormatUtils.transformRmb(source.getRepayAmount()));
    }

    /**
     * toSaveReserveInfoReq
     *
     * @param req source
     * @return SaveReserveInfoReq
     */
    SaveReserveInfoReq toSaveReserveInfoReq(OfflineRepayApplyOrderReq req);

    /**
     * toSaveReserveInfoReqAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toSaveReserveInfoReqAfter(OfflineRepayApplyOrderReq source,
                                           @MappingTarget SaveReserveInfoReq.SaveReserveInfoReqBuilder target) {
        // 金额转换
        target.amount(PriceFormatUtils.getIntegerFormatValue(source.getLeftAmount()));
        target.repayAmount(PriceFormatUtils.getIntegerFormatValue(source.getRepayAmount()));
    }

    /**
     * toSaveReserveInfoPlanInfo
     *
     * @param planInfos planInfos
     * @return List<ReservePlanInfoDto>
     */
    List<ReservePlanInfoDto> toSaveReserveInfoPlanInfo(List<OfflineRepayApplyOrderReq.PlanInfo> planInfos);

    /**
     * toSaveReserveInfoPlanInfoAfter
     *
     * @param source source
     * @param target target
     */
    @AfterMapping
    default void toSaveReserveInfoPlanInfoAfter(OfflineRepayApplyOrderReq.PlanInfo source,
                                                @MappingTarget ReservePlanInfoDto.ReservePlanInfoDtoBuilder target) {
        // 金额转换
        target.amount(PriceFormatUtils.getIntegerFormatValue(source.getLeftAmount()));
        target.repayAmount(PriceFormatUtils.getIntegerFormatValue(source.getRepayAmount()));
    }

    /**
     * toOfflineRepayApplyResultResp
     *
     * @param saveReserveInfo saveReserveInfo
     * @return OfflineRepayApplyResultResp
     */
    OfflineRepayApplyResultResp toOfflineRepayApplyResultResp(SaveReserveInfoResp saveReserveInfo);

    /**
     * toAresUpdateReserveInfoReq
     *
     * @param req req
     * @return AresUpdateReserveInfoReq
     */
    AresUpdateReserveInfoReq toAresUpdateReserveInfoReq(OfflineRepayCancelReq req);

}