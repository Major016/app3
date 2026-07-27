package cn.caijiajia.collectioncore.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author andone1024
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AiCallCountResp {

    /**
     * 外呼总次数
     */
    private Integer callCount;
    /**
     * 接通次数
     */
    private Integer connectedCount;



}
