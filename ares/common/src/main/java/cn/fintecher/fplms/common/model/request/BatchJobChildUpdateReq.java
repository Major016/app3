package cn.fintecher.fplms.common.model.request;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * BatchJobChildUpdateReq
 *
 * @author shijianpeng
 */
@Data
public class BatchJobChildUpdateReq {
    @NotBlank(message = "批次号不能为空")
    private String batchNo;
    @NotBlank(message = "job类型不能为空")
    private String jobType;
    @NotBlank(message = "分片数不能为空")
    private String shardingItem;
    @NotBlank(message = "租户Code不能为空")
    private String tenantCode;
    @NotBlank(message = "目标job类型不能为空")
    private String targetJobType;
}