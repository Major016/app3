package cn.caijiajia.collectionengine.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/12/13 13:24
 */

@Data
public class EmptyTaskRequest {

    /*
     * 任务id
     */
    private String taskId;

    /*
     * 执行状态
     */
    private String status;

    /*
     * 创建时间-开始
     */
    private String beginTime;

    /*
     * 创建时间-结束
     */
    private String endTime;

    /*
     * 创建人
     */
    private String createdBy;

    /*
     * 页码
     */
    private int pageNo;
    /*
     * 每页条数
     */
    private int pageSize;
}
