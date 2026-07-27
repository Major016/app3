package cn.caijiajia.collectioncore.common.req.cycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/03/31
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "CustomerRequest", description = "客户对象请求实体")
public class Customer {

    @NotNull
    @ApiModelProperty("被呼叫人客户系统中的唯一标识")
    private String id;

    @NotNull
    @ApiModelProperty("被呼叫人电话号码")
    private String phone;

    @NotNull
    @ApiModelProperty("被呼叫人姓名")
    private String name;

    @ApiModelProperty("被呼叫人在客户系统中的链接")
    private String url;

    @ApiModelProperty("用户自定义的字段")
    private Map<String, String> user_defined_values;
}
