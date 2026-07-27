package cn.caijiajia.collection.service.avaya;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.collection.bo.avaya.DownRecordBeginTaskBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.CommonStatusEnum;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.AvayaDelegator;
import cn.caijiajia.collection.domain.AvayaRecord;
import cn.caijiajia.collection.domain.AvayaRecordExample;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import cn.caijiajia.collection.mapper.DbDateMapper;
import cn.caijiajia.collection.service.RecordInfoService;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 *
 */
@Component
@Slf4j
public class DownRecordExecutor extends BatchExecutor<AvayaRecord, DownRecordBeginTaskBo> {

    @Autowired
    private Configs configs;

    @Autowired
    AvayaRecordMapper avayaRecordMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    AvayaDelegator avayaDelegator;

    @Autowired
    private DbDateMapper dbDateMapper;

    @Autowired
    private S3Service s3Service;

    @Autowired
    private String avayaBucketName;

    @Autowired
    RecordInfoService recordInfoService;

    @Override
    protected int getThreadNum() {
        return configs.getAvayaDownConf().getThreadNum();
    }

    @Override
    public BatchData<AvayaRecord, DownRecordBeginTaskBo> getBatchData(BatchData<AvayaRecord, DownRecordBeginTaskBo> batchData) {

        AvayaRecordExample example = new AvayaRecordExample();
        example.createCriteria()
                .andStatusEqualTo(CommonStatusEnum.INIT.toString());
        example.setOrderByClause(" id asc limit " + configs.getAvayaDownConf().getPageSize());
        List<AvayaRecord> currData = avayaRecordMapper.selectByExample(example);

        // 送下一页数据去处理
        batchData.setData(currData);
        return batchData;
    }

    @Override
    @SuppressWarnings("all")
    public void handle(AvayaRecord data, BatchData<AvayaRecord, DownRecordBeginTaskBo> batchData) {
        // 数据从datahub搬运到collection库中
        String key = CollectionConstants.AVAYA_RECORD_DOWN + data.getId();
        distributedLock.lock(key);
        AvayaRecord temp = new AvayaRecord();
        temp.setId(data.getId());
        temp.setStatus(CommonStatusEnum.DONE.toString());
        File file = null;
        try {
            // 没有recordUrl的为未接通的通话，没有文件，不下载
            if (StringUtils.isEmpty(data.getRecordUrl())) {
                avayaRecordMapper.updateByPrimaryKeySelective(temp);
            } else {
                String filePath;
                SimpleDateFormat sdf = new SimpleDateFormat(CollectionConstants.SIMPLE_FORMAT_DATE);
                String dateStr = sdf.format(dbDateMapper.getDate());

                //avaya服务器迁移前的请求
                if (StringUtils.isEmpty(data.getSourceId())
                    || "avaya_cuishou".equals(data.getSourceId())) {
                    file = avayaDelegator.getRecordFile(data.getRecordUrl(), "avaya_cuishou");
                } else if ("avaya_dianxiao".equals(data.getSourceId())) {
                    file = avayaDelegator.getRecordFile(data.getMediaNo()+"?file="+data.getRecordUrl(), "avaya_dianxiao");
                    //avaya服务器迁移后的请求
                } else if ("avaya_cuishou_v2".equals(data.getSourceId())) {
                    file = avayaDelegator.getRecordFile(data.getMediaNo()+"?file="+data.getRecordUrl(), "avaya_cuishou_v2");
                    //电销avaya服务器迁移后的请求
                } else if ("avaya_dianxiao_v2".equals(data.getSourceId())) {
                    file = avayaDelegator.getRecordFile(data.getMediaNo()+"?file="+data.getRecordUrl(), "avaya_dianxiao_v2");
                }
                if (null != file) {
                    s3Service.uploadFile(avayaBucketName, CollectionConstants.AVAYA + "/" + dateStr, file);
                    filePath = CollectionConstants.AVAYA + "/" + dateStr + "/" + file.getName();
                    temp.setS3Url(filePath);
                    avayaRecordMapper.updateByPrimaryKeySelective(temp);
                    // 顺带迁移数据到AvayaRecord中
                    AvayaRecord ar = avayaRecordMapper.selectByPrimaryKey(data.getId());
                    recordInfoService.avayaToRecordInfo(ar);
                }

            }

        } catch (FileNotFoundException e) {
            avayaRecordMapper.updateByPrimaryKeySelective(temp);
            log.warn("无音频文件{}下载：",JSONObject.toJSONString(data), e);
        } catch (Exception e) {
            log.warn("下载音频文件{}异常：",JSONObject.toJSONString(data), e);
        } finally {
            try {
                if (file != null) {
                    file.delete();
                }
            } catch (Exception e) {
            }
            distributedLock.unlock(key);
        }

    }

}
