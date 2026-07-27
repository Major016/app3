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
 * 开关标志
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class FlagConf {

    // 人行是否切换新表
    private Integer col_user_credit = 0;

}
