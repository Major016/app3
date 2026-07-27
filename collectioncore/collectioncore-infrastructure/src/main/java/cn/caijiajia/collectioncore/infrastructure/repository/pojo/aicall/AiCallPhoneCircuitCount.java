package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.Data;

@Data
public class AiCallPhoneCircuitCount {
    /**
     * 线路前缀
     */
    private String phoneCircuit;
    /**
     * count
     */
    private Long count;


}
