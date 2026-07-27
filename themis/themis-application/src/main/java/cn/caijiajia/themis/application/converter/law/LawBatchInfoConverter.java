package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.domain.enums.LawBatchStatus;
import cn.caijiajia.themis.domain.enums.LawMode;
import cn.caijiajia.themis.dto.resp.law.LawBatchInfoResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawBatchInfo;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.Objects;

/**
 * The interface Law batch info converter.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/6
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LawBatchInfoConverter {


    /**
     * 批次DB数据转化为响应体
     *
     * @param lawBatchInfo the law batch info
     * @return LawBatchInfoResp law batch info resp
     */
    LawBatchInfoResp toBatchInfoResp(LawBatchInfo lawBatchInfo);

    /**
     * 批次信息响应体映射后置操作
     *
     * @param lawBatchInfo     the law batch info
     * @param lawBatchInfoResp the law batch info resp
     */
    @AfterMapping
    default void toBatchInfoRespAfter(LawBatchInfo lawBatchInfo,@MappingTarget LawBatchInfoResp lawBatchInfoResp){
        LawBatchStatus lawBatchStatus = LawBatchStatus.getByName(lawBatchInfo.getBatchStatus());
        if(Objects.nonNull(lawBatchStatus)){
            lawBatchInfoResp.setBatchStatus(lawBatchStatus.getDesc());
        }
        LawMode lawMode = LawMode.getByCode(lawBatchInfo.getLawsuitMode());
        if(Objects.nonNull(lawMode)){
            lawBatchInfoResp.setLawsuitMode(lawMode.getDesc());
        }
    }
}
