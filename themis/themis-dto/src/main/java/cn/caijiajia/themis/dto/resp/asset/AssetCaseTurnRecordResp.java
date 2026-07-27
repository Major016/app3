package cn.caijiajia.themis.dto.resp.asset;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * AssetCaseTurnRecordResp
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/22
 */
@Data
@ApiModel(value = "AssetCaseTurnRecordResp",description = "案件详情-出让记录响应实体")
public class AssetCaseTurnRecordResp {
    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("批次号")
    private String batchNo;

    @ApiModelProperty("类型")
    private String turnType;

    @ApiModelProperty("动作")
    private String action;

    @ApiModelProperty("受让公司")
    private String assignedSubject;

    @ApiModelProperty("操作人")
    private String  updatedBy;
}

