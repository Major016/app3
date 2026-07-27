package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * @author
 * Created by sunyanping on 2019/3/15
 */
@Data
public class MessageCollectionListRequest {

    @ApiModelProperty("案件id集合")
    private Set<Long> caseIdList;
    @ApiModelProperty("关系集合")
    private Set<String> relationshipSet;

}
