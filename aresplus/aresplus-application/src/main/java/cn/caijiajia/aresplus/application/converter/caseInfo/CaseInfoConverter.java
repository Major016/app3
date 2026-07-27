package cn.caijiajia.aresplus.application.converter.caseInfo;

import cn.caijiajia.aresplus.application.utils.BigDecimalUtil;
import cn.caijiajia.aresplus.application.utils.PriceFormatUtils;
import cn.caijiajia.aresplus.domain.bo.caseinfo.*;
import cn.caijiajia.aresplus.domain.vo.caseinfo.MedAllCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.MedPersonalCaseInfoQueryVo;
import cn.caijiajia.aresplus.domain.vo.caseinfo.MedTeamCaseInfoQueryVo;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedAllCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedNextCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedPersonalCasePoolReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.MedTeamCasePoolReq;
import cn.caijiajia.aresplus.dto.resp.caseinfo.*;
import cn.caijiajia.aresplus.dto.resp.med.HistoryMedCaseInfoResp;
import cn.caijiajia.aresplus.dto.resp.synthesize.SynthesizeQueryResp;
import cn.caijiajia.aresplus.infrastructure.es.pojo.EsCaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.MedCaseInfo;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.enums.MedCaseStatus;
import cn.caijiajia.collectionbase.enums.MediateStatus;
import cn.hutool.core.date.DateUtil;
import org.mapstruct.*;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

