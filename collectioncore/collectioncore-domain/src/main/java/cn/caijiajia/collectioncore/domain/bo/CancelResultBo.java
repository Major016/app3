package cn.caijiajia.collectioncore.domain.bo;

import cn.caijiajia.collectioncore.common.vo.CancelResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2021/8/10 21:09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CancelResultBo {
    /*
     *外呼取消流水
     */
    private String cancelBizSerial;

    /*
     *用户id
     */
    private String uid;

    /*
     *结果
     */
    private List<CancelResult> cancelResults;

   /* public static void main(String[] args) {
        String str="{\"code\":200,\"mobile\":\"1369***82\",\"bizSerial\":\"42bf58fe-a657-4827-81c2-1912f13d0091\",\"status\":1}";
        AiCallQueryStatusResp callQueryStatusResp= JSON.parseObject(str,AiCallQueryStatusResp.class);
        System.out.println(callQueryStatusResp.getStatus()== CallStatus.WAITING.getCode());
    }*/
}
