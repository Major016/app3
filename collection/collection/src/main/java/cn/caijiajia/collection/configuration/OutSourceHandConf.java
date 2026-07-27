package cn.caijiajia.collection.configuration;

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
public class OutSourceHandConf {

    // 每手对应的列
    private Map<String,Map<String, String>> outSourceHandCol = Maps.newHashMap();

    // 邮件抄送的人列表
    private List<String> copyEmail = Lists.newArrayList();

}
