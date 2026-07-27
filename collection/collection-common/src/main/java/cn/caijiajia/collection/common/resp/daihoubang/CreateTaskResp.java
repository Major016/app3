package cn.caijiajia.collection.common.resp.daihoubang;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTaskResp extends DhbBaseResp{

    /**
     * 任务Id
     */
    private String taskId;

}
