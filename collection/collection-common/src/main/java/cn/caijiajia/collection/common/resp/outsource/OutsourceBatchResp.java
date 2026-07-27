package cn.caijiajia.collection.common.resp.outsource;

import cn.caijiajia.collection.common.serialzer.PriceToYuanSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutsourceBatchResp {

    /**
     * 总记录数
     */
    @ApiModelProperty("总记录数")
    private Long recordTotalCount;

    @ApiModelProperty("每页条数")
    private Integer pages;

    @ApiModelProperty("批次数据")
    private List<OutsourceBatchResp.Info> infoList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Info {
        @ApiModelProperty("自动编号")
        private Long id;

        @ApiModelProperty("amque委外批次编号")
        private Long tOutSourceBatchId;

        @ApiModelProperty("批次号")
        private String batchCode;

        @ApiModelProperty("状态")
        private String status;

        @ApiModelProperty("数量")
        private Integer count;

        @ApiModelProperty("成功数量")
        private Integer numSuccess;

        @ApiModelProperty("失败原因")
        private String failureReason;

        @ApiModelProperty("创建时间")
        private Long batchCreatedAt;

        @ApiModelProperty("委外时间")
        private Long sendTime;

        /**** 20201009新增 ***/
        @ApiModelProperty("手别")
        private Integer batchCount;

        @ApiModelProperty("委外公司")
        private String companyName;

        @ApiModelProperty("逾期+未来金额")
        @JSONField(serializeUsing = PriceToYuanSerializer.class)
        private Long allExceedAmount;

        @ApiModelProperty("逾期金额 ")
        @JSONField(serializeUsing = PriceToYuanSerializer.class)
        private Long exceedAmount;

        @ApiModelProperty("最近补传时间")
        private Long lastRepostTime;
    }
}
