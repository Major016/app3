package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.domain.enums.LawEvidenceFileType;
import cn.caijiajia.themis.domain.law.LawEvidenceInfoBO;
import cn.caijiajia.themis.dto.resp.law.LawEvidenceInfoResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawEvidenceInfo;
import org.mapstruct.*;

import java.util.List;

/**
 * LawEvidenceInfoConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LawEvidenceInfoConverter {

    /**
     * BO2Pojo
     *
     * @param lawEvidenceInfoBO lawEvidenceInfoBO
     * @return LawEvidenceInfo
     */
    LawEvidenceInfo lawEvidenceInfoBo2LawEvidenceInfo(LawEvidenceInfoBO lawEvidenceInfoBO);

    /**
     * lawEvidenceInfo2LawEvidenceInfoResp
     *
     * @param lawEvidenceInfoList lawEvidenceInfoList
     * @return List<LawEvidenceInfoResp>
     */
    @Mapping(target = "fileTypeDesc", ignore = true)
    List<LawEvidenceInfoResp> lawEvidenceInfo2LawEvidenceInfoResp(List<LawEvidenceInfo> lawEvidenceInfoList);

    /**
     * lawEvidenceInfo2LawEvidenceInfoRespAfter
     *
     * @param lawEvidenceInfo     lawEvidenceInfo
     * @param lawEvidenceInfoResp lawEvidenceInfoResp
     */
    @AfterMapping
    default void lawEvidenceInfo2LawEvidenceInfoRespAfter(LawEvidenceInfo lawEvidenceInfo, @MappingTarget LawEvidenceInfoResp lawEvidenceInfoResp) {
        lawEvidenceInfoResp.setFileTypeDesc(LawEvidenceFileType.getDescByCode(lawEvidenceInfoResp.getFileType()));
    }

}
