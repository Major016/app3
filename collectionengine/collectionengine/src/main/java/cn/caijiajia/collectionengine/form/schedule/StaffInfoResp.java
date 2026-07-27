package cn.caijiajia.collectionengine.form.schedule;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Date;

@Data
public class StaffInfoResp {
    private Long id;
    private String scheduleUserName;
    private String scheduleRealName;
    private String queueName;
    private String fromGroup;
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
