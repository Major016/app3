package cn.fintecher.fplms.common.model.request;

import cn.fintecher.fplms.common.enums.ImageStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateImgStatusReq {
    /**
     * 影像ID
     */
    @NotBlank(message = "imgId不能为空")
    private String imgId;

    /**
     * 影像状态
     */
    @NotNull(message = "status不能为空")
    private ImageStatusEnum status;
}
