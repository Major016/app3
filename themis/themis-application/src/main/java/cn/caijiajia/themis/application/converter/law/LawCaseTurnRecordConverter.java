package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.domain.enums.LawCaseTurnAction;
import cn.caijiajia.themis.domain.enums.LawCaseTurnType;
import cn.caijiajia.themis.dto.resp.law.LawCaseTurnRecordResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseTurnRecord;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.Objects;

/**
 * The interface Law case turn record converter.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/22
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LawCaseTurnRecordConverter {

    /**
     * lawCaseTurnRecord2LawCaseTurnRecordResp
     *
     * @param lawCaseTurnRecord the law case turn record
     * @return the law case turn record resp
     */
    LawCaseTurnRecordResp lawCaseTurnRecord2LawCaseTurnRecordResp(LawCaseTurnRecord lawCaseTurnRecord);

    /**
     * Law case turn record 2 law case turn record resp after.
     *
     * @param lawCaseTurnRecord     the law case turn record
     * @param lawCaseTurnRecordResp the law case turn record resp
     */
    @AfterMapping
    default void lawCaseTurnRecord2LawCaseTurnRecordRespAfter(LawCaseTurnRecord lawCaseTurnRecord, @MappingTarget LawCaseTurnRecordResp lawCaseTurnRecordResp){
        LawCaseTurnAction lawCaseTurnAction = LawCaseTurnAction.getByName(lawCaseTurnRecord.getAction());
        if(Objects.nonNull(lawCaseTurnAction)){
            lawCaseTurnRecordResp.setAction(lawCaseTurnAction.getDesc());
        }
        LawCaseTurnType lawCaseTurnType = LawCaseTurnType.getByName(lawCaseTurnRecord.getTurnType());
        if(Objects.nonNull(lawCaseTurnType)){
            lawCaseTurnRecordResp.setTurnType(lawCaseTurnType.getDesc());
        }
        // 分配场景，公司简称字段展示操作人
        if (LawCaseTurnAction.ALLOCATE.equals(lawCaseTurnAction)) {
            lawCaseTurnRecordResp.setCompanyShortName(lawCaseTurnRecord.getOperatorName());
        }
    }

}
