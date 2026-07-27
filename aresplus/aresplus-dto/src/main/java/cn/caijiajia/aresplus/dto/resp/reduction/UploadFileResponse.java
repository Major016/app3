package cn.caijiajia.aresplus.dto.resp.reduction;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UploadFileResponse implements Serializable {
    private static final long serialVersionUID = -7782491742940461502L;

    @ApiModelProperty("文件id密文")
    private String fileIdEn;
}

