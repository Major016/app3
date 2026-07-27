
package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.entity.domain.QPlcUserAgentRecord;
import cn.fintecher.fplms.entity.domain.QRuleCode;
import cn.fintecher.fplms.service.utils.DateUtils;
import com.alibaba.fastjson.annotation.JSONField;
import com.querydsl.core.BooleanBuilder;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 坐席号管理查询请求
 *
 * @author duanchengmin
 */
@Data
public class AllUserAgentQueryRequest implements Serializable {


    private static final long serialVersionUID = -7716999978440949392L;
    /**
     * 员工姓名
     */
    private String realName;
    /**
     * 员工工号批量查询
     */
    private List<String> employeeNumbers;
    /**
     * 员工工号单个查询
     */
    private String employeeNumber;
    /**
     * 员工坐席号批量查询
     */
    private List<String> agentIds;
    /**
     * 员工坐席号单个查询
     */
    private String agentId;

    @ApiModelProperty(value = "页码")
    @NotNull
    private Integer page;
    @ApiModelProperty(value = "页大小")
    @NotNull
    private Integer size;



    public BooleanBuilder generateQueryBuilder(){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QPlcUserAgentRecord plcUserAgentRecord =  QPlcUserAgentRecord.plcUserAgentRecord;
        if(StringUtils.isNotBlank(employeeNumber)){
            booleanBuilder.and(plcUserAgentRecord.employeeNumber.like(employeeNumber.trim().concat("%")));
        } else if (CollectionUtils.isNotEmpty(employeeNumbers)) {
            booleanBuilder.and(plcUserAgentRecord.employeeNumber.in(employeeNumbers));
        }
        if (StringUtils.isNotBlank(agentId)) {
            booleanBuilder.and(plcUserAgentRecord.agentId.like(agentId.trim().concat("%")));
        } else if (CollectionUtils.isNotEmpty(agentIds)) {
            booleanBuilder.and(plcUserAgentRecord.agentId.in(agentIds));
        }
        return booleanBuilder;
    }
}
