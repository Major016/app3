package cn.caijiajia.collection.domain.batch;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MoreInformation {


    @ApiModelProperty("callTime")
    private Date callTime;

    @ApiModelProperty("通话时长(秒)")
    private Integer talkLengthSecond;

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("坐席userId")
    private String userId;

    @ApiModelProperty("坐席姓名")
    private String staffRealName;

    @ApiModelProperty("坐席类型")
    private String staffType;

    @ApiModelProperty("接听时间")
    private Date beginTime;

    @ApiModelProperty("挂断时间")
    private Date endTime;

    @ApiModelProperty("主叫号码")
    private String ani;

    @ApiModelProperty("被叫号码")
    private String dnis;

}
