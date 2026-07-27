package cn.caijiajia.collection.common.bo.amque;

import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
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
public class QueryCollectionHistoryCustDetailBo {

    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date operationDate;

    @ApiModelProperty("类别")
    public String collectionActivitive ;

    @ApiModelProperty("处理")
    public String collectionCategory ;

    @ApiModelProperty("结果")
    public String operationResultDesc;

    @ApiModelProperty("联络人")
    public String contactPersonName;

    @ApiModelProperty("联系方式")
    @JSONField(serializeUsing = MobileLastSerializer.class)
    public String contactPhoneNum;

    @ApiModelProperty("操作人")
    public String nickName ;

    @ApiModelProperty("虚拟号")
    public String fakeNumber;

    @ApiModelProperty("备注")
    public String remark;

    @ApiModelProperty("批次号")
    public String phoneRecordSid;

}
