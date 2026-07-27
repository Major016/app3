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
 * @date 2018/10/12 | 上午11:19
 *
 * @Description
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class OutsourcingRecordConf {

    private Integer threadNum = 20;
    private Integer pageSize = 500;

    Map<String, String> fileParse = Maps.newHashMap();

}
