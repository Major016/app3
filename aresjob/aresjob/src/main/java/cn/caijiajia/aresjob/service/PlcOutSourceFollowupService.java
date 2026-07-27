package cn.caijiajia.aresjob.service;

import cn.caijiajia.aresjob.ares.domain.PlcOutSourceFollowup;
import cn.caijiajia.aresjob.ares.mapper.PlcOutSourceFollowupMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.aresjob.model.OutFollowupRecordModel;
import com.google.common.collect.Lists;
import com.google.common.reflect.TypeToken;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Type;
import java.util.List;

@Service
public class PlcOutSourceFollowupService {

    @Autowired
    private Configs configs;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PlcOutSourceFollowupMapper plcOutSourceFollowupMapper;

    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void batchInsert(List<OutFollowupRecordModel> cachedDataList){
        int maxCount = configs.getBatchMaxCount();
        List<List<OutFollowupRecordModel>> lists = Lists.partition(cachedDataList, maxCount);
        lists.forEach(v -> {
            Type listType = new TypeToken<List<PlcOutSourceFollowup>>() {
            }.getType();
            List<PlcOutSourceFollowup> outSourceFollowupList = modelMapper.map(v, listType);
            plcOutSourceFollowupMapper.batchInert(outSourceFollowupList);
        });
    }
}
