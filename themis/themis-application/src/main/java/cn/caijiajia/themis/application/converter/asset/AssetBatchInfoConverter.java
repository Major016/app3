package cn.caijiajia.themis.application.converter.asset;

import cn.caijiajia.themis.application.utils.BigDecimalUtil;
import cn.caijiajia.themis.application.utils.JsonUtil;
import cn.caijiajia.themis.domain.asset.approval.AssetBatchPacketBO;
import cn.caijiajia.themis.domain.asset.approval.AssetBatchSoldBO;
import cn.caijiajia.themis.domain.enums.AssetBatchStatus;
import cn.caijiajia.themis.dto.req.asset.AssetBatchSoldReq;
import cn.caijiajia.themis.dto.resp.asset.AssetBatchInfoResp;
import cn.caijiajia.themis.infrastructure.themis.pojo.AssetBatchInfo;
import com.fasterxml.jackson.core.type.TypeReference;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import java.util.List;
import java.util.Objects;

/**
 * AssetBatchInfoConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AssetBatchInfoConverter {

    /**
     * toBatchInfoResp
     *
     * @param assetBatchInfo assetBatchInfo
     * @return AssetBatchInfoResp
     */
    AssetBatchInfoResp toBatchInfoResp(AssetBatchInfo assetBatchInfo);

    /**
     * toBatchInfoRespAfter
     *
     * @param assetBatchInfo     assetBatchInfo
     * @param assetBatchInfoResp assetBatchInfoResp
     */
    @AfterMapping
    default void toBatchInfoRespAfter(AssetBatchInfo assetBatchInfo, @MappingTarget AssetBatchInfoResp assetBatchInfoResp) {
        // 状态
        AssetBatchStatus lawBatchStatus = AssetBatchStatus.getByCode(assetBatchInfo.getBatchStatus());
        if (Objects.nonNull(lawBatchStatus)) {
            assetBatchInfoResp.setBatchStatusDesc(lawBatchStatus.getDesc());
        }
        // 备注
        String remark = assetBatchInfo.getRemark();
        List<String> remarkList = JsonUtil.readValue(remark, new TypeReference<List<String>>() {
        });
        assetBatchInfoResp.setRemarks(remarkList);
    }

    /**
     * toAssetBatchSoldBo
     *
     * @param req req
     * @return AssetBatchSoldBO
     */
    AssetBatchSoldBO toAssetBatchSoldBo(AssetBatchSoldReq req);

    /**
     * toAssetBatchPacketBO
     *
     * @param assetBatchInfo assetBatchInfo
     * @return AssetBatchPacketBO
     */
    AssetBatchPacketBO toAssetBatchPacketBo(AssetBatchInfo assetBatchInfo);

    /**
     * toAssetBatchPacketBOAfter
     *
     * @param assetBatchInfo     assetBatchInfo
     * @param assetBatchPacketBO assetBatchPacketBO
     */
    @AfterMapping
    default void toAssetBatchPacketBoAfter(AssetBatchInfo assetBatchInfo, @MappingTarget AssetBatchPacketBO assetBatchPacketBO) {
        assetBatchPacketBO.setTotalUnpaidPrincipal(BigDecimalUtil.getString(assetBatchInfo.getTotalUnpaidPrincipal()));
        assetBatchPacketBO.setTotalUnpaidAmt(BigDecimalUtil.getString(assetBatchInfo.getTotalUnpaidAmt()));
    }

}
