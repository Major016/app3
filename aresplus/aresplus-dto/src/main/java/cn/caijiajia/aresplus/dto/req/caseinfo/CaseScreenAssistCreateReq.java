package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;

/**
 * 记录同屏辅助流水请求
 *
 * @author shijianpeng
 */
@ApiModel("记录同屏辅助流水请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class CaseScreenAssistCreateReq extends CurrentUserReq {
    private static final long serialVersionUID = 6538279003927676440L;
    @NotBlank(message = "客户号必须传")
    @ApiModelProperty(value = "客户号", required = true)
    private String caseNumber;
    @NotBlank(message = "话务Id必须传")
    @ApiModelProperty(value = "话务Id", required = true)
    private String callId;
}
