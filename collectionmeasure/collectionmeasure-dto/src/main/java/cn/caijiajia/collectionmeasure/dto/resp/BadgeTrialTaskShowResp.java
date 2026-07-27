package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * BadgeTrialTaskShowResp
 * @author sukailiang
 * @date 2023/09/08
 * description: SupplierAddReq
 */
@Getter
@Setter
public class BadgeTrialTaskShowResp {

    @ApiModelProperty("试跑任务编号")
    private String taskId;

    @ApiModelProperty("方案日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date measureDate;

    @ApiModelProperty("状态")
    private Integer taskStatus;

    @ApiModelProperty("状态描述")
    private String taskStatusDesc;

    @ApiModelProperty("失败原因")
    private String failMsg;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("操作人")
    private String operatorName;
}
