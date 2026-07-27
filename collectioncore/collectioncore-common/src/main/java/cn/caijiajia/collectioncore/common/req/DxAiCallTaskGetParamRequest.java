package cn.caijiajia.collectioncore.common.req;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * DxAiCallTaskGetParamRequest
 * @author liuxiang2640
 * @date 2024/09/09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "DxAiCallTaskGetParamRequest", description = "通知中心电销AI外呼任务参数查询实体")
public class DxAiCallTaskGetParamRequest {
    /**
     *案件id
     */
    @NotBlank
    private String orderId;


}
