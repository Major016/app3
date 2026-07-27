package cn.caijiajia.collectionchannel.dto.resp.lostcontactrepair;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 获取中间号响应 - 平安金服API返回
 *
 * @Author generated
 * @Date 2026/03/09
 * @Desc API 3. 获取中间号接口 - 响应
 *       API返回字段: code(状态码、业务编码), msg(消息), virtualNo(虚拟号)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryVirtualNumberResp {

    /**
     * 状态码、业务编码 (来自平安金服API)
     * 000 - 操作成功
     */
    private String code;

    /**
     * 消息提示
     */
    private String msg;

    /**
     * 虚拟号 - 用于最终外呼
     */
    private String virtualNo;

    public boolean isSuccess() {
        return "000".equals(code);
    }

    /**
     * Create a failed response with the given code and message.
     *
     * @param code the error code
     * @param msg the error message
     * @return a QueryVirtualNumberResp instance with failure status
     */
    public static QueryVirtualNumberResp fail(String code, String msg) {
        return QueryVirtualNumberResp.builder()
                .code(code)
                .msg(msg)
                .build();
    }

}

