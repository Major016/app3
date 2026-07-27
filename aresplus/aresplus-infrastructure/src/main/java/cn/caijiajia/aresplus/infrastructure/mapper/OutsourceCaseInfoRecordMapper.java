package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.bo.caseinfo.NextCasePoolResultBo;
import cn.caijiajia.aresplus.domain.bo.outsource.OutsourceCaseInfoResultBo;
import cn.caijiajia.aresplus.domain.vo.outsource.OutsourceQueryVo;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 查询 委外案件池的Mapper，可以写在PlcCaseInfoRecordMapper 中，但是为了避免 单个Mapper 查询语句数目太大，
 * 拆分出了这个Mapper
 * @author wudi
 */

@Mapper
@Component
public interface OutsourceCaseInfoRecordMapper {

    List<OutsourceCaseInfoResultBo> queryPersonalCasesByCondition(OutsourceQueryVo outsourceQueryVo);

    int queryIfCaseExists(OutsourceQueryVo queryVo);

    List<NextCasePoolResultBo> queryNextCaseNumberByCondition(OutsourceQueryVo queryVo);

    List<OutsourceCaseInfoResultBo> queryTeamCasesByCondition(OutsourceQueryVo outsourceQueryVo);

    Long queryTeamCaseCount(OutsourceQueryVo outsourceQueryVo);
}