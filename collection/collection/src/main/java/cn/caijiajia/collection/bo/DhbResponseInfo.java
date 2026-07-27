package cn.caijiajia.collection.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 贷后帮响应数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DhbResponseInfo {

    /**
     * 响应数据，不同的接口返回的data数据格式不同需要转换
     */
    private String data;

    /**
     * 请求处理结果状态
     */
    private Boolean success;

    /**
     * 状态编码
     */
    private String code;

    /**
     * 说明信息
     */
    private String description;

}
