package cn.caijiajia.collection.service.avaya;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.awsservice.S3StoreMapper;
import cn.caijiajia.batchexecutor.BatchExecutorService;
import cn.caijiajia.collection.bo.avaya.AvayaRecordBo;
import cn.caijiajia.collection.bo.avaya.DelRecordBeginTaskBo;
import cn.caijiajia.collection.bo.avaya.DownRecordBeginTaskBo;
import cn.caijiajia.collection.bo.avaya.RecordInfoSyncBeginTaskBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.constant.CommonStatusEnum;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.delegator.AvayaDelegator;
import cn.caijiajia.collection.domain.AvayaRecord;
import cn.caijiajia.collection.domain.AvayaRecordExample;
import cn.caijiajia.collection.form.Record;
import cn.caijiajia.collection.mapper.AvayaRecordMapper;
import cn.caijiajia.collection.mapper.DbDateMapper;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.FileUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Created by xuhualong on 2017/2/11.
 */
@Component
public class RecordService {

    private Logger logger = LoggerFactory.getLogger(RecordService.class);

    @Autowired
    private AvayaRecordMapper avayaRecordMapper;
    @Autowired
    private DbDateMapper dbDateMapper;

    @Autowired
    private AvayaDelegator avayaDelegator;

    @Autowired
    private S3Service s3Service;
    @Autowired
    private String avayaBucketName;
    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private BatchExecutorService batchService;
    @Autowired
    private DownRecordExecutor downRecordExecutor;
    @Autowired
    private AvayaRecordSyncExecutor avayaRecordSyncExecutor;
    @Autowired
    private DelRecordExecutor delRecordExecutor;

    @Autowired
    S3StoreMapper recordS3BoStoreMapper;

    @Autowired
    Configs configs;


    public void storeRecordList(List<Record> recordList, String sourceId) {
        List<AvayaRecord> avayaRecordList = Lists.newArrayList();
        for (Record r : recordList) {
            AvayaRecord record = new AvayaRecord();
            record.setAgentId(r.getAgentId());
            record.setAntime(r.getAntime());
            record.setCalled(r.getCalled());
            record.setCallFlag(r.getCallFlag());
            record.setCallId(r.getCallId());
            record.setCause(r.getCause());
            record.setDevice(r.getDevice());
            record.setDir(r.getDir());
            record.setDuration(r.getDuration());
            record.setMediaNo(r.getMediaNo());
            record.setStatus(CommonStatusEnum.INIT.toString());
            record.setStime(r.getStime());
            record.setEtime(r.getEtime());
            record.setRecordUrl(r.getRecordUrl());
            record.setSourceId(sourceId);
            if (StringUtils.isEmpty(record.getCalled())) {
                record.setCalled(r.getPhone());
            }
            avayaRecordList.add(record);
        }
        if (CollectionUtils.isNotEmpty(recordList)) {
            avayaRecordMapper.batchInsert(avayaRecordList);
        }
    }

    public void storeRecord(String callId, String called, String device, String recordUrl, Date recordTime) {
        AvayaRecord record = new AvayaRecord();
        record.setCalled(called);
        record.setCallId(callId);
        record.setDevice(device);
        record.setRecordUrl(recordUrl);
        record.setRecordTime(recordTime);
        record.setStatus(CommonStatusEnum.INIT.toString());
        avayaRecordMapper.insert(record);


    }

    private void uploadFileToS3(File file, String folderName) {
        s3Service.uploadFile(avayaBucketName, folderName, file);
    }

