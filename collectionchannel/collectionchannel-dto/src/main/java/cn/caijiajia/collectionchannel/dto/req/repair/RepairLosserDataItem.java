package cn.caijiajia.collectionchannel.dto.req.repair;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 修复失联数据项
 *
 * @author generated
 */
@ApiModel("修复失联数据项")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepairLosserDataItem implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "卡号", required = true)
    @NotBlank(message = "cardId不能为空")
    private String cardId;

    @ApiModelProperty(value = "手机号", required = false)
    private String phone;

    @ApiModelProperty(value = "CID", required = false)
    private String cid;
}
