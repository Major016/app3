package cn.caijiajia.themis.dto.req.system;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 报表请求
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReportResp", description = "报表请求")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReportReq implements Serializable {
    private static final long serialVersionUID = -439463321848573793L;
    @ApiModelProperty("当前页面域名")
    private String baseUrl;
}
