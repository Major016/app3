package cn.fintecher.fplms.service.model;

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
public class ReductionFileModel implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("文件id")
    private String id;

    @ApiModelProperty("文件名称")
    private String fileName;


}
