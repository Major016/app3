package cn.caijiajia.aresplus.application.repository.outsource;

import cn.caijiajia.aresplus.domain.bo.outsource.OutsourceCaseInfoResultBo;
import cn.caijiajia.aresplus.domain.vo.outsource.OutsourceQueryVo;
import cn.caijiajia.aresplus.dto.resp.caseinfo.TelPersonalCasePoolResponse;
import cn.caijiajia.aresplus.dto.resp.outsource.OutsourceCaseInfoResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcOutSourceCustomerMapper;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.lang.reflect.Type;
import java.util.List;

@Repository
public class OutsourceCustomerRepository {
    @Resource
    private ModelMapper modelMapper;

    @Autowired
    private PlcOutSourceCustomerMapper plcOutSourceCustomerMapper;

    public Long queryAllCaseCount(OutsourceQueryVo outsourceQueryVo){
        return plcOutSourceCustomerMapper.queryAllCaseCount(outsourceQueryVo);
    }

    public List<OutsourceCaseInfoResponse> queryAllCaseByCondition(OutsourceQueryVo outsourceQueryVo){
        List<OutsourceCaseInfoResultBo> outsourceCaseInfoResultBos =
                plcOutSourceCustomerMapper.queryAllCaseByCondition(outsourceQueryVo);
        Type type = new TypeToken<List<OutsourceCaseInfoResponse>>() {
        }.getType();
        // 返回转化结果
        return modelMapper.map(outsourceCaseInfoResultBos, type);
    }
}
