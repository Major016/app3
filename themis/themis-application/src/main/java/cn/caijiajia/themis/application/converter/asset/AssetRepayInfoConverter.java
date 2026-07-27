package cn.caijiajia.themis.application.converter.asset;

import cn.caijiajia.themis.domain.asset.AssetRepayInfoBO;
import cn.caijiajia.themis.domain.enums.StagePlanStatus;
import cn.caijiajia.themis.domain.asset.AssetRepayInfoCsvBO;
import cn.caijiajia.themis.dto.resp.asset.AssetCaseStagePlanResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetRepayInfo;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.Objects;

/**
 * LawRepayInfoConverter
 *
 * @author qiumingli3368
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AssetRepayInfoConverter {

    /**
     * BO2Pojo
     *
     * @param assetRepayInfoBO assetRepayInfoBO
     * @return AssetRepayInfo
     */
    AssetRepayInfo assetRepayInfoBo2AssetRepayInfo(AssetRepayInfoBO assetRepayInfoBO);

    /**
     * assetRepayInfo2AssetRepayInfoCsvBo
     *
     * @param assetRepayInfo assetRepayInfo
     * @return AssetRepayInfoCsvBo
     */
    AssetRepayInfoCsvBO assetRepayInfo2AssetRepayInfoCsvBo(AssetRepayInfo assetRepayInfo);

    /**
     * assetRepayInfo2AssetCaseStagePlanResp
     * @param assetRepayInfo assetRepayInfo
     * @return AssetCaseStagePlanResp
     */
    AssetCaseStagePlanResp assetRepayInfo2AssetCaseStagePlanResp(AssetRepayInfo assetRepayInfo);

    /**
     * assetRepayInfo2AssetRepayInfoCsvBoAfter
     *
     * @param assetRepayInfo      assetRepayInfo
     * @param assetRepayInfoCsvBO assetRepayInfoCsvBo
     */
    @AfterMapping
    default void assetRepayInfo2AssetRepayInfoCsvBoAfter(AssetRepayInfo assetRepayInfo, @MappingTarget AssetRepayInfoCsvBO assetRepayInfoCsvBO) {
        StagePlanStatus stagePlanStatus = StagePlanStatus.getByName(assetRepayInfo.getStgStt());
        if (Objects.nonNull(stagePlanStatus)) {
            assetRepayInfoCsvBO.setStgStt(stagePlanStatus.getDesc());
        }
    }

    /**
     * assetRepayInfo2AssetCaseStagePlanRespAfter
     *
     * @param assetRepayInfo      assetRepayInfo
     * @param assetCaseStagePlanResp assetCaseStagePlanResp
     */
    @AfterMapping
    default void assetRepayInfo2AssetCaseStagePlanRespAfter(AssetRepayInfo assetRepayInfo, @MappingTarget AssetCaseStagePlanResp assetCaseStagePlanResp) {
        StagePlanStatus stagePlanStatus = StagePlanStatus.getByName(assetRepayInfo.getStgStt());
        if (Objects.nonNull(stagePlanStatus)) {
            assetCaseStagePlanResp.setStgStt(stagePlanStatus.getDesc());
        }
    }
}
