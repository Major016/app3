package cn.caijiajia.collectionmeasure.dto.resp;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author duanchengmin
 * @version 1.0
 */
@Data
public class TaskListResp {
    @ApiModelProperty("任务id")
    private String taskId;
    @ApiModelProperty("使用场景")
    private String scene;
    @ApiModelProperty("方案名称")
    private String planName;
    @ApiModelProperty("测算日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date measureDate;
    @ApiModelProperty("操作人")
    private String operator;
    @ApiModelProperty("状态")
    private String status;
    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
