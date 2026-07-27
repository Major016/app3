package cn.caijiajia.collection.common.resp;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AoChuangResp
 *
 * @Description : 奥创响应参数
 * @Date : 2021/9/24 11:47 上午
 * @Version : 1.0.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AoChuangResp {

    private String code;
    /**
     * 任务id
     */
    private String taskId;


}
