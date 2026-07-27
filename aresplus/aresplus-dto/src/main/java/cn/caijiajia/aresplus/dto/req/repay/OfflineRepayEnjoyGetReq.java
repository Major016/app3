package cn.caijiajia.aresplus.dto.req.repay;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * OfflineRepayEnjoyGetReq
 *
 * @author shijianpeng
 */
@Data
public class OfflineRepayEnjoyGetReq {
    @ApiModelProperty(value = "客户号")
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;

    @ApiModelProperty(value = "当前登录用户信息", hidden = true)
    @NotNull(message = "当前登录用户信息不能为空")
    private BaseUserModel baseUserModel;
}
