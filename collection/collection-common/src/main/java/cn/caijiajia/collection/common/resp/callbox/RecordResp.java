package cn.caijiajia.collection.common.resp.callbox;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecordResp {
    private String callId;

    private String called;

    private String agentId;

    private String duration;
}
