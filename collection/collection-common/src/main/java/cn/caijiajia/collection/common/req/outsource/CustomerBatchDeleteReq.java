package cn.caijiajia.collection.common.req.outsource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "委外自动化--客户批量删除请求体")
public class CustomerBatchDeleteReq {


    List<Info> infoList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Info {
        @ApiModelProperty("自动编号")
        private Long id;

        @ApiModelProperty("批次号")
        private String batchCode;
    }
}
