package cn.caijiajia.collection.common.resp.callassist;

import cn.caijiajia.collection.common.vo.PhoneCircuitConfVo;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询全量线路前缀配置
 * @author qiumingli3368
 * @date 2024/07/02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "QueryCircuitConfResp")
public class QueryCircuitConfResp {

    /**
     * 线路前缀配置
     */
    private List<PhoneCircuitConfVo> data;
}