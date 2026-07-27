package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.application.utils.OldDateUtil;
import cn.caijiajia.themis.application.utils.PrivacyUtil;
import cn.caijiajia.themis.domain.enums.LawAllotStatusEnum;
import cn.caijiajia.themis.domain.enums.LawCaseStatus;
import cn.caijiajia.themis.domain.enums.TagStatus;
import cn.caijiajia.themis.domain.law.LawCaseExtraInfoBO;
import cn.caijiajia.themis.domain.law.LawCaseInfoBO;
import cn.caijiajia.themis.dto.resp.law.LawAllCaseInfoResp;
import cn.caijiajia.themis.dto.resp.law.LawCaseDetailInfoResp;
import cn.caijiajia.themis.dto.resp.law.LawCaseInfoResp;
import cn.caijiajia.themis.dto.resp.law.LawWaitCaseInfoResp;
import cn.caijiajia.themis.dto.vo.law.DebtContractCaseInfoVo;
import cn.caijiajia.themis.dto.vo.law.LawCaseInfoCsvVo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseExtraInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseMergeInfo;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * LawCaseInfoConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LawCaseInfoConverter {

    /**
     * BO2Pojo
     *
     * @param lawCaseInfoBO lawCaseInfoBO
     * @return LawCaseInfo law case info
     */
    LawCaseInfo lawCaseInfoBo2LawCaseInfo(LawCaseInfoBO lawCaseInfoBO);

    /**
     * BO2Pojo
     *
     * @param lawCaseExtraInfoBO lawCaseExtraInfoBO
     * @return LawCaseExtraInfo law case extra info
     */
    LawCaseExtraInfo lawCaseExtraInfoBo2LawCaseExtraInfo(LawCaseExtraInfoBO lawCaseExtraInfoBO);

    /**
     * DB2 LawCaseResp
     *
     * @param lawCaseInfo the law case info
     * @return LawCaseResp law case info resp
     */
    LawCaseInfoResp lawCaseInfo2LawCaseResp(LawCaseInfo lawCaseInfo);

    /**
     * lawCaseInfo2LawAllCaseResp
     *
     * @param lawCaseInfo lawCaseInfo
     * @return LawAllCaseInfoResp
     */
    LawAllCaseInfoResp lawCaseInfo2LawAllCaseResp(LawCaseInfo lawCaseInfo);

    /**
     * lawCaseInfo2LawWaitCaseInfoResp
     *
     * @param lawCaseInfo the law case info
     * @return List<LawWaitCaseInfoResp> law wait case info resp
     */
    LawWaitCaseInfoResp lawCaseInfo2LawWaitCaseInfoResp(LawCaseInfo lawCaseInfo);

    /**
     * LawCaseMergeInfo2LawCaseInfoCsvVo
     *
     * @param lawCaseMergeInfo the law case merge info
     * @return LawCaseInfoCsvVo law case info csv vo
     */
    LawCaseInfoCsvVo lawCaseMergeInfo2LawCaseInfoCsvVo(LawCaseMergeInfo lawCaseMergeInfo);

    /**
     * lawCaseMergeInfo2LawCaseDetailInfoResp
     *
     * @param lawCaseMergeInfo the law case merge info
     * @return LawCaseDetailInfoResp law case detail info resp
     */
    LawCaseDetailInfoResp lawCaseMergeInfo2LawCaseDetailInfoResp(LawCaseMergeInfo lawCaseMergeInfo);

    /**
     * lawCaseMergeInfo2DebtContractCaseInfoVo
     *
     * @param lawCaseMergeInfo the law case merge info
     * @return DebtContractCaseInfoVo debt contract case info vo
     */
    @Mappings({
    @Mapping(source = "cusNam", target = "userName"), @Mapping(source = "idtNo", target = "idNo")
    })
    DebtContractCaseInfoVo lawCaseMergeInfo2DebtContractCaseInfoVo(LawCaseMergeInfo lawCaseMergeInfo);

    /**
     * lawCaseMergeInfo2DebtContractCaseInfoVo后置操作
     *
     * @param lawCaseMergeInfo       the law case merge info
     * @param debtContractCaseInfoVo the debt contract case info vo
     */
    @AfterMapping
    default void lawCaseMergeInfo2DebtContractCaseInfoVoAfter(LawCaseMergeInfo lawCaseMergeInfo,@MappingTarget DebtContractCaseInfoVo debtContractCaseInfoVo){
        //剩余总额汇总
        BigDecimal unpaidAmt =Optional.ofNullable(lawCaseMergeInfo.getLftRepInt()).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(lawCaseMergeInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseMergeInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseMergeInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseMergeInfo.getLftRepPrc()).orElse(BigDecimal.ZERO)).setScale(2,BigDecimal.ROUND_HALF_UP);
        debtContractCaseInfoVo.setUnpaidAmt(unpaidAmt.toPlainString());
    }

    /**
     * lawCaseInfo2LawCaseResp后置操作
     *
     * @param lawCaseInfo the law case info
     * @param lawCaseResp the law case resp
     */
    @AfterMapping
    default void lawCaseInfo2LawCaseRespAfter(LawCaseInfo lawCaseInfo,@MappingTarget LawCaseInfoResp lawCaseResp){
        LawCaseStatus lawCaseStatus = LawCaseStatus.getByCode(lawCaseInfo.getCaseStatus());
        if(Objects.nonNull(lawCaseStatus)){
            lawCaseResp.setCaseStatus(lawCaseStatus.getDesc());
        }
        TagStatus tagStatus = TagStatus.getByCode(lawCaseInfo.getTagStatus());
        if (Objects.nonNull(tagStatus)) {
            lawCaseResp.setTagStatusDesc(tagStatus.getDesc());
        }
        LawAllotStatusEnum allotStatus = resolveAllotStatusByOperator(lawCaseInfo.getOperatorName());
        lawCaseResp.setAllotStatus(allotStatus.getCode());
        lawCaseResp.setAllotStatusDesc(allotStatus.getDesc());
        if (Objects.nonNull(lawCaseInfo.getAllotDate())) {
            lawCaseResp.setAllotDate(OldDateUtil.convert2Str(lawCaseInfo.getAllotDate(), OldDateUtil.YMDHMS2));
        }
        //剩余总额汇总
        BigDecimal unpaidAmt =Optional.ofNullable(lawCaseInfo.getLftRepInt()).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(lawCaseInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepPrc()).orElse(BigDecimal.ZERO));
        lawCaseResp.setUnpaidAmt(unpaidAmt.doubleValue());
    }

    /**
     * lawCaseInfo2LawAllCaseRespAfter
     *
     * @param lawCaseInfo    lawCaseInfo
     * @param lawAllCaseResp lawAllCaseResp
     */
    @AfterMapping
    default void lawCaseInfo2LawAllCaseRespAfter(LawCaseInfo lawCaseInfo, @MappingTarget LawAllCaseInfoResp lawAllCaseResp) {
        LawCaseStatus lawCaseStatus = LawCaseStatus.getByCode(lawCaseInfo.getCaseStatus());
        if (Objects.nonNull(lawCaseStatus)) {
            lawAllCaseResp.setCaseStatus(lawCaseStatus.getDesc());
        }
        TagStatus tagStatus = TagStatus.getByCode(lawCaseInfo.getTagStatus());
        if (Objects.nonNull(tagStatus)) {
            lawAllCaseResp.setTagStatusDesc(tagStatus.getDesc());
        }
        LawAllotStatusEnum allotStatus = resolveAllotStatusByOperator(lawCaseInfo.getOperatorName());
        lawAllCaseResp.setAllotStatus(allotStatus.getCode());
        lawAllCaseResp.setAllotStatusDesc(allotStatus.getDesc());
        if (Objects.nonNull(lawCaseInfo.getAllotDate())) {
            lawAllCaseResp.setAllotDate(OldDateUtil.convert2Str(lawCaseInfo.getAllotDate(), OldDateUtil.YMDHMS2));
        }
        // 剩余总额汇总
        BigDecimal unpaidAmt = Optional.ofNullable(lawCaseInfo.getLftRepInt()).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(lawCaseInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepPrc()).orElse(BigDecimal.ZERO));
        lawAllCaseResp.setUnpaidAmt(unpaidAmt.doubleValue());
    }

    /**
     * Law case info 2 law wait case info resp after.
     *
     * @param lawCaseInfo         the law case info
     * @param lawWaitCaseInfoResp the law wait case info resp
     */
    @AfterMapping
    default void lawCaseInfo2LawWaitCaseInfoRespAfter(LawCaseInfo lawCaseInfo, @MappingTarget LawWaitCaseInfoResp lawWaitCaseInfoResp) {
        LawCaseStatus lawCaseStatus = LawCaseStatus.getByCode(lawCaseInfo.getCaseStatus());
        if (Objects.nonNull(lawCaseStatus)) {
            lawWaitCaseInfoResp.setCaseStatus(lawCaseStatus.getDesc());
        }
        //剩余总额汇总
        BigDecimal unpaidAmt = Optional.ofNullable(lawCaseInfo.getLftRepInt()).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(lawCaseInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseInfo.getLftRepPrc()).orElse(BigDecimal.ZERO));
        lawWaitCaseInfoResp.setUnpaidAmt(unpaidAmt.doubleValue());
    }

    /**
     * 分配状态：存在跟进人为已分配，不存在为待分配
     *
     * @param operatorName 名称
     * @return {@link LawAllotStatusEnum }
     */
    default LawAllotStatusEnum resolveAllotStatusByOperator(String operatorName) {
        return StringUtils.isBlank(operatorName) ? LawAllotStatusEnum.UNALLOT : LawAllotStatusEnum.ALLOT;
    }

    /**
     * lawCaseMergeInfo2LawCaseDetailInfoResp后置操作
     *
     * @param lawCaseMergeInfo      the law case merge info
     * @param lawCaseDetailInfoResp the law case detail info resp
     */
    @AfterMapping
    default void  lawCaseMergeInfo2LawCaseDetailInfoRespAfter(LawCaseMergeInfo lawCaseMergeInfo,@MappingTarget LawCaseDetailInfoResp lawCaseDetailInfoResp){
        //剩余总额汇总
        BigDecimal unpaidAmt =Optional.ofNullable(lawCaseMergeInfo.getLftRepInt()).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(lawCaseMergeInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseMergeInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseMergeInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(lawCaseMergeInfo.getLftRepPrc()).orElse(BigDecimal.ZERO));
        lawCaseDetailInfoResp.setUnpaidAmt(unpaidAmt.doubleValue());
        // 脱敏
        lawCaseDetailInfoResp.setRegMob(PrivacyUtil.encryptMobile(lawCaseMergeInfo.getRegMob()));
        lawCaseDetailInfoResp.setIdtAdr(PrivacyUtil.encryptAddress(lawCaseMergeInfo.getIdtAdr()));
        lawCaseDetailInfoResp.setIdtNo(PrivacyUtil.encryptIdCard(lawCaseMergeInfo.getIdtNo()));
        lawCaseDetailInfoResp.setCrdNo(PrivacyUtil.encryptBankAcct(lawCaseMergeInfo.getCrdNo()));
    }

}
