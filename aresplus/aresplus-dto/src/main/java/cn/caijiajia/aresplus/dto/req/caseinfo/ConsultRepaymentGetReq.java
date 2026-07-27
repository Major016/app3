package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 协商还款详情
 *
 * @author shijianpeng
 */
@Data
public class ConsultRepaymentGetReq {
    @ApiModelProperty("id")
    @NotNull(message = "id不能为空")
    private String id;
    @ApiModelProperty(value = "当前用户信息", hidden = true)
    private BaseUserModel baseUserModel;
}
