package cn.caijiajia.themis.application.converter.asset;

import cn.caijiajia.themis.application.utils.PrivacyUtil;
import cn.caijiajia.themis.domain.asset.AssetCaseExtraInfoBO;
import cn.caijiajia.themis.domain.asset.AssetCaseInfoBO;
import cn.caijiajia.themis.domain.asset.AssetCaseInfoCsvBO;
import cn.caijiajia.themis.domain.asset.MyAssetCaseExportBo;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.domain.enums.AssetCaseTurnAction;
import cn.caijiajia.themis.domain.enums.AssetCaseTurnType;
import cn.caijiajia.themis.domain.enums.TagStatus;
import cn.caijiajia.themis.dto.resp.asset.AssetCaseDetailInfoResp;
import cn.caijiajia.themis.dto.resp.asset.AssetCaseInfoResp;
import cn.caijiajia.themis.dto.resp.asset.AssetCaseTurnRecordResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseExtraInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseMergeInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseTurnRecord;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 资产案件对象转换器
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AssetCaseTurnRecordConverter {

    /**
     * 资产案件流转记录转换为响应对象
     * @param assetCaseTurnRecord 资产案件流转记录
     * @return 资产案件流转记录响应对象
     */
    AssetCaseTurnRecordResp assetCaseTurnRecord2AssetCaseTurnRecordResp(AssetCaseTurnRecord assetCaseTurnRecord);
    /**
     * assetCaseMergeInfo2AssetCaseDetailInfoRespAfter
     * @param assetCaseTurnRecord assetCaseTurnRecord
     * @param assetCaseTurnRecordResp assetCaseTurnRecordResp
     */
    @AfterMapping
    default void assetCaseMergeInfo2AssetCaseDetailInfoRespAfter(AssetCaseTurnRecord assetCaseTurnRecord, @MappingTarget AssetCaseTurnRecordResp assetCaseTurnRecordResp){
        String turnType = assetCaseTurnRecord.getTurnType();
        AssetCaseTurnType assetCaseTurnType = AssetCaseTurnType.getByName(turnType);
        String action = assetCaseTurnRecord.getAction();
        AssetCaseTurnAction assetCaseTurnAction = AssetCaseTurnAction.getByName(action);
        //枚举转换
        if(Objects.nonNull(assetCaseTurnType)){
            assetCaseTurnRecordResp.setTurnType(assetCaseTurnType.getDesc());
        }
        if(Objects.nonNull(assetCaseTurnAction)){
            assetCaseTurnRecordResp.setAction(assetCaseTurnAction.getDesc());
        }
    }

}
