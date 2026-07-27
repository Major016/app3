package cn.caijiajia.aresplus.application.repository.caseinfo;

import cn.caijiajia.aresplus.domain.vo.caseinfo.BaseCaseInfoQueryVo;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseTagMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;


@Slf4j
@Repository
public class UserTagRepository {

    @Resource
    private PlcCaseTagMapper plcCaseTagMapper;

    @Resource
    private PlcUserMapper plcUserMapper;

    /**
     * 根据是否承诺还款留案案件获取案件号
     * @return
     */
    public List<String> queryCaseInfoFromUserTag(BaseCaseInfoQueryVo baseCaseInfoQueryVo){
        List<String> caseNumbersFromUserTag = plcCaseTagMapper.queryCaseInfoFromUserTag(baseCaseInfoQueryVo);
        return caseNumbersFromUserTag;
    }

    public List<Long> findByDeptIdAndUserStatusAndIsDel(List<Long> subDepartmentsId, int index){
        if(subDepartmentsId.isEmpty()){
            return null;
        }
        List<Long> userIds = plcUserMapper.findByDeptIdAndUserStatusAndIsDel(subDepartmentsId, index);
        return userIds;
    }
}
