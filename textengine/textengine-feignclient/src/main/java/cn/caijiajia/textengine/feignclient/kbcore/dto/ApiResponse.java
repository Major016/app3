package cn.caijiajia.textengine.feignclient.kbcore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 数禾标准响应包装类
 *
 * <p>匹配 kbcore 服务的响应格式：ListDataResp</p>
 *
 * @param <T> 响应数据的类型
 * @author zhangshixi + claude
 * @since 2026-03-03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /**
     * 响应码
     */
    private String respCode;

    /**
     * 响应消息
     */
    private String respMsg;

    /**
     * 数据列表
     */
    private T dataList;

    /**
     * 判断是否成功
     *
     * @return true 表示成功
     */
    public Boolean getSuccess() {
        return "000000".equals(respCode) || "200".equals(respCode);
    }

    /**
     * 获取响应码（兼容旧代码）
     */
    public String getCode() {
        return respCode;
    }

    /**
     * 获取响应消息（兼容旧代码）
     */
    public String getMessage() {
        return respMsg;
    }

    /**
     * 获取数据（兼容旧代码）
     */
    public T getData() {
        return dataList;
    }
}
