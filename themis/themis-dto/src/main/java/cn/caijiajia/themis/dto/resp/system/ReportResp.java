package cn.caijiajia.themis.dto.resp.system;

import cn.caijiajia.themis.dto.vo.system.GuanbiReportVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 报表响应
 *
 * @author shijianpeng
 */
@ApiModel(value = "ReportResp", description = "报表响应")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ReportResp implements Serializable {
    private static final long serialVersionUID = 4492925456518591827L;
    @ApiModelProperty("观远报表")
    private List<GuanbiReportVo> guanbiReports;
}
