package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class ColOutsourceService {

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    public ColOutsourceTask getByCustId(Long custId) {
        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.createCriteria().andCustIdEqualTo(custId).andCertCodeIsNotNull();
        List<ColOutsourceTask> colOutsourceTaskList = colOutsourceTaskMapper.selectByExample(example);
        if (CollectionUtil.isNotEmpty(colOutsourceTaskList)) {
            return colOutsourceTaskList.get(0);
        }
        return null;
    }

}
