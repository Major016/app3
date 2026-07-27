package cn.caijiajia.collectionengine.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.Date;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BatchJobStatusAddReq {

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * job类型,不允许为空
     */
    @NotBlank(message = "jobType is not null")
    private String jobType;

    /**
     * 目标状态，不允许为空
     */
    @NotBlank(message = "targetStatus is not null")
    private String targetStatus;

    /**
     * 原job状态,若请求体中原状态不为空，则会根据原状态及jobType查找job并更新成目标状态
     */
    private String sourceStatus;

    /**
     * 当天时间
     */
    private Date currentDate;
}
