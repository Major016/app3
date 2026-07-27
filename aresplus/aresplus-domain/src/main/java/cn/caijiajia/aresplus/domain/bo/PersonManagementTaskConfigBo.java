package cn.caijiajia.aresplus.domain.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/5/17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonManagementTaskConfigBo {
    /**
     * 人员管理任务配置生效时间限制起始值
     */
    private String effectiveTimeStart="10:00:00";
    /**
     * 人员管理任务配置生效时间限制结束值
     */
    private String effectiveTimeEnd="22:00:00";

    /**
     * 人员管理任务配置变更人总数限制
     */
    private int personLimit=50;

    /**
     * 人员管理自动化排班率-协催队列code
     */
    List<String> assistModuleCodes = new ArrayList<>();

    /**
     * 人员管理自动化排班率-协催人员类型code
     */
    List<String> assistPersonTypeCodes = new ArrayList<>();

}
