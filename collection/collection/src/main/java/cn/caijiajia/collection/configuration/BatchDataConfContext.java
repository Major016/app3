package cn.caijiajia.collection.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class BatchDataConfContext {
    //trigger可指定参数
    private BatchTypeEnum batchType;//批量场景

    private int limit = 1000;

    private String day;


    //context参数
    private int thread = 5;

    private String batchNo;

}
