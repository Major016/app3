package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.collection.amque.domain.TCollectionTask;
import cn.caijiajia.collection.amque.domain.TCollectionTaskExample;
import cn.caijiajia.collection.amque.mapper.TCollectionTaskMapper;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class TCollectionTaskCarryService {

    @Autowired
    private TCollectionTaskMapper tCollectionTaskMapper;

    public List<Long> queryAllQueueId(Long enterDateNum) {
        return tCollectionTaskMapper.queryAllQueueId(enterDateNum);
    }

    public List<TCollectionTask> queryPage(Long minId, Integer limit, Long enterDateNum, List queueIds) {
        if (minId == null || minId == 0) {
            minId = tCollectionTaskMapper.getMinIdByEnterDateNum(enterDateNum);
            if (minId == null) {
                return new ArrayList<>();
            } else {
                minId = minId - 1;
            }
        }
        if (CollectionUtil.isEmpty(queueIds)) {
            TCollectionTaskExample tCollectionTaskExample = new TCollectionTaskExample();
            List<Long> values = new ArrayList<>();
            values.add(73L);
            values.add(74L);
            values.add(75L);
            tCollectionTaskExample.createCriteria().andIdGreaterThan(minId).andEnterDateNumEqualTo(enterDateNum).andTaskOptStatusIn(values);
            tCollectionTaskExample.setOrderByClause("id asc");
            PageHelper.startPage(0, limit);
            return tCollectionTaskMapper.selectByExample(tCollectionTaskExample);
        } else {
            PageHelper.startPage(0, limit);
            return tCollectionTaskMapper.queryByMinId(minId, enterDateNum, queueIds);
        }
    }
}
