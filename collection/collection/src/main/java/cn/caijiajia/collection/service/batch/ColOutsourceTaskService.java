package cn.caijiajia.collection.service.batch;

import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.collection.bo.c2o.C2OTaskBatchBo;
import cn.caijiajia.collection.common.constant.Col2OutsourceTaskStatusEnum;
import cn.caijiajia.collection.configuration.C2OParamConf;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.domain.ColOutsourceTask;
import cn.caijiajia.collection.domain.ColOutsourceTaskExample;
import cn.caijiajia.collection.mapper.ColOutsourceTaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * @Auther: changyong
 * @Date: 2018/5/7 16:57
 * @Description: 推送外包数据
 */
@Service
@Slf4j
public class ColOutsourceTaskService {

    @Autowired
    private ColOutsourceTaskMapper colOutsourceTaskMapper;

    @Autowired
    private Configs configs;

    /**
     * @auther: changyong
     * @date: 2018/5/9 下午4:04
     * @Description: 查询上传同步的task
     */
    public List<ColOutsourceTask> getUploadedBatchData(BatchData<ColOutsourceTask, C2OTaskBatchBo> batchData) {

        C2OTaskBatchBo c2OTaskBatchBo = batchData.getParam();

        //查询部分还款的和刚上传的
        List<String> status = new ArrayList<>();
        status.add(Col2OutsourceTaskStatusEnum.UPDATE_CASE.name());
        status.add(Col2OutsourceTaskStatusEnum.UPLOADED.name());
        status.add(Col2OutsourceTaskStatusEnum.UPDATE_CASE_PART_TRADE.name());

        List<ColOutsourceTask> data = batchData.getData();

        C2OParamConf.OutSourceConf outSourceConf = configs.getC2OParamConf().getOutSourceConfMap().get(c2OTaskBatchBo.getOutSourceId());

        ColOutsourceTaskExample example = new ColOutsourceTaskExample();
        example.setOrderByClause("id ASC LIMIT " + outSourceConf.getUpdateLimit());
        ColOutsourceTaskExample.Criteria criteria = example.createCriteria();
        criteria.andBatchNoEqualTo(c2OTaskBatchBo.getBatchNo())
                .andStatusIn(status);

        if (CollectionUtils.isNotEmpty(data)) {
            criteria.andIdGreaterThan(data.get(data.size() - 1).getId());
        }

        return colOutsourceTaskMapper.selectByExample(example);
    }

}
