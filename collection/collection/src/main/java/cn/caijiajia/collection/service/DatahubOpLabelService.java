package cn.caijiajia.collection.service;

import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.datahub.domain.CollectionFAmqueOperationLableAll;
import cn.caijiajia.collection.datahub.domain.CollectionFAmqueOperationLableAllExample;
import cn.caijiajia.collection.datahub.mapper.DataHubCollectionFAmqueOperationLableAllMapper;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class DatahubOpLabelService {

    @Autowired
    private DataHubCollectionFAmqueOperationLableAllMapper collectionFAmqueOperationLableAllMapper;

    @Autowired
    private Configs configs;

    public List<CollectionFAmqueOperationLableAll> queryPage(Integer limit, Integer etlId) {
        if (limit == null || limit <= 0) {
            limit = 5000;

        }
        if (etlId == null) {
            etlId = 0;
        }
        CollectionFAmqueOperationLableAllExample example = new CollectionFAmqueOperationLableAllExample();
        example.createCriteria().andEtlIdGreaterThan(etlId);
        PageHelper.startPage(0, limit);
        return collectionFAmqueOperationLableAllMapper.selectByExample(example);
    }

    public Integer count() {
        return collectionFAmqueOperationLableAllMapper.count();
    }

}
