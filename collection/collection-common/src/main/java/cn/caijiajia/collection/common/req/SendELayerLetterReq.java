package cn.caijiajia.collection.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @author xiongzixuan.
 * @date 2021/3/10.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendELayerLetterReq {

    /**
     * 请求流水号
     */
    @NotBlank(message = "reqSerial not null")
    private String reqSerial;

    /**
     * 电子律师函模版号
     */
    @NotBlank(message = "lawyerLetterCode not null")
    private String lawyerLetterCode;

    /**
     * 借款人uid
     */
    @NotBlank(message = "uid not null")
    private String uid;

    /**
     * 操作人
     */
    @NotBlank(message = "operator not null")
    private String operator;
}
