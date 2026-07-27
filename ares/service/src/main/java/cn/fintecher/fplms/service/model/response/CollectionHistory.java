package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CollectionHistory {

    @ApiModelProperty("处理内容")
    private String handle;

    @ApiModelProperty("录入催记人员名称")
    private String nickName;

    @ApiModelProperty("录入时间")
    private String operationDate;

    @ApiModelProperty("处理结果")
    private String operationResultDesc;

    @ApiModelProperty("处理类别")
    private String type;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("备注内容")
    private String remark;

    @ApiModelProperty("联络人姓名")
    private String contactPersonName;

    @ApiModelProperty("联络方式")
    private String contactPhoneNum;

    @ApiModelProperty("虚拟号码")
    private String fakeNumber;

    @ApiModelProperty("录音编号")
    private String phoneRecordSid;

    @ApiModelProperty("标签")
    private String tag;
}
