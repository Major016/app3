package cn.caijiajia.collectionengine.service.executor;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collectionengine.bo.MigrateDateContext;
import cn.caijiajia.collectionengine.domain.ares.MtPhoneRelation;
import cn.caijiajia.collectionengine.domain.datahub.PhnNumRelationModelM1m2DailyTop5;
import cn.caijiajia.collectionengine.domain.datahub.PhnNumRelationModelM1m2DailyTop5Example;
import cn.caijiajia.collectionengine.mapper.ares.MtPhoneRelationMapper;
import cn.caijiajia.collectionengine.mapper.datahub.PhnNumRelationModelM1m2DailyTop5Mapper;
import cn.caijiajia.collectionengine.service.MtBatchJobStatusService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2021/12/22
 */
@Service
@Slf4j
public class PhoneRelationMigrateExecutor extends BatchExecutor<PhnNumRelationModelM1m2DailyTop5, MigrateDateContext> {
    @Resource
    private MtPhoneRelationMapper mtPhoneRelationMapper;

    @Resource
    private PhnNumRelationModelM1m2DailyTop5Mapper phnNumRelationModelM1m2DailyTop5Mapper;

    @Override
    public BatchData<PhnNumRelationModelM1m2DailyTop5, MigrateDateContext> getBatchData(BatchData<PhnNumRelationModelM1m2DailyTop5, MigrateDateContext> batchData) {
        MigrateDateContext migrateDateContext = batchData.getParam();
        PhnNumRelationModelM1m2DailyTop5Example phnNumRelationModelM1m2DailyTop5Example = new PhnNumRelationModelM1m2DailyTop5Example();
        phnNumRelationModelM1m2DailyTop5Example.createCriteria()
                .andBatchNoEqualTo(migrateDateContext.getBatchNo())
                .andEtlIdGreaterThan(getLastItem(batchData)!=null?getLastItem(batchData).getEtlId():0);
        phnNumRelationModelM1m2DailyTop5Example.setOrderByClause("etl_id asc limit "+migrateDateContext.getPageSize());
        List<PhnNumRelationModelM1m2DailyTop5> phnNumRelationModelM1m2DailyTop5s = phnNumRelationModelM1m2DailyTop5Mapper.selectByExample(phnNumRelationModelM1m2DailyTop5Example);
        batchData.setData(phnNumRelationModelM1m2DailyTop5s);
        return batchData;
    }

    @Override
    public void execute(BatchData<PhnNumRelationModelM1m2DailyTop5, MigrateDateContext> data) {
        List<PhnNumRelationModelM1m2DailyTop5> phoneRelations = data.getData();
        List<MtPhoneRelation> mtPhoneRelations = phoneRelations.stream().map(phoneRelation -> {
            MtPhoneRelation mtPhoneRelation = new MtPhoneRelation();
            BeanUtils.copyProperties(phoneRelation, mtPhoneRelation);
            mtPhoneRelation.setCreatedAt(new Date());
            mtPhoneRelation.setUpdatedAt(new Date());
            return mtPhoneRelation;
        }).collect(Collectors.toList());

        mtPhoneRelationMapper.batchInsert(mtPhoneRelations);
        log.info("已处理联系人数据,分页范围,etl_id:{}~{}",phoneRelations.get(0).getEtlId(),phoneRelations.get(phoneRelations.size()-1).getEtlId());

    }
}
