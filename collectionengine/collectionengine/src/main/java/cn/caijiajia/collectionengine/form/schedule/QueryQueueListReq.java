package cn.caijiajia.collectionengine.form.schedule;

import cn.caijiajia.collectionengine.form.PageRequest;
import lombok.Data;

@Data
public class QueryQueueListReq extends PageRequest {
    private String uploadTimeStart;
    private String uploadTimeEnd;
    private String queueName;
}
