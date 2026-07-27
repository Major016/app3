package cn.caijiajia.collectionengine.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2021/11/15
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendELayerLetterReq {

    /**
     * 请求流水号
     */
    private String reqSerial;

    /**
     * 电子律师函模版号
     */
    private String lawyerLetterCode;

    /**
     * 借款人uid
     */
    private String uid;

    /**
     * 操作人
     */
    private String operator;
}
