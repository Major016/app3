package cn.caijiajia.collectionmeasure.application.listener.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeePriceUploadModel {

    @ApiModelProperty("费用类型编码")

    private String feeCode;

    @ApiModelProperty("单价")
    private String price;

    @ApiModelProperty("生效日")
    private String effectiveTime;

    @ApiModelProperty("失效日")
    private String invainTime;

    @ExcelIgnore
    private Integer rowId;
}
