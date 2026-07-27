package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.service.model.ReductionCustomerModel;
import cn.fintecher.fplms.service.model.ReductionUserModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 减免前置数据响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReductionFrontDataResponse", description = "减免前置数据响应")
@Data
public class ReductionFrontDataResponse implements Serializable {
    private static final long serialVersionUID = -8622326190010184719L;
    @ApiModelProperty(value = "经办信息")
    private ReductionUserModel user;
    @ApiModelProperty(value = "客户信息")
    private ReductionCustomerModel customer;
}
