package cn.caijiajia.collection.bo.outsourcing;


import cn.caijiajia.collection.constant.outsourcing.CollectionTypeEnum;
import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "资易通-查询委外催记数据请求")
public class ZytColRecordReq extends OutsourcingPojo {

    @ApiModelProperty("甲方系统授权码")
    private String token;

    @ApiModelProperty("催收员姓名")
    private String operName;

    @ApiModelProperty("案件导入时唯一标识")
    private String aCaseId;

    @ApiModelProperty("被叫手机号码")
    private String mobile;

    @ApiModelProperty("被叫人姓名")
    private String name;

    @ApiModelProperty("和借款人关系")
    private String relation;

    @ApiModelProperty("呼叫时间")
    private Date callDate;

    @ApiModelProperty("接听时长")
    private String callTime;

    @ApiModelProperty("所下催记")
    private String mark;

    @ApiModelProperty("跟进时间")
    private Date followTime;

    @ApiModelProperty("承诺还款金额")
    private String returnMoney;

    @ApiModelProperty("承诺还款时间")
    private String returnTime;

    @ApiModelProperty("借款产品名称")
    private String loanProductName;

    @ApiModelProperty("催记id")
    private String collectionId;

    @ApiModelProperty("电话状态")
    private String phoneStatus;

    @ApiModelProperty("案件状态")
    private String caseStatus;

    @ApiModelProperty("催记创建时间")
    private Date createTime;

    @ApiModelProperty("催记更新时间")
    private Date updateTime;

    @ApiModelProperty("类别")
    private String relationshipType;

    @ApiModelProperty("人工状态")
    private String artificialState;

    @ApiModelProperty("手机号归属地")
    private String attribution;

    @ApiModelProperty("案件号")
    private String caseId;

    @ApiModelProperty("坐席号")
    private String operId;

    @ApiModelProperty("分案时间")
    private Date allocatedTime;

    @ApiModelProperty("猫眼状态")
    private String washState;

    @ApiModelProperty("号码标记")
    private String mobileTag;

    @Override
    public String getSourceId() {
        return SourceCodeEnum.ZYT.name();
    }

    @Override
    public List<OutsourcingCollectionRecords> getOutsourcingCol() {
        OutsourcingCollectionRecords records = new OutsourcingCollectionRecords();
        records.setCaseId(this.getACaseId());
        records.setCollectionContent(this.getMark());
        records.setContactsName(this.getName());
        records.setContactsRelationShip(this.getRelation());
        records.setContactsTelphone(this.getMobile());
        records.setCollectionStatus(this.getCaseStatus());
        records.setCollectionType(CollectionTypeEnum.VOICE.name());
        records.setSourceId(SourceCodeEnum.ZYT.name());
        records.setCollectionAt(this.getFollowTime());

        return Lists.newArrayList(records);
    }
}
