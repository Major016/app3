package cn.caijiajia.collectionengine.form.schedule;

import cn.caijiajia.collectionengine.form.PageRequest;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class QueryStaffListReq extends PageRequest {
    @NotNull
    private Long queueId;

    private String scheduleUserName;

    private String scheduleRealName;

    private String fromGroup;

}
