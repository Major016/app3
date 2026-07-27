package cn.caijiajia.collectioncore.common.resp;

import cn.caijiajia.collectioncore.common.vo.PredictListStrategyVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PredictListStrategyResp {

    Long total;

    List<PredictListStrategyVo> data;

}
