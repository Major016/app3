package cn.caijiajia.collection.configuration;/**
 * @Auther: changyong
 * @Date: 2018/10/12 11:19
 * @Description:
 */

import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class RecordInfoSyncConf {

    private Integer threadNum = 20;
    private Integer pageSize = 500;

    private Map<String, String> agentUserId = Maps.newHashMap();

}
