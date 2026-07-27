package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.dto.resp.law.LawCaseProgressDetailResp;
import cn.caijiajia.themis.dto.resp.law.LawCaseProgressListResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawCaseProgressInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * The interface Law case progress converter.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/23
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LawCaseProgressConverter {

    /**
     * lawCaseProgress2LawCaseProgressListResp
     *
     * @param lawCaseProgress the law case progress
     * @return LawCaseProgressListResp law case progress list resp
     */
    LawCaseProgressListResp lawCaseProgress2LawCaseProgressListResp(LawCaseProgressInfo lawCaseProgress);

    /**
     * lawCaseProgress2LawCaseProgressDetailResp
     *
     * @param lawCaseProgress the law case progress
     * @return LawCaseProgressDetailResp law case progress detail resp
     */
    LawCaseProgressDetailResp lawCaseProgress2LawCaseProgressDetailResp(LawCaseProgressInfo lawCaseProgress);
}

