package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcNegotiateRepaymentAudit;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Mapper
@Component
public interface PlcNegotiateRepaymentAuditMapper extends BaseMapper<PlcNegotiateRepaymentAudit> {

    PlcNegotiateRepaymentAudit selectByBpmNo(@Param("bpmNo") String bpmNo);

    List<PlcNegotiateRepaymentAudit> selectSimpleByNegotiateNos(@Param("negotiateNos") List<String> negotiateNos);

}