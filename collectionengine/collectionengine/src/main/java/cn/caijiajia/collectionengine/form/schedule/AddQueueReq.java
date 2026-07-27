package cn.caijiajia.collectionengine.form.schedule;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

@Data
public class AddQueueReq {
    @NotBlank
    private String queueName;
    @Positive
    private Integer queueDistributeType;
    @Positive
    private Integer schedulingMode;
}
