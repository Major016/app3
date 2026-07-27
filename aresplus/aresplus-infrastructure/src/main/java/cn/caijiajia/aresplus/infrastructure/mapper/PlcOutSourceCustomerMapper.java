package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.bo.outsource.OutsourceCaseInfoResultBo;
import cn.caijiajia.aresplus.domain.vo.outsource.OutsourceQueryVo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceCustomer;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
* @author swordkarel
* @description 针对表【plc_out_source_customer(委外客户信息)】的数据库操作Mapper
* @createDate 2023-04-23 18:01:52
* @Entity cn.caijiajia.aresplus.infrastructure.pojo.PlcOutSourceCustomer
*/
@Mapper
@Component
public interface PlcOutSourceCustomerMapper extends BaseMapper<PlcOutSourceCustomer> {

    List<OutsourceCaseInfoResultBo> queryAllCaseByCondition(OutsourceQueryVo outsourceQueryVo);

    Long queryAllCaseCount(OutsourceQueryVo outsourceQueryVo);
}




