package cn.fintecher.fplms.common.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * BatchJobUpdateReq
 *
 * @author shijianpeng
 */
@Data
public class BatchJobUpdateReq {
    @NotBlank(message = "批次号不能为空")
    private String batchNo;
    @NotBlank(message = "job类型不能为空")
    private String jobType;
    @NotBlank(message = "租户Code不能为空")
    private String tenantCode;
    @NotBlank(message = "目标状态不能为空")
    private String targetStatus;
}