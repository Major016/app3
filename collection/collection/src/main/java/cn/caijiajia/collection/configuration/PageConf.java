package cn.caijiajia.collection.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
public class PageConf {

    private Integer pageSize = 10;

}
