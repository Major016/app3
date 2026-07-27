package cn.caijiajia.themis.dto.resp.asset;

import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * The AssetCaseBaseInfoResp
 *
 */
@Data
@ApiModel(value = "AssetCaseBaseInfoResp",description = "资处案件基础信息")
public class AssetCaseBaseInfoResp {
    //客户信息

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("客户姓名")
    private String cusNam;

    @ApiModelProperty("客户uid")
    private String uid;

    @ApiModelProperty("性别")
    private String sexTyp;

    @ApiModelProperty("民族")
    private String minZu;

    @ApiModelProperty("手机号")
    private String regMob;

    @ApiModelProperty("身份证号")
    private String idtNo;

    @ApiModelProperty("身份证地址")
    private String idtAdr;

}
