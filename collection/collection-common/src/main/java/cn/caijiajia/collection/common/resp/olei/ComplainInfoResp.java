package cn.caijiajia.collection.common.resp.olei;

import cn.caijiajia.collection.common.serialzer.MobileSerializer;
import cn.caijiajia.collection.common.serialzer.NameSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author fanisty
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel
public class ComplainInfoResp {

    @ApiModelProperty("自动编号")
    private Long id;

    @ApiModelProperty("催收时间")
    private Long oprTim;

    @JSONField(serializeUsing = MobileSerializer.class)
    @ApiModelProperty("联络方式")
    private String cldNum;

    @JSONField(serializeUsing = NameSerializer.class)
    @ApiModelProperty("联系人姓名")
    private String cttNam;

    @ApiModelProperty("联系人关系")
    private String cttRtl;

    @ApiModelProperty("信息类型")
    private String rmkTyp;

    @ApiModelProperty("信息内容")
    private String rmk;
}
