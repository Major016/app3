package cn.caijiajia.collection.bo.outsourcing;


import cn.caijiajia.collection.constant.outsourcing.SourceCodeEnum;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "资易通-查询委外催记数据csv")
public class ZytSftpColRecordReq extends OutsourcingPojo {

    @ApiModelProperty("甲方系统授权码")
    private String token;

    @Override
    public String getSourceId() {
        return SourceCodeEnum.ZYT.name();
    }

    @Override
    public List<OutsourcingCollectionRecords> getOutsourcingCol() {
        OutsourcingCollectionRecords records = new OutsourcingCollectionRecords();

        records.setSourceId(SourceCodeEnum.ZYT.name());

        return Lists.newArrayList(records);
    }
}
