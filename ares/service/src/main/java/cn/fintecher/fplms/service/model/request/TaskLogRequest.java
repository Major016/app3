package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.TaskStatus;
import cn.fintecher.fplms.common.enums.TaskType;
import cn.fintecher.fplms.entity.domain.QRuleCode;
import cn.fintecher.fplms.entity.domain.QTaskLog;
import cn.hutool.core.date.DateUtil;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;


import java.util.Date;
import java.util.Objects;

/**  分案任务
 * @Author: chenyuhu
 * @Date: 2021/6/17 17:16
 * @Description:
 */
@Data
public class TaskLogRequest {

    @ApiModelProperty("任务ID")
    private Long id;

    @ApiModelProperty("任务批次")
    private String batchNo;

    @ApiModelProperty("任务状态")
    private TaskStatus taskStatus;

    @ApiModelProperty("任务类型")
    private TaskType taskType;

    @ApiModelProperty("开始时间")
    private Date startAt;

    @ApiModelProperty("结束时间")
    private Date endAt;

    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QTaskLog qTaskLog = QTaskLog.taskLog;
        if(id!=null){
            booleanBuilder.and(qTaskLog.id.eq(id));
        }
        if(Objects.nonNull(taskStatus)){
            booleanBuilder.and(qTaskLog.taskStatus.eq(taskStatus));
        }
        if(Objects.nonNull(taskType)){
            booleanBuilder.and(qTaskLog.taskType.eq(taskType));
        }
        if (Objects.nonNull(batchNo)){
            booleanBuilder.and(qTaskLog.batchNo.eq(batchNo));
        }
        if (startAt!=null && endAt!=null){
            booleanBuilder.and(qTaskLog.createdAt.goe(startAt));
            booleanBuilder.and(qTaskLog.createdAt.loe(DateUtil.offsetDay(endAt,1)));
        }
        return booleanBuilder;
    }
}
