package cn.caijiajia.collectionmeasure.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author admin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowAttachmentReq {

    @ApiModelProperty("类型")
    @NotBlank(message = "类型不能为空")
    private String type;

    @ApiModelProperty("唯一编码")
    @NotBlank(message = "唯一编码不能为空")
    private String businessCode;
}
