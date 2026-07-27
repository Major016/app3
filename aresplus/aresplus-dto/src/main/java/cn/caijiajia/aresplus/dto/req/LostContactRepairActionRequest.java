package cn.caijiajia.aresplus.dto.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 失联修复动作请求。
 *
 * <p>该对象由经营计划动作触发，既承载动作侧流水信息，
 * 也携带案件唯一标识，方便 aresplus 在动作执行侧直接完成失联修复报送。</p>
 *
 * @author shijianpeng
 */
@Data
@ApiModel(value = "失联修复动作请求")
public class LostContactRepairActionRequest implements Serializable {
    private static final long serialVersionUID = -4236701114836694703L;

    /**
     * 任务 ID，用于关联原始动作任务。
     */
    @ApiModelProperty(value = "taskId", required = true)
    @NotBlank(message = "缺少必填参数taskId")
    private String taskId;

    /**
     * 业务流流水号，用于幂等和排查。
     */
    @ApiModelProperty(value = "业务流流水号", required = true)
    @NotBlank(message = "缺少必填参数业务流流水号bizSerial")
    private String bizSerial;

    /**
     * 单次动作执行流水号。
     */
    @ApiModelProperty(value = "动作执行流水号", required = true)
    @NotBlank(message = "缺少必填参数动作执行流水号actionSerial")
    private String actionSerial;

    /**
     * 案件号。
     */
    @ApiModelProperty(value = "客户号", required = true)
    @NotBlank(message = "缺少必填参数客户号caseNumber")
    private String caseNumber;

    /**
     * 客户 UID。
     */
    @ApiModelProperty(value = "客户UID", required = true)
    @NotBlank(message = "缺少必填参数客户UID")
    private String uid;
}
