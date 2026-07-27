package cn.caijiajia.aresplus.dto.req.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ApplyReq {

    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    String uid;

    @ApiModelProperty("客户姓名")
    @NotBlank(message = "客户姓名不能为空")
    String customerName;

    @ApiModelProperty("减免原因")
    @NotBlank(message = "减免原因不能为空")
    String adjustReason;

    @ApiModelProperty("客户最大可减免金额")
    @NotNull(message = "客户最大可减免金额不能为空")
    BigDecimal uidMaxAdjustAmount;

    @ApiModelProperty("减免说明")
    @NotBlank(message = "减免说明不能为空")
    @Length(max = 500, message = "减免说明最多500字")
    String description;

    @ApiModelProperty(value = "调整范围")
    @NotBlank(message = "调整范围不能为空")
    public String adjustExceed;

    @ApiModelProperty(value = "调整分类")
    @NotBlank(message = "调整分类不能为空")
    public String adjustType;

    @ApiModelProperty("本次调整总金额(元)")
    @NotNull(message = "本次调整总金额不能为空")
    private BigDecimal adjustTotalAmount;

    @ApiModelProperty("文件id")
    private List<String> fileIdList;

    @ApiModelProperty(value = "赋强公证标识")
    private String needNotary = "NO";

}
