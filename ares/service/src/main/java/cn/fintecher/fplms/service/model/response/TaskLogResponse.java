package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.common.enums.TaskType;
import cn.fintecher.fplms.entity.domain.QTaskLog;
import com.alibaba.fastjson.annotation.JSONField;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.util.Date;
import java.util.Objects;

/**  分案任务
 * @Author: chenyuhu
 * @Date: 2021/6/17 17:16
 * @Description:
 */
@Data
public class TaskLogResponse {

    @ApiModelProperty("任务ID")
    private Long id;

    @ApiModelProperty("任务ID")
    private String batchNo;

    @ApiModelProperty("任务状态")
    private TaskStatus taskStatus;

    @ApiModelProperty("任务类型")
    private TaskType taskType;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty("总案件数")
    private Integer caseCount;

    @ApiModelProperty("催收资源数量")
    private Integer handleCount;

    @ApiModelProperty("选择的规则码信息")
    private String ruleCodes;

    @ApiModelProperty("失败原因")
    private String failReason;

    @ApiModelProperty("操作人ID")
    private Long createdId;

    @ApiModelProperty("操作人姓名")
    private String createdRealName;

}