/**
 * CaseInfoConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CaseInfoConverter {

    /**
     * toTelPersonalCasePoolResponse
     *
     * @param telPersonalCasePoolResultBo telPersonalCasePoolResultBo
     * @return TelPersonalCasePoolResponse tel personal case pool response
     */
    TelPersonalCasePoolResponse toTelPersonalCasePoolResponse(TelPersonalCasePoolResultBo telPersonalCasePoolResultBo);

    /**
     * toTelTeamCasePoolResultBo
     *
     * @param telTeamCasePoolResultBo telTeamCasePoolResultBo
     * @return TelTeamCasePoolResponse tel team case pool response
     */
    TelTeamCasePoolResponse toTelTeamCasePoolResultBo(TelTeamCasePoolResultBo telTeamCasePoolResultBo);

    /**
     * toHistoryMedCaseInfoResp
     *
     * @param medCaseInfo medCaseInfo
     * @return HistoryMedCaseInfoResp history med case info resp
     */
    HistoryMedCaseInfoResp toHistoryMedCaseInfoResp(MedCaseInfo medCaseInfo);

    /**
     * toMedCaseInfoDataBo
     *
     * @param medCaseInfo medCaseInfo
     * @return MedCaseInfoDataBo med case info data bo
     */
    @Mapping(target = "medMoney", ignore = true)
    @Mapping(source = "medMoney", target = "DBMedMoney")
    MedCaseInfoDataBo toMedCaseInfoDataBo(MedCaseInfo medCaseInfo);

    /**
     * toTelPersonalCasePoolResponse
     *
     * @param telPersonalCasePoolResultBo telPersonalCasePoolResultBo
     * @return List<TelPersonalCasePoolResponse> list
     */
    List<TelPersonalCasePoolResponse> toTelPersonalCasePoolResponse(List<TelPersonalCasePoolResultBo> telPersonalCasePoolResultBo);

    /**
     * toTelTeamCasePoolResultBo
     *
     * @param telTeamCasePoolResultBo telTeamCasePoolResultBo
     * @return List<TelTeamCasePoolResponse> list
     */
    List<TelTeamCasePoolResponse> toTelTeamCasePoolResultBo(List<TelTeamCasePoolResultBo> telTeamCasePoolResultBo);

    /**
     * 将CaseInfo列表转换为CaseInfoModel的链表。
     *
     * @param caseInfoList 要转换的CaseInfo对象的列表。
     * @return 转换后的CaseInfoModel对象的链表 。
     */
    LinkedList<CaseInfoModel> toCaseInfoModelList(List<CaseInfo> caseInfoList);

    /**
     * 将CaseInfoModel列表转换为CaseInfo链表。
     *
     * @param caseInfoList 一个包含CaseInfoModel对象的列表，这些对象将被转换成CaseInfo对象。
     * @return 返回一个LinkedList<CaseInfo> ，包含根据输入列表创建的CaseInfo对象。
     */
    LinkedList<CaseInfo> toCaseInfoList(List<CaseInfoModel> caseInfoList);

    /**
     * 将MedCaseInfo列表转换为HistoryMedCaseInfoResp的列表。
     *
     * @param medCaseInfoList 要转换的MedCaseInfo对象的列表。
     * @return 转换后的HistoryMedCaseInfoResp对象的列表 。
     */
    List<HistoryMedCaseInfoResp> toHistoryMedCaseInfoResp(List<MedCaseInfo> medCaseInfoList);

    /**
     * toHistoryMedCaseInfoRespAfter
     *
     * @param medCaseInfo            medCaseInfo
     * @param historyMedCaseInfoResp historyMedCaseInfoResp
     */
    @AfterMapping
    default void toHistoryMedCaseInfoRespAfter(MedCaseInfo medCaseInfo, @MappingTarget HistoryMedCaseInfoResp historyMedCaseInfoResp) {
        //案件状态
        MedCaseStatus medCaseStatus = MedCaseStatus.getByCode(medCaseInfo.getCaseStatus());
        if(Objects.nonNull(medCaseStatus)){
            historyMedCaseInfoResp.setCaseStatusDesc(medCaseStatus.getDesc());
        }
        MediateStatus mediateStatus = MediateStatus.getByCode(medCaseInfo.getMedStatus());
        if(Objects.nonNull(mediateStatus)){
            historyMedCaseInfoResp.setMedStatusDesc(mediateStatus.getDesc());
        }
    }

    /**
     * To med case info data bo after.
     *
     * @param medCaseInfo       the med case info
     * @param medCaseInfoDataBo the med case info data bo
     */
    @AfterMapping
    default void toMedCaseInfoDataBoAfter(MedCaseInfo medCaseInfo, @MappingTarget MedCaseInfoDataBo medCaseInfoDataBo) {
        if(Objects.nonNull(medCaseInfo.getMedMoney())){
            medCaseInfoDataBo.setMedMoney(BigDecimalUtil.toYuan(medCaseInfo.getMedMoney()).toString());
        }
        Date medFilingDate = medCaseInfo.getMedFilingDate();
        if(Objects.nonNull(medFilingDate)){
            medCaseInfoDataBo.setMedFilingDateFormat(DateUtil.format(medFilingDate, "yyyy-MM-dd"));
        }
    }

    /**
     * toMedPersonalCaseInfoQueryVo
     *
     * @param req req
     * @return MedPersonalCaseInfoQueryVo
     */
    @Mapping(target = "overdueStatus", ignore = true)
    @Mapping(target = "customerName", ignore = true)
    @Mapping(source = "customerName", target = "customerNameEq")
    MedPersonalCaseInfoQueryVo toMedPersonalCaseInfoQueryVo(MedPersonalCasePoolReq req);

    /**
     * toMedPersonalCaseInfoQueryVoAfter
     *
     * @param req     req
     * @param queryVo queryVo
     */
    @AfterMapping
    default void toMedPersonalCaseInfoQueryVoAfter(MedPersonalCasePoolReq req,
                                                   @MappingTarget MedPersonalCaseInfoQueryVo queryVo) {
        // 转换金额
        queryVo.setMedMoneyMin(PriceFormatUtils.multiplyHundred(req.getMedMoneyMin()));
        queryVo.setMedMoneyMax(PriceFormatUtils.multiplyHundred(req.getMedMoneyMax()));
    }

    /**
     * toMedPersonalCasePoolResp
     *
     * @param medPersonalCasePoolResultBo medPersonalCasePoolResultBo
     * @return MedPersonalCasePoolResp
     */
    MedPersonalCasePoolResp toMedPersonalCasePoolResp(MedPersonalCasePoolResultBo medPersonalCasePoolResultBo);

    /**
     * toMedPersonalCasePoolRespAfter
     *
     * @param resultBo resultBo
     * @param resp     resp
     */
    @AfterMapping
    default void toMedPersonalCasePoolRespAfter(MedPersonalCasePoolResultBo resultBo,
                                                @MappingTarget MedPersonalCasePoolResp resp) {
        // 转换金额
        resp.setMedMoney(PriceFormatUtils.transformRmbByBigDecimal(resultBo.getMedMoney()));
        resp.setTodayMoney(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTodayMoney()));
        resp.setTotalOverdueAmount(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTotalOverdueAmount()));
        resp.setTotalUnpaidPrincipal(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTotalUnpaidPrincipal()));
        // 转换案件状态
        resp.setCaseStatusDesc(MedCaseStatus.getDescByCode(resultBo.getCaseStatus()));
    }

    /**
     * toMedTeamCaseInfoQueryVo
     *
     * @param req req
     * @return MedTeamCaseInfoQueryVo
     */
    @Mapping(target = "overdueStatus", ignore = true)
    @Mapping(target = "customerName", ignore = true)
    @Mapping(source = "customerName", target = "customerNameEq")
    MedTeamCaseInfoQueryVo toMedTeamCaseInfoQueryVo(MedTeamCasePoolReq req);

    /**
     * toMedTeamCaseInfoQueryVoAfter
     *
     * @param req     req
     * @param queryVo queryVo
     */
    @AfterMapping
    default void toMedTeamCaseInfoQueryVoAfter(MedTeamCasePoolReq req,
                                               @MappingTarget MedTeamCaseInfoQueryVo queryVo) {
        // 转换金额
        queryVo.setMedMoneyMin(PriceFormatUtils.multiplyHundred(req.getMedMoneyMin()));
        queryVo.setMedMoneyMax(PriceFormatUtils.multiplyHundred(req.getMedMoneyMax()));
    }

    /**
     * toMedTeamCasePoolResp
     *
     * @param resultBo resultBo
     * @return resp
     */
    MedTeamCasePoolResp toMedTeamCasePoolResp(MedTeamCasePoolResultBo resultBo);

    /**
     * toMedTeamCasePoolRespAfter
     *
     * @param resultBo resultBo
     * @param resp     resp
     */
    @AfterMapping
    default void toMedTeamCasePoolRespAfter(MedTeamCasePoolResultBo resultBo,
                                            @MappingTarget MedTeamCasePoolResp resp) {
        // 转换金额
        resp.setMedMoney(PriceFormatUtils.transformRmbByBigDecimal(resultBo.getMedMoney()));
        resp.setTodayMoney(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTodayMoney()));
        resp.setTotalOverdueAmount(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTotalOverdueAmount()));
        resp.setTotalUnpaidPrincipal(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTotalUnpaidPrincipal()));
        // 转换案件状态
        resp.setCaseStatusDesc(MedCaseStatus.getDescByCode(resultBo.getCaseStatus()));
    }

    /**
     * toMedAllCaseInfoQueryVo
     *
     * @param req req
     * @return MedTeamCaseInfoQueryVo
     */
    @Mapping(target = "overdueStatus", ignore = true)
    @Mapping(target = "customerName", ignore = true)
    @Mapping(source = "customerName", target = "customerNameEq")
    MedAllCaseInfoQueryVo toMedAllCaseInfoQueryVo(MedAllCasePoolReq req);

    /**
     * toMedAllCaseInfoQueryVoAfter
     *
     * @param req     req
     * @param queryVo queryVo
     */
    @AfterMapping
    default void toMedAllCaseInfoQueryVoAfter(MedAllCasePoolReq req,
                                              @MappingTarget MedAllCaseInfoQueryVo queryVo) {
        // 转换金额
        queryVo.setMedMoneyMin(PriceFormatUtils.multiplyHundred(req.getMedMoneyMin()));
        queryVo.setMedMoneyMax(PriceFormatUtils.multiplyHundred(req.getMedMoneyMax()));
    }

    /**
     * toMedAllCasePoolResp
     *
     * @param resultBo resultBo
     * @return MedAllCasePoolResp
     */
    MedAllCasePoolResp toMedAllCasePoolResp(MedAllCasePoolResultBo resultBo);

    /**
     * toMedAllCasePoolRespAfter
     *
     * @param resultBo resultBo
     * @param resp     resp
     */
    @AfterMapping
    default void toMedAllCasePoolRespAfter(MedAllCasePoolResultBo resultBo,
                                           @MappingTarget MedAllCasePoolResp resp) {
        // 转换金额
        resp.setMedMoney(PriceFormatUtils.transformRmbByBigDecimal(resultBo.getMedMoney()));
        resp.setTodayMoney(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTodayMoney()));
        resp.setTotalOverdueAmount(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTotalOverdueAmount()));
        resp.setTotalUnpaidPrincipal(PriceFormatUtils.defaultSetTwoDecimal(resultBo.getTotalUnpaidPrincipal()));
        // 转换案件状态
        resp.setCaseStatusDesc(MedCaseStatus.getDescByCode(resultBo.getCaseStatus()));
    }

    /**
     * toMedPersonalCasePoolReq
     *
     * @param nextReq nextReq
     * @return MedPersonalCasePoolReq
     */
    MedPersonalCasePoolReq toMedPersonalCasePoolReq(MedNextCasePoolReq nextReq);

    /**
     * toMedTeamCasePoolReq
     *
     * @param nextReq nextReq
     * @return MedTeamCasePoolReq
     */
    MedTeamCasePoolReq toMedTeamCasePoolReq(MedNextCasePoolReq nextReq);

    /**
     * toSynthesizeQueryResp
     *
     * @param esCaseInfo esCaseInfo
     * @return SynthesizeQueryResp
     */
    @Mapping(source = "latelyFollowupTime", target = "phoneCodeDate")
    @Mapping(source = "plcCaseInfoId", target = "caseId")
    SynthesizeQueryResp toSynthesizeQueryResp(EsCaseInfo esCaseInfo);

}
