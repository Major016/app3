package cn.caijiajia.collection.configuration;


import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 *
 * @author changyong
 * @date 2020/3/13 | 10:27 AM
 *
 * @Description
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OutFlowConfParamConf {

    // 报文网关信息
    private String appId;
    // 推送接口
    private String uploadEnterInter;
    // 更新接口
    private String updateEnterInter;

    // 特殊参数
    Map<String, String> param = Maps.newHashMap();

}
