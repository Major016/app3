
package cn.fintecher.fplms.service.model.response;


import cn.fintecher.fplms.service.model.request.FollowupAttributeDTO;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FollowupRecordResponse {

    @ApiModelProperty("催记表主键")
    private Long id;

    @ApiModelProperty("外呼唯一流水")
    private String callId;

    @ApiModelProperty("呼叫类型")
    private String callType;

    @ApiModelProperty("联系人姓名")
    private String contName;

    @ApiModelProperty("社会关系")
    private String relationShip;

    @ApiModelProperty("电话号码")
    private String targetPhone;

    @ApiModelProperty("电话码")
    private String phoneCode;

    @ApiModelProperty("拨打时间")
    @JSONField(format = "HH:mm:ss")
    private Date callTime;

    @ApiModelProperty("结束时间")
    @JSONField(format = "HH:mm:ss")
    private Date endTime;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty("备注")
    private String followContent;

    @ApiModelProperty("操作时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("客户特征")
    private List<FollowupAttributeDTO> attributeList;

}
