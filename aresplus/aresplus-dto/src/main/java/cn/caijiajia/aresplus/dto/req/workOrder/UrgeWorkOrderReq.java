package cn.caijiajia.aresplus.dto.req.workOrder;

import cn.caijiajia.aresplus.domain.bo.file.FileInfo;
import cn.caijiajia.aresplus.domain.bo.file.FileOssInfo;
import cn.caijiajia.aresplus.domain.bo.file.FileUrlInfo;
import cn.caijiajia.aresplus.dto.req.user.CurrentUserReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * 工单催办请求
 *
 * @author qiumingli
 */
@ApiModel(description = "工单催办请求")
@Data
public class UrgeWorkOrderReq implements Serializable {
    private static final long serialVersionUID = -8495530563712284236L;
    @ApiModelProperty("工单号")
    @NotBlank(message = "工单号不为空")
    private String bpmNo;

    @ApiModelProperty(value = "单条催办")
    private List<UrgeWorkOrderItem> items;

    /**
     * 催办附件
     */
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class UrgeWorkOrderItem{
        @ApiModelProperty(value = "姓名")
        private String urgeName;

        @ApiModelProperty(value = "催单时间")
        private String urgeTime;

        @ApiModelProperty(value = "催单备注")
        private String remark;

        @ApiModelProperty("凭证")
        private List<FileUrlInfo> certificates;

        @ApiModelProperty("oss凭证")
        private List<FileOssInfo> ossCertificates;
    }

}
