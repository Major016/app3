package cn.caijiajia.collection.configuration;

import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 *
 * @author changyong
 * @date 2018/10/12 | 上午11:19
 *
 * @Description
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ApiLogConf {

    // 是否日志记录
    Integer datahub_api_log_flag = 0;
    // 是否调取标签平台对比
    Integer datahub_query_api_flag = 0;

    // 输入项和标签平台映射关系
    private Map<String, String> datahubFeaturehubRel = Maps.newHashMap();

    // 接口日志记录开关
    private List<String> apiLogMethodListConf = Lists.newArrayList();

}
