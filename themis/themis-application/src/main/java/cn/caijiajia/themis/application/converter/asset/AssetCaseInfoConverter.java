package cn.caijiajia.themis.application.converter.asset;

import cn.caijiajia.themis.application.utils.PrivacyUtil;
import cn.caijiajia.themis.domain.asset.AssetCaseExtraInfoBO;
import cn.caijiajia.themis.domain.asset.AssetCaseInfoBO;
import cn.caijiajia.themis.domain.asset.MyAssetCaseExportBo;
import cn.caijiajia.themis.domain.enums.AssetCaseStatus;
import cn.caijiajia.themis.domain.enums.TagStatus;
import cn.caijiajia.themis.dto.resp.asset.AssetCaseBaseInfoResp;
import cn.caijiajia.themis.dto.resp.asset.AssetCaseDetailInfoResp;
import cn.caijiajia.themis.dto.resp.asset.AssetCaseInfoResp;
import cn.caijiajia.themis.domain.asset.AssetCaseInfoCsvBO;
import cn.caijiajia.themis.dto.resp.asset.AssetCaseTurnRecordResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseExtraInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseMergeInfo;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetCaseTurnRecord;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 资产案件对象转换器
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AssetCaseInfoConverter {
    /**
     * 资产案件对象转换成资产案件响应对象
     * @param assetCaseInfo AssetCaseInfo
     * @return AssetCaseInfoResp
     */
    AssetCaseInfoResp assetCaseInfo2AssetCaseInfoResp(AssetCaseInfo assetCaseInfo);

    /**
     * 资产案件BO转换成资产案件对象
     * @param assetCaseInfoBO assetCaseInfoBO
     * @return AssetCaseInfo
     */
    AssetCaseInfo assetCaseInfoBO2AssetCaseInfo(AssetCaseInfoBO assetCaseInfoBO);

    /**
     * 资产案件BO转换成资产案件额外信息对象
     * @param assetCaseExtraInfoBO assetCaseExtraInfo
     * @return AssetCaseExtraInfo
     */
    AssetCaseExtraInfo assetCaseInfoBO2AssetCaseExtraInfo(AssetCaseExtraInfoBO assetCaseExtraInfoBO);

    /**
     * 资产案件对象转换成我的资产案件导出对象
     * @param assetCaseInfo 资产案件对象
     * @return MyAssetCaseExportBo
     */
    MyAssetCaseExportBo assetCaseInfo2MyAssetCaseExportBo(AssetCaseInfo assetCaseInfo);

    /**
     * 资产案件对象列表转换成我的资产案件导出对象列表
     * @param assetCaseInfos 资产案件对象列表
     * @return List<MyAssetCaseExportBo>
     */
    List<MyAssetCaseExportBo> assetCaseInfoList2MyAssetCaseExportBoList(List<AssetCaseInfoResp> assetCaseInfos);

    /**
     * 资产案件对象转换成资产案件响应对象后置处理
     * @param assetCaseInfo 资产案件对象
     * @param assetCaseResp 资产案件响应对象
     */
    @AfterMapping
    default void assetCaseInfo2AssetCaseInfoRespAfter(AssetCaseInfo assetCaseInfo, @MappingTarget AssetCaseInfoResp assetCaseResp){
        AssetCaseStatus assetCaseStatus = AssetCaseStatus.getByCode(assetCaseInfo.getCaseStatus());
        if(Objects.nonNull(assetCaseStatus)){
            assetCaseResp.setCaseStatusDesc(assetCaseStatus.getDesc());
        }

        TagStatus tagStatus = TagStatus.getByCode(assetCaseInfo.getTagStatus());
        if (Objects.nonNull(tagStatus)) {
            assetCaseResp.setTagStatusDesc(tagStatus.getDesc());
        }
        //剩余总额汇总
        BigDecimal unpaidAmt = Optional.ofNullable(assetCaseInfo.getLftRepInt()).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(assetCaseInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseInfo.getLftRepPrc()).orElse(BigDecimal.ZERO));
        assetCaseResp.setUnpaidAmt(unpaidAmt.doubleValue());
    }

    /**
     * assetCaseMergeInfo2AssetCaseInfoCsvBo
     *
     * @param assetCaseMergeInfo assetCaseMergeInfo
     * @return AssetCaseInfoCsvBO
     */
    AssetCaseInfoCsvBO assetCaseMergeInfo2AssetCaseInfoCsvBo(AssetCaseMergeInfo assetCaseMergeInfo);

    /**
     * 资产案件对象转换成我的资产案件导出对象后置处理
     * @param assetCaseInfo 资产案件对象
     * @param bo 资产案件响应对象
     */
    @AfterMapping
    default void assetCaseInfo2MyAssetCaseExportBoAfter(AssetCaseInfo assetCaseInfo, @MappingTarget MyAssetCaseExportBo bo){
        AssetCaseStatus assetCaseStatus = AssetCaseStatus.getByCode(assetCaseInfo.getCaseStatus());
        if(Objects.nonNull(assetCaseStatus)){
            bo.setCaseStatus(assetCaseStatus.getDesc());
        }

        //剩余总额汇总
        BigDecimal unpaidAmt = Optional.ofNullable(assetCaseInfo.getLftRepInt()).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(assetCaseInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseInfo.getLftRepPrc()).orElse(BigDecimal.ZERO));
        bo.setUnpaidAmt(unpaidAmt.doubleValue());
    }

    /**
     * 资产案件合并对象转换成资产案件详情响应对象后置处理
     * @param assetCaseMergeInfo assetCaseMergeInfo
     * @return AssetCaseDetailInfoResp
     */
    AssetCaseDetailInfoResp assetCaseMergeInfo2AssetCaseDetailInfoResp(AssetCaseMergeInfo assetCaseMergeInfo);

    /**
     * assetCaseMergeInfo2AssetCaseDetailInfoRespAfter
     * @param assetCaseMergeInfo assetCaseMergeInfo
     * @param assetCaseDetailInfoResp assetCaseDetailInfoResp
     */
    @AfterMapping
    default void assetCaseMergeInfo2AssetCaseDetailInfoRespAfter(AssetCaseMergeInfo assetCaseMergeInfo, @MappingTarget AssetCaseDetailInfoResp assetCaseDetailInfoResp){
        //剩余总额汇总
        BigDecimal unpaidAmt = Optional.ofNullable(assetCaseMergeInfo.getLftRepInt()).orElse(BigDecimal.ZERO)
                .add(Optional.ofNullable(assetCaseMergeInfo.getLftRepGuaFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseMergeInfo.getLftRepIts()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseMergeInfo.getLftRepLatFee()).orElse(BigDecimal.ZERO))
                .add(Optional.ofNullable(assetCaseMergeInfo.getLftRepPrc()).orElse(BigDecimal.ZERO));
        assetCaseDetailInfoResp.setUnpaidAmt(unpaidAmt.doubleValue());

        // 脱敏
        assetCaseDetailInfoResp.setRegMob(PrivacyUtil.encryptMobile(assetCaseMergeInfo.getRegMob()));
        assetCaseDetailInfoResp.setIdtAdr(PrivacyUtil.encryptAddress(assetCaseMergeInfo.getIdtAdr()));
        assetCaseDetailInfoResp.setIdtNo(PrivacyUtil.encryptIdCard(assetCaseMergeInfo.getIdtNo()));
        assetCaseDetailInfoResp.setCrdNo(PrivacyUtil.encryptBankAcct(assetCaseMergeInfo.getCrdNo()));
    }

    /**
     * 资产案件合并对象转换成资产案件基本信息响应对象后置处理
     * @param assetCaseMergeInfo assetCaseMergeInfo
     * @return AssetCaseBaseInfoResp
     */
    AssetCaseBaseInfoResp assetCaseMergeInfo2AssetCaseBaseInfoResp(AssetCaseMergeInfo assetCaseMergeInfo);

    /**
     * assetCaseMergeInfo2AssetCaseBaseInfoRespAfter
     * @param assetCaseMergeInfo assetCaseMergeInfo
     * @param assetCaseBaseInfoResp assetCaseBaseInfoResp
     */
    @AfterMapping
    default void assetCaseMergeInfo2AssetCaseBaseInfoRespAfter(AssetCaseMergeInfo assetCaseMergeInfo, @MappingTarget AssetCaseBaseInfoResp assetCaseBaseInfoResp){

        // 脱敏
        assetCaseBaseInfoResp.setRegMob(PrivacyUtil.encryptMobile(assetCaseMergeInfo.getRegMob()));
        assetCaseBaseInfoResp.setIdtAdr(PrivacyUtil.encryptAddress(assetCaseMergeInfo.getIdtAdr()));
        assetCaseBaseInfoResp.setIdtNo(PrivacyUtil.encryptIdCard(assetCaseMergeInfo.getIdtNo()));
    }

}
