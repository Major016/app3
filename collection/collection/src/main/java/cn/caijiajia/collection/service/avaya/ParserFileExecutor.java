package cn.caijiajia.collection.service.avaya;

import cn.caijiajia.collection.bo.avaya.ParserFileBeginTaskBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.CommonStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.AvayaDelegator;
import cn.caijiajia.collection.domain.AvayaFileProcess;
import cn.caijiajia.collection.domain.AvayaFileProcessExample;
import cn.caijiajia.collection.mapper.AvayaFileProcessMapper;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import cn.caijiajia.collection.service.avaya.parser.BaseParser;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 *
 */
@Component
@Slf4j
public class ParserFileExecutor extends BatchExecutor<AvayaFileProcess, ParserFileBeginTaskBo> {

    @Autowired
    private Configs configs;

    @Autowired
    AvayaRecordMapper avayaRecordMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    AvayaDelegator avayaDelegator;

    @Autowired
    private AvayaFileProcessMapper avayaFileProcessMapper;

    @Autowired
    AvayaFileProcessService avayaFileProcessService;

    @Override
    protected int getThreadNum() {
        return 2;
    }

    @Override
    public BatchData<AvayaFileProcess, ParserFileBeginTaskBo> getBatchData(BatchData<AvayaFileProcess, ParserFileBeginTaskBo> batchData) {

        ParserFileBeginTaskBo param = batchData.getParam();

        AvayaFileProcessExample example = new AvayaFileProcessExample();
        AvayaFileProcessExample.Criteria criteria = example.createCriteria();
        criteria.andProcessStatusEqualTo(CommonStatusEnum.INIT.toString());
        if (StringUtils.isNotEmpty(param.getType())) {
            criteria.andTypeEqualTo(param.getType());
        }
        example.setOrderByClause("id limit 500");
        List<AvayaFileProcess> currData = avayaFileProcessMapper.selectByExample(example);

        log.info("解析avaya文件：{}", currData.size());

        // 送下一页数据去处理
        batchData.setData(currData);

        return batchData;
    }

    @Override
    public void handle(AvayaFileProcess data, BatchData<AvayaFileProcess, ParserFileBeginTaskBo> batchData) {
        // 数据从datahub搬运到collection库中
        String key = CollectionConstants.AVAYA_FILE_PARSER + data.getId();
        distributedLock.lock(key);
        AvayaFileProcess temp = avayaFileProcessMapper.selectByPrimaryKey(data.getId());
        try {
            if (CommonStatusEnum.INIT.toString().equals(temp.getProcessStatus())) {
                BaseParser parser = avayaFileProcessService.findParer(data);
                if (null != parser) {
                    log.warn("执行数据转换:" + data);
                    parser.parse(data);
                    log.warn("执行数据转换完毕:" + data);

                } else {
                    log.warn("找不到parser", JSON.toJSONString(data));
                    AvayaFileProcess record = new AvayaFileProcess();
                    record.setProcessStatus("INIT_TO_PROCESS");
                    record.setId(data.getId());
                    avayaFileProcessMapper.updateByPrimaryKeySelective(record);
                }
            }

        } catch (Exception e) {
            log.error("解析sftp文件异常{}：",JSONObject.toJSONString(data), e);
        } finally {
            distributedLock.unlock(key);
        }

    }

}
