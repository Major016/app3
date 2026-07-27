package cn.caijiajia.aresplus.dto.req.caseinfo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Map;

/**
 * 同屏辅助权限校验请求
 *
 * @author shijianpeng
 */
@ApiModel("同屏辅助权限校验请求")
@Data
public class CaseScreenAssistAuthReq implements Serializable {
    private static final long serialVersionUID = 288235873888988039L;
    @NotBlank(message = "客户id必须传")
    @ApiModelProperty(value = "客户id", required = true)
    private String uid;
    @NotBlank(message = "辅助端id必须传")
    @ApiModelProperty(value = "辅助端id", required = true)
    private String helpId;
    @NotNull(message = "变量必须传")
    @ApiModelProperty(value = "变量", required = true)
    private Map<String, Object> variables;
}
