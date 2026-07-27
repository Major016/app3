package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/20 11:20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallSendGetWayResp {

    /*
     *请求响应码
     */
    private Integer code;

    /*
     *请求响应信息
     */
    private String message;

    /*
     *外呼流水号
     */
    private String bizSerial;

}
