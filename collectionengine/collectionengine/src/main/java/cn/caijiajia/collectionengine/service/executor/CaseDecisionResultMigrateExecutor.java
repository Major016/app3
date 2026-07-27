package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.common.constant.CaseDecisionStatusEnum;
import cn.caijiajia.collectionengine.configuration.Configs;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfo;
import cn.caijiajia.collectionengine.domain.collectionengine.CollectionCaseInfoExample;
import cn.caijiajia.collectionengine.domain.ares.MtCaseResultInfo;
import cn.caijiajia.collectionengine.mapper.collectionengine.CollectionCaseInfoMapper;
import cn.caijiajia.collectionengine.mapper.ares.MtCaseResultInfoMapper;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author xiongzixuan.
 * @date 2021/5/7.
 */
@Service
@Slf4j
public class CaseDecisionResultMigrateExecutor extends BatchExecutor<CollectionCaseInfo, MigrateDateContext> {


    @Autowired
    private Configs configs;

    @Resource
    private CollectionCaseInfoMapper collectionCaseInfoMapper;

    @Resource
    private MtCaseResultInfoMapper mtCaseResultInfoMapper;


    @Override
    public BatchData<CollectionCaseInfo, MigrateDateContext> getBatchData(BatchData<CollectionCaseInfo, MigrateDateContext> data) {
        MigrateDateContext migrateDateContext = data.getParam();
        // 获取迁移数据的起始id
        Long id = getLastItem(data) != null ? getLastItem(data).getId() : Optional.ofNullable(collectionCaseInfoMapper.selectMinId(migrateDateContext.getBatchNo())).orElse(0L);
        CollectionCaseInfoExample collectionCaseInfoExample = new CollectionCaseInfoExample();
        collectionCaseInfoExample.createCriteria()
                .andBatchNoEqualTo(migrateDateContext.getBatchNo())
                .andStatusEqualTo(CaseDecisionStatusEnum.CASE_FINISH.name())
                .andIdGreaterThan(id);
        collectionCaseInfoExample.setOrderByClause("id asc limit " + migrateDateContext.getPageSize());
        List<CollectionCaseInfo> collectionCaseInfos = collectionCaseInfoMapper.selectByExampleWithBLOBs(collectionCaseInfoExample);
        data.setData(collectionCaseInfos);
        return data;
    }

    @Override
    public void execute(BatchData<CollectionCaseInfo, MigrateDateContext> data) {
        List<CollectionCaseInfo> collectionCaseInfos = data.getData();
        Date now = new Date();
        // 中间表分案结果数据
        List<MtCaseResultInfo> mtCaseResultInfos = collectionCaseInfos.stream()
                .map(collectionCaseInfo -> {
                    MtCaseResultInfo mtCaseResultInfo = new MtCaseResultInfo();
                    Map<String, Object> outs = JSON.parseObject(collectionCaseInfo.getExtendInfo(), new TypeReference<Map<String, Object>>() {
                    });
                    BeanUtils.copyProperties(collectionCaseInfo, mtCaseResultInfo);
                    mtCaseResultInfo.setStrategyCode(collectionCaseInfo.getExecActionCode());
                    mtCaseResultInfo.setSmsTemplate(outs.get("sms_tpl") != null ? outs.get("sms_tpl").toString() : "");
                    mtCaseResultInfo.setLawTemplate(outs.get("law_tpl") != null ? outs.get("law_tpl").toString() : "");
                    mtCaseResultInfo.setId(null);
                    mtCaseResultInfo.setCreatedAt(now);
                    mtCaseResultInfo.setUpdatedAt(now);
                    return mtCaseResultInfo;
                })
                .collect(Collectors.toList());
        // 同步中间表
        mtCaseResultInfoMapper.batchInsert(mtCaseResultInfos);
    }


}
