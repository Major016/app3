package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 19:07
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallQueryStatusResp {

    /*
     *请求响应码
     */
    private String mobile;

    /*
     *请求响应信息
     */
    private Integer status;

    /*
     *外呼流水号
     */
    private String bizSerial;
}
