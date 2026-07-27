package cn.caijiajia.collectionchannel.dto.resp.repair;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 修复失联响应数据项
 *
 * @author generated
 */
@ApiModel("修复失联响应数据项")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairLosserRespDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("消息")
    private String msg;
}
