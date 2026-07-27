package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * ReductionUserDataReq
 *
 * @author shijianpeng
 */
@ApiModel(description = "减免用户数据获取请求")
@Data
public class ReductionUserDataReq implements Serializable {
    private static final long serialVersionUID = 2493657994144172576L;
    @ApiModelProperty("发起人id")
    @NotNull(message = "发起人id不能为空")
    private Long handlerId;
}