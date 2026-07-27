package cn.caijiajia.aresplus.domain.bo.config;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/7/18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FundBackConfig {
    @ApiModelProperty("资金包")
    private List<String> assetId = new ArrayList<>();

    @ApiModelProperty("回购提示信息")
    private String fundBackMsg;
}
