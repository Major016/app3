package cn.caijiajia.collection.configuration;

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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
public class AvayaDelConf {

    private Integer threadNum = 20;
    private Integer pageSize = 500;

    private Long minId = 0l;
    private Long maxId = 100l;

    private List<String> sourceIds = Lists.newArrayList();

}
