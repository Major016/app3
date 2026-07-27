package cn.caijiajia.themis.dto.vo.system;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 观远报表
 *
 * @author shijianpeng
 */
@Data
public class GuanbiReportVo implements Serializable {
    private static final long serialVersionUID = 9112781419414522550L;
    @ApiModelProperty("pageId")
    private String pageId;
    @ApiModelProperty("url")
    private String url;
}
