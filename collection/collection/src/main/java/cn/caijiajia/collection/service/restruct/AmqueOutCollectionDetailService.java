package cn.caijiajia.collection.service.restruct;

import cn.caijiajia.collection.domain.AmqueOutCollectionDetail;
import cn.caijiajia.collection.domain.AmqueOutCollectionDetailExample;
import cn.caijiajia.collection.mapper.AmqueOutCollectionDetailMapper;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class AmqueOutCollectionDetailService {

    @Resource
    private AmqueOutCollectionDetailMapper amqueOutCollectionDetailMapper;

    public List<Long> queryAllQueueId(Long enterDateNum) {
        return amqueOutCollectionDetailMapper.queryAllQueueId(enterDateNum);
    }

    public List<AmqueOutCollectionDetail> queryPage(Long minId, Integer limit, Long enterDateNum, List<String> generateStatus) {
        if (minId == null || minId == 0) {
            minId = amqueOutCollectionDetailMapper.getMinIdByBatchNo(enterDateNum);
            if (minId == null) {
                return new ArrayList<>();
            } else {
                minId = minId - 1;
            }
        }
        AmqueOutCollectionDetailExample amqueOutCollectionDetailExample = new AmqueOutCollectionDetailExample();
        amqueOutCollectionDetailExample.createCriteria().andIdGreaterThan(minId).andEnterDateNumEqualTo(enterDateNum)
                .andGenerateStatusIn(generateStatus);

        PageHelper.startPage(0, limit);
        return amqueOutCollectionDetailMapper.selectByExample(amqueOutCollectionDetailExample);

    }

    public void batchUpdateStatus(List<Long> ids, String generateStatus) {
        if (CollectionUtil.isNotEmpty(ids) && StringUtils.isNotBlank(generateStatus)) {
            amqueOutCollectionDetailMapper.batchUpdateStatus(ids, generateStatus);
        }
    }

    public void updateStatus(Long id, String generateStatus) {
        if (id != null && StringUtils.isNotBlank(generateStatus)) {
            amqueOutCollectionDetailMapper.updateStatus(id, generateStatus);
        }
    }

    public void batchInsert(List<AmqueOutCollectionDetail> amqueOutCollectionDetailList) {
        if (CollectionUtil.isNotEmpty(amqueOutCollectionDetailList)) {
            amqueOutCollectionDetailMapper.batchInsert(amqueOutCollectionDetailList);
        }
    }
}
