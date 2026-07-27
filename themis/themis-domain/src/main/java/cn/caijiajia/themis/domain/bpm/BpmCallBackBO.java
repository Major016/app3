package cn.caijiajia.themis.domain.bpm;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * BpmCallBackBO
 *
 * @author shijianpeng
 */
@Data
public class BpmCallBackBO implements Serializable {
    private static final long serialVersionUID = -5126036248795001019L;
    @ApiModelProperty("orderType")
    private String orderType;
    @ApiModelProperty("startUid")
    private String startUid;
    @ApiModelProperty("startName")
    private String startName;
    @ApiModelProperty("orderNo")
    private String orderNo;
    @ApiModelProperty("issue")
    private String issue;
    @ApiModelProperty("status")
    private String status;
    @ApiModelProperty("operator")
    private String operator;
    @ApiModelProperty("dataMap，为jsonString")
    private String dataMap;
    @ApiModelProperty("从dataMap解析而来")
    private Map<String, String> dataParseMap;
    @ApiModelProperty("diy")
    private List<Map<String, String>> diy;
}
