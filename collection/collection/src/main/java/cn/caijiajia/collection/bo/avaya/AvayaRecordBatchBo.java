package cn.caijiajia.collection.bo.avaya;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvayaRecordBatchBo {
    private Long id;

    private String callId;

    private String called;

    private String s3Url;

    private String agentId;

}