    /**
     * 获取录音文件
     *
     * @param record
     * @param response
     */
    public void getRecord(Record record, HttpServletResponse response) throws IOException {
        AvayaRecord avayaRecord = null;
        String filePath = "";

        AvayaRecordExample avayaRecordExample = new AvayaRecordExample();
        avayaRecordExample.createCriteria().andCallIdEqualTo(record.getCallId()).andCalledEqualTo(record.getCalled());
        List<AvayaRecord> avayaRecordList = avayaRecordMapper.selectByExample(avayaRecordExample);
        if (CollectionUtils.isNotEmpty(avayaRecordList)) {
            avayaRecord = avayaRecordList.get(0);
        }

        if(configs.getRecordDownLoadFixSwitch() == 1){
            filePath = this.getFilePath(record);

        }else{
            if (null != avayaRecord) {
                // 因为avaya编号规则变动，该地方callflag已经不是一次通话的标识，两条数据的callflag不一样了为callid+时间
                // 但是callid每年是唯一的，所以这里要做特殊处理
                if (StringUtils.isEmpty(avayaRecord.getRecordUrl()) && StringUtils.isNotEmpty(avayaRecord.getCallFlag())) {
                    avayaRecordExample.clear();
                    avayaRecordExample.createCriteria().andCallIdEqualTo(avayaRecord.getCallId()).andRecordUrlIsNotNull();
                    List<AvayaRecord> includeRecordList = avayaRecordMapper.selectByExample(avayaRecordExample);
                    // 数据要是同一年的，就是该录音存在录音文件的数据
                    for (AvayaRecord temp : includeRecordList) {
                        if (DateUtils.equalYear(temp.getCreatedAt(), avayaRecord.getCreatedAt())) {
                            avayaRecord = temp;
                        }
                    }

                }

                if (StringUtils.isEmpty(avayaRecord.getS3Url())) {
                    try {

                        filePath = getAndUpdateRecord(avayaRecord);
                    } catch (Exception e) {
                        logger.error(ErrorResponseConstants.HAS_NOT_RECORD_MSG, e);
                        throw new CjjClientException(ErrorResponseConstants.HAS_NOT_RECORD_CODE, ErrorResponseConstants.HAS_NOT_RECORD_MSG);
                    }


                } else {
                    filePath = avayaRecord.getS3Url();
                }
            }
        }


        try {
            if (StringUtils.isEmpty(filePath)) {
                // 现从s3拉取
                List<AvayaRecordBo> list = recordS3BoStoreMapper.getList(AvayaRecordBo.class, record.getCallId());
                for (AvayaRecordBo avayaRecordBo : list) {
                    if (StringUtils.isNotEmpty(avayaRecordBo.getS3Url())
                            && record.getCalled().equals(avayaRecordBo.getCalled())) {
                        filePath = avayaRecordBo.getS3Url();
                        break;
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("读取录音文件信息异常：{}", record.getCallId(), e);
        }

        if (StringUtils.isEmpty(filePath)) {
            throw new CjjClientException(1001, "无录音文件");
        }

        OutputStream out = null;

        try {
            InputStream file = s3Service.downloadFile(avayaBucketName, filePath);
            byte[] bytes = IOUtils.toByteArray(file);

            response.reset();
            response.setHeader("content-Type", "audio/wav");
            response.setHeader("content-disposition", "attachment;filename=" + filePath.substring(filePath.lastIndexOf("\\") + 1));
            IOUtils.write(bytes, response.getOutputStream());
        } catch (Exception e) {
            logger.warn("Get Record Exception", e);
            throw new CjjClientException(e);
        } finally {
            if (out != null) {
                out.close();
            }
        }


    }

    private String getFilePath(Record record) {
        String filePath = null;
        AvayaRecordExample avayaRecordExample = new AvayaRecordExample();
        avayaRecordExample.createCriteria().andCallIdEqualTo(record.getCallId());
        List<AvayaRecord> avayaRecordList = avayaRecordMapper.selectByExample(avayaRecordExample);

        if(StringUtils.isBlank(record.getCalled())) return filePath;

        Optional<AvayaRecord> oldRecord = avayaRecordList.stream()
                .filter(ele -> record.getCalled().equals(ele.getCalled()))
                .findFirst();

        if(oldRecord.isPresent() && StringUtils.isNotBlank(oldRecord.get().getS3Url())){
            filePath = oldRecord.get().getS3Url();
            return filePath;
        }

        if(oldRecord.isPresent()){
            Optional<AvayaRecord> result = avayaRecordList.stream()
                    .filter(ele -> DateUtils.equalYear(ele.getCreatedAt(), oldRecord.get().getCreatedAt()))
                    .filter(ele -> StringUtils.isNotBlank(ele.getRecordUrl()))
                    .findFirst();
            filePath= result.isPresent() ? result.get().getS3Url() : null;
        }
        return filePath;
    }

    @SuppressWarnings("all")
    private String getAndUpdateRecord(AvayaRecord avayaRecord) throws Exception {
        if (StringUtils.isEmpty(avayaRecord.getRecordUrl())) {
            avayaRecord.setStatus(CommonStatusEnum.DONE.toString());
            avayaRecordMapper.updateByPrimaryKeySelective(avayaRecord);
            return "";
        }
        String filePath;
        SimpleDateFormat sdf = new SimpleDateFormat(CollectionConstants.SIMPLE_FORMAT_DATE);
        String dateStr = sdf.format(dbDateMapper.getDate());

        File file = null;
        if (StringUtils.isEmpty(avayaRecord.getSourceId())
                || "avaya_cuishou".equals(avayaRecord.getSourceId())) {
            file = avayaDelegator.getRecordFile(avayaRecord.getRecordUrl(), "avaya_cuishou");
        } else if ("avaya_dianxiao".equals(avayaRecord.getSourceId())) {
            file = avayaDelegator.getRecordFile(avayaRecord.getMediaNo()+"?file="+avayaRecord.getRecordUrl(), "avaya_dianxiao");
        } else if ("avaya_cuishou_v2".equals(avayaRecord.getSourceId())) {
            file = avayaDelegator.getRecordFile(avayaRecord.getMediaNo()+"?file="+avayaRecord.getRecordUrl(), "avaya_cuishou_v2");
        }

        if (null != file) {
            uploadFileToS3(file, CollectionConstants.AVAYA + "/" + dateStr);
            file.deleteOnExit();
        }

        filePath = CollectionConstants.AVAYA + "/" + dateStr + "/" + file.getName();
        avayaRecord.setS3Url(filePath);
        avayaRecord.setStatus(CommonStatusEnum.DONE.toString());
        avayaRecordMapper.updateByPrimaryKeySelective(avayaRecord);
        return filePath;
    }

    /**
     *
     * @author changyong
     * @date 2018/11/8 | 上午9:34
     *
     * @Description:
     * 采用downLoadRecordV2下载，该方法废弃
     *
     * @param: 
     * @return: 
     */
    @Deprecated
    public void downLoadRecord() {

        File folder = new File(CollectionConstants.TMP_AVAYA_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();

        }
        List<AvayaRecord> list = findUnProcessRecord();

        for (AvayaRecord record : list) {
            String key = CollectionConstants.AVAYA_RECORD_DOWN + record.getId();
            distributedLock.lock(key);

            try {
                getAndUpdateRecord(record);
            } catch (Exception e) {
                logger.warn(ErrorResponseConstants.GET_RECORD_ERROR_MSG, e);
            } finally {
                distributedLock.unlock(key);
            }

        }

        try {
            FileUtils.deleteAllFilesOfDir(folder);
        } catch (Exception e) {
            logger.error("删除文件失败", e);
        }


    }

    private List<AvayaRecord> findUnProcessRecord() {
        AvayaRecordExample example = new AvayaRecordExample();
        example.createCriteria().andStatusEqualTo(CommonStatusEnum.INIT.toString());
        example.setOrderByClause("updated_at asc limit 50");
        return avayaRecordMapper.selectByExample(example);
    }

    /**
     *
     * @author changyong
     * @date 2018/11/7 | 下午7:37
     *
     * @Description:
     *  重构avaya文件下载
     *
     * @param: 
     * @return: 
     */
    public void downLoadRecordV2() {
        File folder = new File(CollectionConstants.TMP_AVAYA_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        DownRecordBeginTaskBo downRecordBeginTaskBo = DownRecordBeginTaskBo.builder().build();
        batchService.execute(downRecordExecutor, downRecordBeginTaskBo);

    }


    /**
     *
     * @author changyong
     * @date 2018/11/9 | 上午10:11
     *
     * @Description:
     *  同步汇总清洗avaya_record数据任务
     *
     * @param: 
     * @return: 
     */
    public void avayaRecordSync(String s) {

        RecordInfoSyncBeginTaskBo recordInfoSyncBeginTaskBo
                = RecordInfoSyncBeginTaskBo.builder()
                .maxId(s == null ? null : Integer.parseInt(s))
                .build();
        batchService.execute(avayaRecordSyncExecutor, recordInfoSyncBeginTaskBo);

    }

    public void delAvayaRecord() {
        logger.info("avaya_record表清理开始");
        DelRecordBeginTaskBo delRecordBeginTaskBo = DelRecordBeginTaskBo.builder().build();
        batchService.execute(delRecordExecutor, delRecordBeginTaskBo);
        logger.info("avaya_record表清理结束");
    }

}

