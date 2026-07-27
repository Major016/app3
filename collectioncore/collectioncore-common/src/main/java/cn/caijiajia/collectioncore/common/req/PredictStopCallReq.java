package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "PredictStopCallReq", description = "停催请求实体")
public class PredictStopCallReq {
    /**
     * 指旺联系人id
     */
    @ApiModelProperty("指旺联系人id")
    private Long contId;
    /**
     * 客户的uid
     */
    @ApiModelProperty("客户的uid")
    private String uid;
    /**
     * 联系人姓名
     */
    @ApiModelProperty("联系人姓名")
    private String name;
    /**
     * 联系人电话
     */
    @ApiModelProperty("联系人电话")
    private String phone;
    /**
     * 停催方式
     */
    @ApiModelProperty("停催方式")
    private String type;
}
