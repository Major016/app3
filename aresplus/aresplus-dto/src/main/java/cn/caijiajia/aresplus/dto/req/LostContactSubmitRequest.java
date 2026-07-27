package cn.caijiajia.aresplus.dto.req;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 失联修复报送请求。
 *
 * <p>人工发起时前端只需要传案件号，操作人信息由 controller 补入，
 * 避免工作台直接拼接复杂的用户上下文。</p>
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "失联修复报送请求")
public class LostContactSubmitRequest implements Serializable {
    private static final long serialVersionUID = -5779444584921562569L;

    /**
     * 当前工作台案件号。
     */
    @ApiModelProperty(value = "客户号", required = true)
    @NotBlank(message = "客户号不能为空")
    private String caseNumber;

    /**
     * 当前登录人简化信息，由 controller 在转发前补齐。
     */
    @ApiModelProperty(value = "用户信息", hidden = true)
    private BaseUserModel baseUserModel;
}
