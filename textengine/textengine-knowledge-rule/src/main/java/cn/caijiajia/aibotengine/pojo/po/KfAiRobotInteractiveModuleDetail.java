package cn.caijiajia.aibotengine.pojo.po;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * KF AI 机器人交互模块详情
 *
 * @author 刘祥
 * @date 2021/9/27 10:01
 */
@Data
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KfAiRobotInteractiveModuleDetail {
    /**
     *  主键
     */
    private Long id;
    /**
     * 绑定的主模块主键
     */
    private Long moduleId;
    /**
     * 模块状态,OFFLINE:下线,IN_REVIEW:审核中,PASS:上线
     */
    private String status;
    /**
     * 模块详情
     */
    private String detail;
    /**
     * 版本
     */
    private Integer version;
    /**
     * 删除标识，1软删除 0正常
     */
    private Integer delFlag;
    /**
     * BPM状态,FAIL:调用BPM接口失败,IN_REVIEW:审核中,PASS:审核通过,NO_PASS:审核不通过
     */
    private String bpmStatus;
    /**
     * BPM工单流水号
     */
    private String bpmBizSerial;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 数据库创建时间
     */
    private Date updatedAt;
    /**
     * 数据库更新时间
     */
    private Date createdAt;
}