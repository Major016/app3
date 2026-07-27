package cn.caijiajia.themis.application.converter.law;

import cn.caijiajia.themis.domain.enums.ApplyStatus;
import cn.caijiajia.themis.domain.enums.LawSupplementEvidenceFileType;
import cn.caijiajia.themis.dto.req.law.LawSupplementEvidenceUploadReq;
import cn.caijiajia.themis.dto.resp.law.LawSupplementEvidenceDownLoadListResp;
import cn.caijiajia.themis.dto.resp.law.LawSupplementEvidenceListResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.LawSupplementEvidenceInfo;
import org.mapstruct.*;

import java.util.Objects;

/**
 * LawSupplementEvidenceConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface LawSupplementEvidenceConverter {
    /**
     * info2ListResp
     *
     * @param lawSupplementEvidenceInfo lawSupplementEvidenceInfo
     * @return LawSupplementEvidenceListResp
     */
    @Mapping(target = "idEn", ignore = true)
    LawSupplementEvidenceListResp info2ListResp(LawSupplementEvidenceInfo lawSupplementEvidenceInfo);

    /**
     * info2DownLoadListResp
     *
     * @param lawSupplementEvidenceInfo lawSupplementEvidenceInfo
     * @return LawSupplementEvidenceDownLoadListResp
     */
    @Mapping(target = "idEn", ignore = true)
    LawSupplementEvidenceDownLoadListResp info2DownLoadListResp(LawSupplementEvidenceInfo lawSupplementEvidenceInfo);

    /**
     * uploadReq2Info
     *
     * @param req req
     * @return LawSupplementEvidenceInfo
     */
    @Mappings({
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "companyShortName", ignore = true),
            @Mapping(target = "companyCode", ignore = true),
            @Mapping(target = "transferSubject", ignore = true),
            @Mapping(target = "status", ignore = true),
            @Mapping(target = "bpmNo", ignore = true),
            @Mapping(target = "bpmUpdatedAt", ignore = true),
            @Mapping(target = "createdBy", ignore = true),
            @Mapping(target = "createdAt", ignore = true),
            @Mapping(target = "updatedBy", ignore = true),
            @Mapping(target = "updatedAt", ignore = true)
    })
    LawSupplementEvidenceInfo uploadReq2Info(LawSupplementEvidenceUploadReq req);

    /**
     * performAfterMapping
     *
     * @param lawSupplementEvidenceInfo     lawSupplementEvidenceInfo
     * @param lawSupplementEvidenceListResp lawSupplementEvidenceListResp
     */
    @SuppressWarnings("Duplicates")
    @AfterMapping
    default void performAfterMapping(LawSupplementEvidenceInfo lawSupplementEvidenceInfo, @MappingTarget LawSupplementEvidenceListResp lawSupplementEvidenceListResp) {
        LawSupplementEvidenceFileType lawSupplementEvidenceFileType = LawSupplementEvidenceFileType.getByCode(lawSupplementEvidenceInfo.getType());
        if (Objects.nonNull(lawSupplementEvidenceFileType)) {
            lawSupplementEvidenceListResp.setType(lawSupplementEvidenceFileType.getDesc());
        }
        ApplyStatus applyStatus = ApplyStatus.getByCode(lawSupplementEvidenceInfo.getStatus());
        if (Objects.nonNull(applyStatus)) {
            lawSupplementEvidenceListResp.setStatus(applyStatus.getDesc());
        }
    }

    /**
     * performAfterMapping
     *
     * @param lawSupplementEvidenceInfo             lawSupplementEvidenceInfo
     * @param lawSupplementEvidenceDownLoadListResp lawSupplementEvidenceDownLoadListResp
     */
    @SuppressWarnings("Duplicates")
    @AfterMapping
    default void performAfterMapping(LawSupplementEvidenceInfo lawSupplementEvidenceInfo, @MappingTarget LawSupplementEvidenceDownLoadListResp lawSupplementEvidenceDownLoadListResp) {
        LawSupplementEvidenceFileType lawSupplementEvidenceFileType = LawSupplementEvidenceFileType.getByCode(lawSupplementEvidenceInfo.getType());
        if (Objects.nonNull(lawSupplementEvidenceFileType)) {
            lawSupplementEvidenceDownLoadListResp.setType(lawSupplementEvidenceFileType.getDesc());
        }
    }
}
