package cn.caijiajia.themis.dto.req.law;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;
import javax.validation.constraints.PositiveOrZero;

/**
 * The type Law case progress attach info req.
 *
 * @Author dengyuanshuai
 * @Description
 * @Date 2023 /9/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LawCaseProgressAttachInfoReq {
    @ApiModelProperty("文件名")
    @NotBlank(message = "文件名不为空")
    private String fileName;

    @ApiModelProperty("文件id")
    private Long fileId;

    @ApiModelProperty("业务类型")
    @NotBlank(message = "文书类型不为空")
    private String bizType;

    @ApiModelProperty("加密文件id")
    @NotBlank(message = "加密文件id")
    private String fileIdEn;
}
