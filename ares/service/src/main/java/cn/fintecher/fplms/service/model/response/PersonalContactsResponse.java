package cn.fintecher.fplms.service.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @Author: jian.li
 * @Description: 客户联系人信息
 * @Date 2018/10/8
 */
@Data
public class PersonalContactsResponse {
    @ApiModelProperty(value = "联系人ID")
    private long id;

    @ApiModelProperty(value = "号码类型")
    private String contactRelation;

    @ApiModelProperty(value = "社会关系")
    private String socialRelation;

    @ApiModelProperty(value = "联系人姓名")
    private String contName;

    @ApiModelProperty(value = "类别")
    private String phoneType;

    @ApiModelProperty(value = "电话号码")
    private String contValue;

    @ApiModelProperty(value = "电话码")
    private String phoneCode;

    @JsonIgnore
    private Integer sortLevel;

    @JsonIgnore
    private String sortCode;

    @ApiModelProperty(value = "最近跟进时间")
//    @JsonFormat(pattern="yyyy-MM-dd hh:mm:ss",timezone="GMT+8")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date followTime;

    @ApiModelProperty(value = "最近接通时间")
//    @JsonFormat(pattern="yyyy-MM-dd hh:mm:ss",timezone="GMT+8")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date followAcceptedTime;

    @ApiModelProperty(value = "今日已拨打次数")
    private int todayDial;

    @ApiModelProperty(value = "今日已拨通次数")
    private int todayAccepted;

    @ApiModelProperty(value = "停催短信标记（YES、NO）")
    private String pauseSms;

    @ApiModelProperty(value = "停催电话标记（YES、NO）")
    private String pausePhone;

    @ApiModelProperty(value = "联系人创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @ApiModelProperty(value = "进线标志（1=进线 0-未进线）")
    private Integer inboundTag = 0;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorRealName;

    @ApiModelProperty(value = "号码标签")
    private String tagsAndStatus;

    @ApiModelProperty(value = "号码归属地")
    private String phoneHome;

    @ApiModelProperty(value = "特征值")
    private List<Map<String,String>> featureValues;

    @ApiModelProperty(value = "名单平台标签")
    private String listHubTag;


    @ApiModelProperty(value = "secCode")
    private String secCode;


}
