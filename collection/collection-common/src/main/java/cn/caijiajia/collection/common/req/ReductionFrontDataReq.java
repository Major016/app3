package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 获取贷后经办、客户减免数据
 *
 * @author shijianpeng
 */
@Data
public class ReductionFrontDataReq implements Serializable {
    private static final long serialVersionUID = -1844421596528681347L;
    @ApiModelProperty(value = "贷后经办Id")
    private Long handlerId;
    @ApiModelProperty(value = "客户uid")
    private String uid;
}
