package cn.fintecher.fplms.service.model.response;

import cn.caijiajia.collection.common.resp.amque.OutsourcingRecordsResp;
import cn.caijiajia.collection.common.serialzer.MobileLastSerializer;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author shijianpeng
 */
@Data
@ApiModel(description = "查询委外催记数据请求")
public class OutsourcingRecordsResponse implements Serializable {
    private static final long serialVersionUID = 4584079349729560037L;
    @ApiModelProperty("总记录数")
    private Integer recordTotalCount;
    @ApiModelProperty("每页条数")
    private Integer pageSize;
    @ApiModelProperty("催记数据")
    private List<OutsourcingRecordsResp.Info> infoList;

    @Data
    public static class Info  implements Serializable{
        private static final long serialVersionUID = 4648994821255440072L;
        @ApiModelProperty("催收类型（短信，电话）")
        private String collectionType;
        @ApiModelProperty("催收状态")
        private String collectionStatus;
        @ApiModelProperty("催收内容")
        private String collectionContent;
        @ApiModelProperty("催收时间")
        private Date collectionAt;
        @ApiModelProperty("客户号")
        private String custNo;
        @ApiModelProperty("客户名称")
        private String selfName;
        @ApiModelProperty("客户手机号")
        private String selfTelphone;
        @ApiModelProperty("联系人名称")
        private String contactsName;
        @ApiModelProperty("联系人手机号")
        private String contactsTelphone;
        @ApiModelProperty("联系人关系")
        private String contactsRelationShip;
        @ApiModelProperty("催收外包公司")
        private String sourceId;
        @ApiModelProperty("标签")
        private String tag;
        @ApiModelProperty("催收外包公司")
        private String sourceName;
        @ApiModelProperty("流水号")
        private String bizSerial;
        @ApiModelProperty("是否可以播放录音")
        private Boolean isPlay;
    }

}
