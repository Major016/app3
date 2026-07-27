package cn.caijiajia.themis.dto.req.mediate;


import cn.caijiajia.themis.dto.req.vcode.VcodeReq;
import cn.caijiajia.themis.dto.serializer.PriceToFenSerializer;
import cn.caijiajia.themis.dto.serializer.PriceToYuanSerializer;
import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Author qiumingli3368
 * @Description：ListByIdCardReq
 * @Date 2024/7/30
 */
@Data
@ApiModel(value = "ListByIdCardReq",description = "根据条件证件号查询")
public class ListByIdCardReq implements Serializable {

    private static final long serialVersionUID = -8487198425746564978L;

    @ApiModelProperty("被申请人姓名")
    @NotEmpty(message = "被申请人姓名不能为空")
    private String respondentName;

    @ApiModelProperty("被申请人证件号")
    @NotEmpty(message = "被申请人证件号不能为空")
    private String respondentIdCard;

    @ApiModelProperty("被申请人联系人电话")
    @NotEmpty(message = "被申请人联系人电话不能为空")
    private String respondentPhone;

    @ApiModelProperty("验证码入参")
    private VcodeReq vcodeReq;

    @ApiModelProperty("调解中心代码")
    private String medCenterCode;
}
