package cn.caijiajia.aresjob.configuration;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分案配置
 * @author caijiajia
 * @date 2021/7/23
 * @description
 */

@Data
public class CaseAllotConfig implements Serializable {
    private static final long serialVersionUID = -4402076685247679236L;
    /**
     * 排除用户列表
     */
    private List<Long> excludeUserIds=new ArrayList<>();
    /**
     * 限制条数
     */
    private Integer limitNum=500;

    /**
     * 执行窗口-开始时间(小时)
     */
    private Integer windowStartHour=9;
    /**
     * 执行窗口-结束时间(小时)
     */
    private Integer windowEndHour=19;


}
