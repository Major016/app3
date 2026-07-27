package cn.caijiajia.collection.common.resp;

import com.google.common.collect.Lists;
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
@ApiModel(description = "催记实时回调接口响应体")
public class ColRecordCallbackResp {

    @ApiModelProperty("上传数量")
    private Integer submitCount = 0;

    @ApiModelProperty("成功入库数量")
    private Integer succCount = 0;

    @ApiModelProperty("异常客户号列表")
    private List<ErrorInfo> errorInfoList = Lists.newArrayList();

    @ApiModelProperty("异常信息")
    private String message;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ErrorInfo{
        private String cusNo;
        private String operationId;
        private String message;
    }

}
