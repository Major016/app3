package cn.caijiajia.collection.common.resp.daihoubang;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DhbBaseResp {

    /**
     * 请求处理结果
     */
    private boolean success;

    /**
     * 状态编码
     */
    private String code;

    /**
     * 说明
     */
    private String description;
}
