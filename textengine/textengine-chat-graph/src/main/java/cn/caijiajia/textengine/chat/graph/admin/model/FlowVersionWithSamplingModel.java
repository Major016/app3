package cn.caijiajia.textengine.chat.graph.admin.model;

import cn.caijiajia.textengine.chat.graph.common.constant.FlowVersionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 流程版本及采样配置 Model。
 *
 * @author AI
 * @date 2026-05-09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowVersionWithSamplingModel {

    /** 版本记录ID（flow_version.id） */
    private Long flowVersionId;

    /** 版本号 */
    private Integer version;

    /** 流程名称 */
    private String flowName;

    /** 流程级别 */
    private String flowLevel;

    /** 版本状态 */
    private FlowVersionStatus status;

    /** 配置原文（YAML/JSON） */
    private String configContent;

    /** 画布布局 */
    private String canvasLayout;

    /** 版本备注 */
    private String remark;

    /** 发布时间 */
    private Date publishedAt;

    /** 采样配置列表 */
    private List<SamplingConfigModel> samplingConfigs;
}
