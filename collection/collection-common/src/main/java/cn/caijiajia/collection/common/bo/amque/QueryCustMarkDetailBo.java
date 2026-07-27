package cn.caijiajia.collection.common.bo.amque;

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
public class QueryCustMarkDetailBo {

    @ApiModelProperty("注记操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    public Date operatorDate;

    @ApiModelProperty("注记内容")
    public String remark;

    @ApiModelProperty("操作人")
    public String nickName;

}
