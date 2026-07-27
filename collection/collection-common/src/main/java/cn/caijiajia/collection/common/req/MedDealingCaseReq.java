package cn.caijiajia.collection.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * MedDealingCaseReq
 *
 * @author shijianpeng
 */
@ApiModel("调解中案件请求")
@Data
public class MedDealingCaseReq implements Serializable {
    private static final long serialVersionUID = -4237815714650443387L;
    @ApiModelProperty("客户Uid")
    private String uid;
    @ApiModelProperty("主催部门负责人名称")
    private String currentCollectorDeptRealName;
    @ApiModelProperty("逾期天数")
    private Long overdueDays;
}
