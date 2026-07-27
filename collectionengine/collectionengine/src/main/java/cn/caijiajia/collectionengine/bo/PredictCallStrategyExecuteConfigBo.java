package cn.caijiajia.collectionengine.bo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictCallStrategyExecuteConfigBo {

    /**
     * 线程数
     */
    private Integer threadNum=20;


    /**
     * 分案的分页数
     */
    private Integer caseNum=1000;
}
