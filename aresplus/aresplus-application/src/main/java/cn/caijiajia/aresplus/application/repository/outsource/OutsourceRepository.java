package cn.caijiajia.aresplus.application.repository.outsource;

import cn.caijiajia.aresplus.domain.bo.caseinfo.NextCasePoolResultBo;
import cn.caijiajia.aresplus.domain.bo.outsource.OutsourceCaseInfoResultBo;
import cn.caijiajia.aresplus.domain.vo.outsource.OutsourceQueryVo;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourceCaseInfoResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.OutsourceCaseInfoRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.List;

/**
 * 委外催收查询仓库
 */
@Slf4j
@Repository
public class OutsourceRepository {
    @Resource
    private ModelMapper modelMapper;

    @Autowired
    private OutsourceCaseInfoRecordMapper outsourceCaseInfoRecordMapper;

     public List<OutsourceCaseInfoResponse> queryPersonalCaseByCondition(OutsourceQueryVo outsourceQueryVo){
         List<OutsourceCaseInfoResultBo> outsourceCaseInfoResultBos
                 = outsourceCaseInfoRecordMapper.queryPersonalCasesByCondition(outsourceQueryVo);
         Type type = new TypeToken<List<OutsourceCaseInfoResponse>>() {
         }.getType();
         return modelMapper.map(outsourceCaseInfoResultBos, type);
     }

    public boolean queryIfCaseExists(OutsourceQueryVo queryVo) {
        int count = outsourceCaseInfoRecordMapper.queryIfCaseExists(queryVo);
        return count > 0;
    }

    public List<NextCasePoolResultBo> queryNextCaseNumberByCondition(OutsourceQueryVo queryVo) {
        return outsourceCaseInfoRecordMapper.queryNextCaseNumberByCondition(queryVo);
    }

    public List<OutsourceCaseInfoResponse> queryTeamCaseByCondition(OutsourceQueryVo outsourceQueryVo){
        List<OutsourceCaseInfoResultBo> outsourceCaseInfoResultBos = outsourceCaseInfoRecordMapper.queryTeamCasesByCondition(outsourceQueryVo);
        Type type = new TypeToken<List<OutsourceCaseInfoResponse>>() {
        }.getType();
        return modelMapper.map(outsourceCaseInfoResultBos, type);
    }

    public Long queryTeamCaseCount(OutsourceQueryVo outsourceQueryVo){
        return outsourceCaseInfoRecordMapper.queryTeamCaseCount(outsourceQueryVo);
    }
}
