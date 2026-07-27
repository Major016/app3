package cn.caijiajia.themis.dto.resp.law;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * The type Law evidence info resp.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/18
 */
@Data
@ApiModel("案件详情-证据材料列表响应实体")
public class LawEvidenceInfoResp {
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("文件类型")
    private String fileType;
    @ApiModelProperty("文件类型")
    private String fileTypeDesc;
    @ApiModelProperty("文件名")
    private String fileName;
}
