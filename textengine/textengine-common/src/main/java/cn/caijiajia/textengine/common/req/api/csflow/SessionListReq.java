package cn.caijiajia.textengine.common.req.api.csflow;

import cn.caijiajia.textengine.common.req.PageReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import java.util.Date;
import java.util.List;

/**
 * 查询会话列表请求。
 *
 * @author wuyongle
 * @date 2026-05-19
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "SessionListReq", description = "查询会话列表请求")
@SuperBuilder
public class SessionListReq extends PageReq {

    @NotBlank(message = "流程编码不能为空")
    @ApiModelProperty(value = "流程编码", required = true)
    private String flowCode;

    @ApiModelProperty(value = "版本号（为空则查询所有版本）")
    private Integer version;

    @ApiModelProperty(value = "会话状态：WAITING_INPUT-等待用户输入, COMPLETED-已完成, ERROR-异常")
    private List<String> status;

    @ApiModelProperty(value = "开始时间起（yyyy-MM-dd HH:mm:ss）")
    private Date startTimeFrom;

    @ApiModelProperty(value = "开始时间止（yyyy-MM-dd HH:mm:ss）")
    private Date startTimeTo;
}
