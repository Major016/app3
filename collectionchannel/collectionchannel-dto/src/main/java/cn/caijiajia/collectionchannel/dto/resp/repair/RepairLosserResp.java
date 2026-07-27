package cn.caijiajia.collectionchannel.dto.resp.repair;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 修复失联响应
 *
 * @author generated
 */
@ApiModel("修复失联响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairLosserResp implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("响应码")
    private String code;

    @ApiModelProperty("响应消息")
    private String msg;

    @ApiModelProperty("响应数据")
    private List<RepairLosserRespDataItem> data;
}
