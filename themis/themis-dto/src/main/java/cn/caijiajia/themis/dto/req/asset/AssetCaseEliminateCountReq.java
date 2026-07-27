package cn.caijiajia.themis.dto.req.asset;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * AssetCaseEliminateCountReq
 *
 * @author shijianpeng
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel(value = "AssetCaseEliminateCountReq", description = "案件剔除统计请求")
public class AssetCaseEliminateCountReq extends AssetCaseInfoQueryReq {
    private static final long serialVersionUID = -9016673291879833930L;
}

