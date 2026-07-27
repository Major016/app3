package cn.caijiajia.aresplus.dto.resp.outsource;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
public class OutsourcingRecordsResponse implements Serializable {
    private static final long serialVersionUID = 4584079349729560037L;
    @ApiModelProperty("总记录数")
    private Long recordTotalCount;
    @ApiModelProperty("每页条数")
    private Integer pageSize;
    @ApiModelProperty("催记数据")
    private List<OutsourcingRecordsResponse.Info> infoList;

    @Data
    public static class Info  implements Serializable{
        private static final long serialVersionUID = 4648994821255440072L;

        @ApiModelProperty("催收时间")
        private Date collectionAt;
        @ApiModelProperty("催收状态-结果")
        private String collectionStatus;
        @ApiModelProperty("催收类型（短信，电话）")
        private String collectionType;
        @ApiModelProperty("联系人名称")
        private String contactsName;
        @ApiModelProperty("联系人类型")
        private String contactTelation;
        @ApiModelProperty("备注")
        private String remark;
        @ApiModelProperty("操作人")
        private String sourceName;

    }

}
