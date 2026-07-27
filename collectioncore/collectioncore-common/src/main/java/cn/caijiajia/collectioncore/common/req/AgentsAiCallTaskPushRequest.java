package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;


/**
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "AgentsAiCallTaskPushRequest", description = "经办AI外呼任务推送请求实体")
public class AgentsAiCallTaskPushRequest {

    @NotBlank(message = "batchNo不能为空")
    @ApiModelProperty("批次号")
    private String batchNo;

    @NotBlank(message = "staffNo不能为空")
    @ApiModelProperty("坐席工号")
    private String staffNo;

    @NotNull(message = "concurrencyNum不能为空")
    @ApiModelProperty("并发数")
    private Integer concurrencyNum;

    @NotBlank(message = "templateCode不能为空")
    @ApiModelProperty("模板code")
    private String templateCode;

    @NotEmpty(message = "agentsAiCallTaskList不能为空")
    @ApiModelProperty("当前坐席ai外呼任务列表")
    @Valid
    private List<AgentsAiCallTask> agentsAiCallTaskList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AgentsAiCallTask {

        @NotBlank(message = "uid不能为空")
        @ApiModelProperty("用户id")
        private String uid;


        @ApiModelProperty("客户号")
        private String caseNumber;

    }
}
