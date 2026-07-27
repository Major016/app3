package cn.caijiajia.collection.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *
 * @author changyong
 * @date 2019/7/17 | 10:35 AM
 *
 * @Description
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SleepTime {

    // 处理还款消息休眠时间
    private long repaySuccessForYdm = 1000;


}
