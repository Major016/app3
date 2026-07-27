package cn.caijiajia.collection.common.bo.amque;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QueryCustPhoneDetailBo {

    @ApiModelProperty("联系人id")
    public Long id;

    @ApiModelProperty("号码类型")
    public String relationship;

    @ApiModelProperty("联系人姓名")
    public String name;

    @ApiModelProperty("电话类型")
    public String phoneCategory;

    @ApiModelProperty("电话号码")
    @JSONField(serializeUsing = MobileLastSerializer.class)
    public String phoneNumber;

    @ApiModelProperty("是否本人 1是 0否")
    public String isSelf;

    @ApiModelProperty(value = "号码标签")
    private String tagsAndStatus;

    @ApiModelProperty(value = "号码归属地")
    private String phoneHome;

}
