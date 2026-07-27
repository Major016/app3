package cn.caijiajia.collectioncore.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictCallPushCaseConfigBo {

    /**
     * 分页数
     */
    private int pageSize=1000;

    /**
     * 工作线程
     */
    private int threadNum=20;
}
