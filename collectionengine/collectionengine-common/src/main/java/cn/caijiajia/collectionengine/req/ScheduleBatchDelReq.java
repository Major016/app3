package cn.caijiajia.collectionengine.req;

import lombok.Data;

import java.util.List;

@Data
public class ScheduleBatchDelReq {

    /**
     *  排班任务编码
     */
    List<String> scheduleCodeList;

}
