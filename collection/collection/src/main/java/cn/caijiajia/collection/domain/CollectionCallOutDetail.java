package cn.caijiajia.collection.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CollectionCallOutDetail {

    @ApiModelProperty("联系人名称")
    private String contactsName;

    @ApiModelProperty("联系人手机号")
    private String contactsTelphone;

    @ApiModelProperty("联系人关系")
    private String contactsRelationShip;

    @ApiModelProperty("联系时间")
    private Date contactTime;

    @ApiModelProperty("处理结果")
    private String result;

    @ApiModelProperty("备注")
    private String memo;

    @ApiModelProperty("催收内容")
    private String collectionContent;

}
