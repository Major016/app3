package cn.caijiajia.textengine.common.resp.api.csflow;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 获取采样配置响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "VersionSamplingGetResp", description = "获取采样配置响应")
public class VersionSamplingGetResp {

    @ApiModelProperty(value = "流程编码")
    private String flowCode;

    @ApiModelProperty(value = "版本号")
    private Integer version;

    @ApiModelProperty(value = "空跑采样配置")
    private SamplingConfigDTO dryRunConfig;

    @ApiModelProperty(value = "灰度采样配置")
    private SamplingConfigDTO grayConfig;

    /**
     * 采样配置DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "VersionSamplingGetResp.SamplingConfigDTO", description = "采样配置DTO")
    public static class SamplingConfigDTO {

        @ApiModelProperty(value = "采样类型：PERCENT-比例,FIXED-数量")
        private String samplingType;

        @ApiModelProperty(value = "采样值")
        private Integer samplingValue;

        @ApiModelProperty(value = "空跑时长（仅DRY_RUN）")
        private Integer durationDays;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @ApiModelProperty(value = "生效开始时间")
        private Date startAt;

        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        @ApiModelProperty(value = "结束时间")
        private Date endAt;
    }
}
