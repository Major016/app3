package cn.caijiajia.collectioncore.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;


/**
 * @author andone1024
 * 经办的AI外呼任务推送给供应商请求实体
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AgentsAiCallTask {

    private String batchNo;

    private String staffNo;

    private Integer concurrencyNum;

    private List<AgentsAiCallTaskDetail> callList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AgentsAiCallTaskDetail{

        private String bizSerial;

        private String templateCode;

        private String caseNumber;

        private Long contId;

        private String outbondTarget;

        private String mobile;

        private String uid;

        private String name;

        private Map properties;

    }
}
