package cn.caijiajia.collectioncore.common.resp;

import cn.caijiajia.collectioncore.common.vo.AiCallRecordVo;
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
public class AiCallQueryResultResp {

    private Integer code;

    private String message;

    private AiCallRecordVo aiCallRecord;
}
