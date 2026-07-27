package cn.caijiajia.collection.dto;


import cn.caijiajia.collection.common.constant.QualityInspectionEntityTypeEnum;
import cn.caijiajia.collection.common.constant.annotation.EnumValid;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class QualityInspectionDtlDTO {
    /**
     * 质检录音唯一键，与「质检结果主体信息」作外键关联
     */
    @NotBlank(message = "sourceId not null")
    private String sourceId;
    /**
     * 加扣分项类型，枚举值 B- 扣分项 G-加分项 O-其他项
     */
    @NotBlank(message = "entitieType not null")
    @EnumValid(target = QualityInspectionEntityTypeEnum.class,message = "枚举值类型错误,需为B,G,O")
    private String entitieType;
    /**
     * 命中内容
     */
    @NotBlank(message = "evidence not null")
    private String evidence;
    /**
     * 命中标签名称
     */
    @NotBlank(message = "name not null")
    private String name;
    /**
     * 分数
     */
    @NotNull(message = "score not null")
    private Float score;
    /**
     * 打分时间 格式 yyyy-MM-dd HH:mm:ss
     */
    @NotBlank(message = "scoreTime not null")
    private String scoreTime;
    /**
     * 质检指标
     */
    @NotBlank(message = "target not null")
    private String target;
    /**
     * 违规类型
     */
    @NotBlank(message = "type not null")
    private String type;

}
