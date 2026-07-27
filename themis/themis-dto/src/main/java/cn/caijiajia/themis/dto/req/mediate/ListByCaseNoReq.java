package cn.caijiajia.themis.dto.req.mediate;


import cn.caijiajia.themis.dto.req.vcode.VcodeReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * @Author qiumingli3368
 * @Description：ListByCaseNoReq
 * @Date 2024/7/30
 */
@Data
@ApiModel(value = "ListByCaseNoReq",description = "根据条件案件号查询")
public class ListByCaseNoReq implements Serializable {

    private static final long serialVersionUID = -8487198425746564978L;

    @ApiModelProperty("调解案件号")
    @NotEmpty(message = "调解案件号不能为空")
    private String medNo;

    @ApiModelProperty("被申请人联系人电话")
    @NotEmpty(message = "被申请人联系人电话不能为空")
    private String respondentPhone;

    @ApiModelProperty("验证码入参")
    private VcodeReq vcodeReq;

    @ApiModelProperty("调解中心代码")
    private String medCenterCode;
}
