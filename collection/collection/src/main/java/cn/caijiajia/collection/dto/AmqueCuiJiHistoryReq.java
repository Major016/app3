package cn.caijiajia.collection.dto;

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
public class AmqueCuiJiHistoryReq {

    private String uid;

    private Date startDate;

    private Date endDate;

    private Integer pages;

    private Integer pageNo;

    @ApiModelProperty("类别")
    private String type;

    @ApiModelProperty("联络人")
    private String contactPersonName;

    @ApiModelProperty("处理")
    private String handle;

    @ApiModelProperty("结果")
    private String operationResultDesc;

    @ApiModelProperty("作业人员")
    private String nickName;

}
