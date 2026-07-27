package cn.caijiajia.collectionmeasure.dto.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author wangdayong
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class BusinessItemsResp{

    @ApiModelProperty("总条数")
    private Long total;
    @ApiModelProperty("费用项信息")
    private List<BussinessFee> fees;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class BussinessFee{
        @ApiModelProperty("关联业务事项编码")
        private String businessItemCode;

        @ApiModelProperty("关联业务事项名称")
        private String businessItemName;
    }


}
