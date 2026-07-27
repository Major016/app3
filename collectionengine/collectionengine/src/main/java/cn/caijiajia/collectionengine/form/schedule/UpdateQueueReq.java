package cn.caijiajia.collectionengine.form.schedule;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/2/27
 */
@Data
public class UpdateQueueReq {
    @Positive
    private Long id;
    @NotBlank
    private String queueName;
    @Positive
    private Integer queueDistributeType;
    @Positive
    private Integer schedulingMode;
}
