package cn.caijiajia.collectioncore.common.resp;

import cn.caijiajia.collectioncore.common.vo.CancelResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/7/21 11:19
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallCancelResp {

    /*
     *状态码
     */
    private Integer code;

    /*
     *响应信息
     */
    private String message;

    /*
     *响应信息
     */
    private List<CancelResult> data;
}
