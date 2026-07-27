package cn.caijiajia.collectionengine.form.schedule;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import javax.validation.constraints.Positive;
import java.util.Date;

@Data
public class QueueResp {
    private Long id;
    private String queueName;
    private Integer queueNum;
    private String updatedBy;
    private String createdBy;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
    private Integer queueDistributeType;
    @Positive
    private String schedulingModeDesc;
    @Positive
    private Integer schedulingMode;
}
