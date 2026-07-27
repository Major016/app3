package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.vo.caseinfo.BaseCaseInfoQueryVo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseTag;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;

import java.util.List;

/**
* @author swordkarel
* @description 针对表【plc_case_tag】的数据库操作Mapper
* @createDate 2023-04-14 23:41:25
* @Entity cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseTag
*/
public interface PlcCaseTagMapper extends BaseMapper<PlcCaseTag> {

    List<String> queryCaseInfoFromUserTag(BaseCaseInfoQueryVo baseCaseInfoQueryVo);
}




