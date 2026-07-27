package cn.caijiajia.collectioncore.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author wdy
 * @date 2022-02-21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LiableStaffNameVo{

    @ApiModelProperty("责任人姓名")
    private String liableStaffName;
}
