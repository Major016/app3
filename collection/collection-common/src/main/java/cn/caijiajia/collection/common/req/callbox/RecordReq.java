package cn.caijiajia.collection.common.req.callbox;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecordReq {
    @NotBlank(message = "callId不能为空")
    private String callId;

    @NotBlank(message = "called不能为空")
    private String called;

    @NotBlank(message = "agentId不能为空")
    private String agentId;
}
