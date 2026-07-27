package cn.caijiajia.collectioncore.domain.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * @author sukailiang
 * @version 1.0
 * @date 2023/05/05
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppealCallbackDataBo {

    @ApiModelProperty("质检单号")
    private String checklist_id;

    @ApiModelProperty("质检单在客户内部系统中对应的标识")
    private String source_id;

    @ApiModelProperty("用于表明 source_id 代表的业务含义")
    private String source_type;

    @ApiModelProperty("申诉单id")
    private String appeal_form_id;

    @ApiModelProperty("更新后的状态0，待处理/新申诉；10、全部通过；20、全部驳回；")
    private int status;

}
