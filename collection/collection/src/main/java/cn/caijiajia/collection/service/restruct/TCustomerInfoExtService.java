package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.collection.amque.domain.TCustomerInfoExt;
import cn.caijiajia.collection.amque.domain.TCustomerInfoExtExample;
import cn.caijiajia.collection.amque.mapper.TCustomerInfoExtMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class TCustomerInfoExtService {

    @Autowired
    private TCustomerInfoExtMapper tCustomerInfoExtMapper;

    public TCustomerInfoExt getByCustId(Long custId) {
//        Condition<TCustomerInfoExt> tCustomerInfoExtCondition = new Condition<>(TCustomerInfoExt.class);
//        tCustomerInfoExtCondition.and().andEqual(TCustomerInfoExt::getCustId, custId);
//        Hints tCustomerInfoExtHints = new Hints();
//        tCustomerInfoExtHints.ignoreNullValue(true).setSelectPropertyName("m3Score");
//        List<TCustomerInfoExt> tCustomerInfoExtList = tCustomerInfoExtMapper.findColumnByCondition(tCustomerInfoExtCondition, tCustomerInfoExtHints);
        TCustomerInfoExtExample tCustomerInfoExtExample = new TCustomerInfoExtExample();
        tCustomerInfoExtExample.createCriteria().andCustIdEqualTo(custId);
        PageHelper.startPage(1, 10, false);
        List<TCustomerInfoExt> tCustomerInfoExts = tCustomerInfoExtMapper.selectByExample(tCustomerInfoExtExample);
        if (CollectionUtil.isNotEmpty(tCustomerInfoExts)) {
            return tCustomerInfoExts.get(0);
        } else {
            return null;
        }
    }
}
