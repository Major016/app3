package cn.caijiajia.collection.service.executor.c2o.tencent;

import cn.caijiajia.awsservice.S3Service;
import cn.caijiajia.awsservice.S3StoreMapper;
import cn.caijiajia.batchexecutor.BatchData;
import cn.caijiajia.batchexecutor.BatchExecutor;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.delegator.AvayaDelegator;
import cn.caijiajia.collection.domain.OutsourcedCollectionRecords;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecords;
import cn.caijiajia.collection.domain.OutsourcingCollectionRecordsExample;
import cn.caijiajia.collection.mapper.OutsourcedCollectionRecordsMapper;
import cn.caijiajia.collection.mapper.OutsourcingCollectionRecordsMapper;
import cn.caijiajia.collection.service.RecordInfoService;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.collection.util.FileUtils;
import cn.caijiajia.collection.util.Zip4jUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.ServiceInstanceChooser;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 *
 */
@Component
@Slf4j
public class DownRecordFileExecutor extends BatchExecutor<OutsourcedCollectionRecords, String> {

    @Autowired
    private Configs configs;

    @Autowired
    private OutsourcedCollectionRecordsMapper outsourcedCollectionRecordsMapper;

    @Autowired
    AvayaDelegator avayaDelegator;

    @Autowired
    RecordInfoService recordInfoService;

    @Autowired
    S3StoreMapper recordS3BoStoreMapper;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private S3Service s3Service;

    @Value("${aws.s3.bucketName.tencent}")
    private String tencentBucketName;

    @Autowired
    private ServiceInstanceChooser serviceInstanceChooser;

    @Override
    protected int getThreadNum() {
        return configs.getAvayaDelConf().getThreadNum();
    }

    @Override
    public BatchData<OutsourcedCollectionRecords, String> getBatchData(BatchData<OutsourcedCollectionRecords, String> batchData) {

        List<OutsourcedCollectionRecords> data = batchData.getData();

        // 先获取分页处理的临界id
        // 上次处理的数据不为空，这次查询的临界值则为上次的最大id
        // 上次处理的数据为空，这次查询的临界值则为当前批次号的最小id
        Long criticalId = CollectionUtils.isNotEmpty(data)
                ? data.get(data.size()-1).getId()
                : outsourcedCollectionRecordsMapper.getMinIdByBatchNo(batchData.getParam()) - 1;

        List<OutsourcedCollectionRecords> currData = outsourcedCollectionRecordsMapper.selectByGroupCus(criticalId, batchData.getParam());

        // 送下一页数据去处理
        batchData.setData(currData);

        return batchData;
    }

    @Override
    public void handle(OutsourcedCollectionRecords data, BatchData<OutsourcedCollectionRecords, String> batchData) {

        String key = "down_tencent_record_"+data.getCusNo();
        File zipFile = null;
        File wavFile = null;
        try {
            distributedLock.lock(key, 300);

            // 没有recordUrl的为未接通的通话，没有文件，不下载
            if (!StringUtils.isEmpty(data.getRecordSftpUrl())) {
                String tmpZipFilePath = CollectionConstants.TENCENT_RECORD_FOLDER + data.getRecordSftpUrl().substring(data.getRecordSftpUrl().lastIndexOf("/")) + ".zip";

                Map<String, OutSourceParamConf> outSourceParamConfMap = configs.getOutSourceParamConfMap();
                OutSourceParamConf outSourceParamConf = outSourceParamConfMap.get("tencent_ai");

                downFile(getEgressgatewayUrl(data.getRecordSftpUrl(), outSourceParamConf.getDownTencentApiMap()), tmpZipFilePath);
                zipFile = new File(tmpZipFilePath);

                Zip4jUtil.unZip(zipFile, outSourceParamConf.getTencentZipPwd(), CollectionConstants.TENCENT_RECORD_FOLDER);

                File fileList = new File(CollectionConstants.TENCENT_RECORD_FOLDER);
                String[] fileNameArr = fileList.list();
                for (int i = 0; i < fileNameArr.length; i++) {
                    if (fileNameArr[i].indexOf(".wav") >= 0
                            && fileNameArr[i].indexOf("SHHB_"+data.getCusNo()+"_") >= 0) {
                        wavFile = new File(CollectionConstants.TENCENT_RECORD_FOLDER+"/"+fileNameArr[i]);
                        break;
                    }
                }

                if (null != wavFile && wavFile.exists()) {
                    s3Service.uploadFile(tencentBucketName, CollectionConstants.TENCENT + "/" + data.getBatchNo(), wavFile);
                    String filePath = CollectionConstants.TENCENT + "/" + data.getBatchNo() + "/" + wavFile.getName();
                    outsourcedCollectionRecordsMapper.updateContentByContactInfo(data.getCusNo(),
                            DateUtils.convert2Str(data.getCollectionAt(), DateUtils.YMDHMS2), null, null, null, filePath);

                }
            }

        } catch (FileNotFoundException e) {
            log.warn("无音频文件{}下载：",JSONObject.toJSONString(data), e);
        } catch (Exception e) {
            log.warn("下载音频文件{}异常：",JSONObject.toJSONString(data), e);
        } finally {
            try {
                if (zipFile != null) {
                    zipFile.delete();
                }
            } catch (Exception e) {
            }
            try {
                if (wavFile != null) {
                    wavFile.delete();
                }
            } catch (Exception e) {
            }
            distributedLock.unlock(key);
        }


    }

    private String getEgressgatewayUrl(String url, Map<String, String> downApiMap){
        Iterator<String> iterator = downApiMap.keySet().iterator();
        while (iterator.hasNext()) {
            String next = iterator.next();
            url = url.replace(next, downApiMap.get(next));
        }
        return serviceInstanceChooser.choose("egressgateway").getUri().toString()+url;
    }

    private void downFile (String urlStr, String file) throws IOException {
        URL url = new URL(urlStr);
        File dist=new File(file);
        FileUtils.copyFile(url.openStream(), dist);
    }

}
