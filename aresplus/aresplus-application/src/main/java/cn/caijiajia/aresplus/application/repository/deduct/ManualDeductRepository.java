package cn.caijiajia.aresplus.application.repository.deduct;

import cn.caijiajia.aresplus.infrastructure.mapper.PlcManualDeductMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcManualDeduct;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcManualDeductExample;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/7/21
 */
@Repository
public class ManualDeductRepository {
    @Resource
    private PlcManualDeductMapper plcManualDeductMapper;

   public PlcManualDeduct findByHandCodeAndManualDate(String handCode,Date nowDate){
       PlcManualDeductExample plcManualDeductExample = new PlcManualDeductExample();
       plcManualDeductExample.createCriteria()
               .andHandCodeEqualTo(handCode)
               .andManualDateEqualTo(nowDate);
       List<PlcManualDeduct> plcManualDeducts = plcManualDeductMapper.selectByExample(plcManualDeductExample);
       if(CollectionUtils.isEmpty(plcManualDeducts)){
           return null;
       }
       return plcManualDeducts.get(0);
   }
}
