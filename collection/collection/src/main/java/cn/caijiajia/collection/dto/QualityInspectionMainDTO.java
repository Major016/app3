package cn.caijiajia.collection.dto;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class QualityInspectionMainDTO {
    /**
     * 质检录音唯一键，与「质检结果主体信息」作外键关联
     */
    @NotBlank(message = "sourceId not null")
    private String sourceId;
    /**
     * 通话时长（毫秒）
     */
    @NotNull(message = "length not null")
    private Integer length;
    /**
     * 通话开始时间 格式 yyyy-MM-dd HH:mm:ss
     */
    @NotBlank(message = "startTime not null")
    private String startTime;
    /**
     * 数禾客户客户号
     */
    @NotBlank(message = "cusNo not null")
    private String cusNo;
    /**
     * 录音评论内容
     */
    @NotBlank(message = "notesText not null")
    private String notesText;
    /**
     * 录音评论时间	格式 yyyy-MM-dd HH:mm:ss
     */
    @NotBlank(message = "notesTime not null")
    private String notesTime;
    /**
     *  质检结果
     */
    @NotNull(message = "qualified not null")
    private Boolean qualified;
    /**
     * 质检总分
     */
    @NotNull(message = "score not null")
    private Float score;
    /**
     * 坐席用户名
     */
    @NotBlank(message = "staffId not null")
    private String staffId;
    /**
     * 坐席姓名
     */
    @NotBlank(message = "staffName not null")
    private String staffName;
    /**
     * 质检状态
     */
    @NotNull(message = "verified not null")
    private Boolean verified;
    /**
     * 质检人用户名
     */
    @NotBlank(message = "verifiedStaffId not null")
    private String verifiedStaffId;
    /**
     * 质检人姓名
     */
    @NotBlank(message = "verifiedStaffName not null")
    private String verifiedStaffName;
    /**
     * 质检时间	格式 yyyy-MM-dd HH:mm:ss
     */
    @NotBlank(message = "verifiedtime not null")
    private String verifiedtime;
    /**
     * 初检、复检、争议
     */
    @NotBlank(message = "verifiedLink not null")
    private String verifiedLink;

}
