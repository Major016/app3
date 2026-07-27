package cn.caijiajia.collection.common.resp;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 *
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OutsourcingCallOutRecordsResp {

    /**
     * 总记录数
     */
    @ApiModelProperty("总记录数")
    private Integer recordTotalCount;

    @ApiModelProperty("每页条数")
    private Integer pageSize;

    @ApiModelProperty("催记数据")
    private List<Info> infoList;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class Info {

        @ApiModelProperty("联系人名称")
        private String contactsName;

        @ApiModelProperty("联系人手机号")
        private String contactsTelphone;

        @ApiModelProperty("联系人关系")
        private String contactsRelationShip;

        @ApiModelProperty("联系时间")
        private Date contactTime;

        @ApiModelProperty("处理结果")
        private String result;

        @ApiModelProperty("备注")
        private String memo;

        @ApiModelProperty("催收内容")
        private String collectionContent;

    }

}
