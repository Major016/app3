package cn.caijiajia.themis.dto.req.mediate;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * @Author qiumingli3368
 * @Description
 * @Date 2024/7/30
 */
@Data
@ApiModel(value = "GetMedContractReq",description = "获取立案通知书")
public class GetMedContractReq {

    @ApiModelProperty("案件流水号")
    @NotEmpty(message = "案件流水号不能为空")
    private String medSerial;
}
