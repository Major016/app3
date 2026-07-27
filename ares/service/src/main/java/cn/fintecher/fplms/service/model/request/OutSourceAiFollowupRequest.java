package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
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
public class OutSourceAiFollowupRequest {

    @NotNull
    @ApiModelProperty("当前页")
    private Integer currentPage;

    @NotNull
    @ApiModelProperty("每页数量")
    private Integer pageSize;

    @ApiModelProperty("催记开始时间")
    private String collectionStartAt;

    @ApiModelProperty("催记结束时间")
    private String collectionEndAt;

    @NotBlank
    @ApiModelProperty("客户号")
    private String custNo;

    @ApiModelProperty("结果")
    private String collectionStatus;

    @ApiModelProperty("类型")
    private String collectionType;

    @ApiModelProperty("联系人姓名")
    private String contactsName;

}
