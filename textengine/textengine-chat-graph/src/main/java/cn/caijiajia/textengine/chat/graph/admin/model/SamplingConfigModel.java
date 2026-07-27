package cn.caijiajia.textengine.chat.graph.admin.model;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingConfigType;
import cn.caijiajia.textengine.chat.graph.common.constant.FlowSamplingMethod;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 采样配置 Model。
 *
 * @author AI
 * @date 2026-05-09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SamplingConfigModel {

    /** 采样配置ID（flow_sampling_config.id） */
    private Long samplingConfigId;

    /** 配置类型：DRY_RUN-空跑, GRAY-灰度 */
    private FlowSamplingConfigType configType;

    /** 采样方式：RATIO-按比例, COUNT-按条数 */
    private FlowSamplingMethod samplingType;

    /** 采样值：RATIO时为百分比(0-100), COUNT时为每天条数 */
    private Integer samplingValue;

    /** 持续天数（1-7），仅空跑使用 */
    private Integer durationDays;

    /** 开始时间 */
    private Date startAt;

    /** 结束时间 */
    private Date endAt;
}
