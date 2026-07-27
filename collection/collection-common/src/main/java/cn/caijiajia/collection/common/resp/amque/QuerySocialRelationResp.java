package cn.caijiajia.collection.common.resp.amque;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuerySocialRelationResp {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("是否本人")
    private boolean isSelf;

    @ApiModelProperty("客户关系")
    private String relationship;

    @ApiModelProperty("客户姓名")
    private String name;

    @ApiModelProperty("联系人类型")
    private String phoneType;
}
