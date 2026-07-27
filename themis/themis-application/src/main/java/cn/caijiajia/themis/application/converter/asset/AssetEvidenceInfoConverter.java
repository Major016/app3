package cn.caijiajia.themis.application.converter.asset;

import cn.caijiajia.themis.domain.asset.AssetEvidenceInfoBO;
import cn.caijiajia.themis.domain.asset.AssetRepayInfoCsvBO;
import cn.caijiajia.themis.domain.enums.AssetEvidenceFileType;
import cn.caijiajia.themis.domain.enums.StagePlanStatus;
import cn.caijiajia.themis.dto.resp.asset.AssetEvidenceInfoResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetEvidenceInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetRepayInfo;
import org.mapstruct.*;

import java.util.Objects;

/**
 * LawEvidenceInfoConverter
 *
 * @author qiumingli3368
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AssetEvidenceInfoConverter {

    /**
     * BO2Pojo
     *
     * @param assetEvidenceInfoBO lawEvidenceInfoBO
     * @return AssetEvidenceInfo
     */
    AssetEvidenceInfo assetEvidenceInfoBo2LawEvidenceInfo(AssetEvidenceInfoBO assetEvidenceInfoBO);

    /**
     * assetEvidenceInfo2LawEvidenceInfoResp
     * @param assetEvidenceInfo assetEvidenceInfo
     * @return AssetEvidenceInfoResp
     */
    AssetEvidenceInfoResp assetEvidenceInfo2LawEvidenceInfoResp(AssetEvidenceInfo assetEvidenceInfo);

    /**
     * assetEvidenceInfo2LawEvidenceInfoRespAfter
     * @param assetEvidenceInfo assetEvidenceInfo
     * @param assetEvidenceInfoResp assetEvidenceInfoResp
     */
    @AfterMapping
    default void assetEvidenceInfo2LawEvidenceInfoRespAfter(AssetEvidenceInfo assetEvidenceInfo, @MappingTarget AssetEvidenceInfoResp assetEvidenceInfoResp) {
        String fileType = assetEvidenceInfo.getFileType();
        AssetEvidenceFileType assetEvidenceFileType = AssetEvidenceFileType.getByCode(fileType);
        if(Objects.nonNull(assetEvidenceFileType)){
            assetEvidenceInfoResp.setFileTypeDesc(assetEvidenceFileType.getDesc());
        }
    }

}
