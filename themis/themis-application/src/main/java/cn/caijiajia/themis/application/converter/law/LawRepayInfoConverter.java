package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.domain.enums.StagePlanStatus;
import cn.caijiajia.themis.domain.law.LawRepayInfoBO;
import cn.caijiajia.themis.dto.resp.law.LawCaseStagePlanResp;
import cn.caijiajia.themis.dto.vo.law.LawRepayInfoCsvVo;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawRepayInfo;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.Objects;

/**
 * LawRepayInfoConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LawRepayInfoConverter {

    /**
     * BO2Pojo
     *
     * @param lawRepayInfoBO lawRepayInfoBO
     * @return LawRepayInfo law repay info
     */
    LawRepayInfo lawRepayInfoBo2LawRepayInfo(LawRepayInfoBO lawRepayInfoBO);


    /**
     * lawRepayInfo2LawRepayInfoCsvVo
     *
     * @param lawRepayInfo the law repay info
     * @return LawRepayInfoCsvVo law repay info csv vo
     */
    LawRepayInfoCsvVo lawRepayInfo2LawRepayInfoCsvVo(LawRepayInfo lawRepayInfo);

    /**
     * lawRepayInfo2LawCaseStagePlanResp
     *
     * @param lawRepayInfo the law repay info
     * @return LawCaseStagePlanResp law case stage plan resp
     */
    LawCaseStagePlanResp lawRepayInfo2LawCaseStagePlanResp(LawRepayInfo lawRepayInfo);

    /**
     * lawRepayInfo2LawRepayInfoCsvVo 后置操作
     *
     * @param lawRepayInfo      the law repay info
     * @param lawRepayInfoCsvVo the law repay info csv vo
     */
    @AfterMapping
    default void lawRepayInfo2LawRepayInfoCsvVoAfter(LawRepayInfo lawRepayInfo,@MappingTarget LawRepayInfoCsvVo lawRepayInfoCsvVo){
        StagePlanStatus stagePlanStatus = StagePlanStatus.getByName(lawRepayInfo.getStgStt());
        if(Objects.nonNull(stagePlanStatus)){
            lawRepayInfoCsvVo.setStgStt(stagePlanStatus.getDesc());
        }
    }

    /**
     * lawRepayInfo2LawCaseStagePlanResp 后置操作
     *
     * @param lawRepayInfo         the law repay info
     * @param lawCaseStagePlanResp the law case stage plan resp
     */
    @AfterMapping
    default void lawRepayInfo2LawCaseStagePlanRespAfter(LawRepayInfo lawRepayInfo,@MappingTarget LawCaseStagePlanResp lawCaseStagePlanResp){
        StagePlanStatus stagePlanStatus = StagePlanStatus.getByName(lawRepayInfo.getStgStt());
        if(Objects.nonNull(stagePlanStatus)){
            lawCaseStagePlanResp.setStgStt(stagePlanStatus.getDesc());
        }
    }

}
