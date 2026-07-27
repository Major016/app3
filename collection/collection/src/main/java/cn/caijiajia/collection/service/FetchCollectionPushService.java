package cn.caijiajia.collection.service;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collection.ares.domain.*;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmDownloadInfoMapper;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmDownloadLogMapper;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmInfoMapper;
import cn.caijiajia.collection.ares.mapper.PlcFetchCollectBpmUidInfoMapper;
import cn.caijiajia.collection.bo.ExcelCollectPushAllBpmRgcjBo;
import cn.caijiajia.collection.bo.ExcelCollectPushAllBpmRgsmsBo;
import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.converter.CollectionBpmConverter;
import cn.caijiajia.collection.datahub.domain.*;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAllBpmResultDiMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAllBpmRgcjDiMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAllBpmRglyDiMapper;
import cn.caijiajia.collection.datahub.mapper.AdsAppCollectPushAllBpmRgsmsDiMapper;
import cn.caijiajia.collection.util.CommonUtils;
import cn.caijiajia.collection.util.Zip4jUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.oaplus.feignclient.OaplusAwsbpmFeignClient;
import cn.caijiajia.redis.client.RedisClient;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * bpm service
 */
@Slf4j
@Service
public class FetchCollectionPushService {

    /**
     * The Ads app collect push all bpm result di mapper.
     */
    @Autowired
    AdsAppCollectPushAllBpmResultDiMapper adsAppCollectPushAllBpmResultDiMapper;
    /**
     * The Plc fetch collect bpm info mapper.
     */
    @Autowired
    PlcFetchCollectBpmInfoMapper plcFetchCollectBpmInfoMapper;
    /**
     * The Plc fetch collect bpm uid info mapper.
     */
    @Autowired
    PlcFetchCollectBpmUidInfoMapper plcFetchCollectBpmUidInfoMapper;
    /**
     * The Ads app collect push all bpm rgcj di mapper.
     */
    @Autowired
    AdsAppCollectPushAllBpmRgcjDiMapper adsAppCollectPushAllBpmRgcjDiMapper;
    /**
     * The Ads app collect push all bpm rgly di mapper.
     */
    @Autowired
    AdsAppCollectPushAllBpmRglyDiMapper adsAppCollectPushAllBpmRglyDiMapper;
    /**
     * The Ads app collect push all bpm rgsms di mapper.
     */
    @Autowired
    AdsAppCollectPushAllBpmRgsmsDiMapper adsAppCollectPushAllBpmRgsmsDiMapper;
    /**
     * The Collection bpm converter.
     */
    @Autowired
    CollectionBpmConverter collectionBpmConverter;
    @Autowired
    private OssService ossService;
    @Value("${workphone.callrecords.oss.bucketName}")
    private String bucketName;
    /**
     * The Oaplus awsbpm feign client.
     */
    @Autowired
    OaplusAwsbpmFeignClient oaplusAwsbpmFeignClient;
    /**
     * The Plc fetch collect bpm download info mapper.
     */
    @Autowired
    PlcFetchCollectBpmDownloadInfoMapper plcFetchCollectBpmDownloadInfoMapper;
    @Autowired
    private Configs configs;
    /**
     * The Plc fetch collect bpm download log mapper.
     */
    @Autowired
    PlcFetchCollectBpmDownloadLogMapper plcFetchCollectBpmDownloadLogMapper;
    @Resource(name = "amqueHistory")
    private RedisClient redisClient;

    @Autowired
    FetchCollectionTranService fetchCollectionTranService;
    /**
     * Execute.
     *
     * @param externalData the external data
     */
    public void execute(String externalData){
        //校验目录
        checkMkdir(CollectionConstants.TMP_BPM_FOLDER);
        //获取批次号
        String batchNo = CommonUtils.getBatchNo(new Date());
        //根据批次号查询数据是否产出
        AdsAppCollectPushAllBpmResultDiExample resultDiExample = new AdsAppCollectPushAllBpmResultDiExample();
        resultDiExample.createCriteria().andBatchNoEqualTo(batchNo).andBatchStatusEqualTo("1");
        int num = adsAppCollectPushAllBpmResultDiMapper.countByExample(resultDiExample);
        if(num==0){
            log.info("fetchCollectionPushService 数据未产出");
            return;
        }
        //查询今天有要推送的文件
        List<PlcFetchCollectBpmInfo> list = plcFetchCollectBpmInfoMapper.selectByInit();
        if(CollectionUtils.isEmpty(list)){
            return;
        }
        list.stream().forEach(item->{
            try{
                fetchCollectionTranService.executeBpm(item);
            }catch (Exception e){
                PlcFetchCollectBpmInfo update = new PlcFetchCollectBpmInfo();
                update.setId(item.getId());
                update.setStatus("FAIL");
                String msg = e.getMessage();
                if(msg.length()>1000){
                    msg= msg.substring(1000);
                }
                update.setFailedReason(msg);
                plcFetchCollectBpmInfoMapper.updateByPrimaryKeySelective(update);
            }
        });


    }



    /**
     * Check mkdir.
     *
     * @param path the path
     */
    public void checkMkdir(String path){
        File folder = new File(path);
        if (!folder.exists()) {
            try {
                folder.mkdirs();
            } catch (Exception e) {
                throw new CjjServerException(e);
            }
        }
    }


    /**
     * Generate url string.
     *
     * @param downloadId the download id
     * @param userName   the user name
     * @return the string
     */
    public String generateUrl(String downloadId,String userName){
        PlcFetchCollectBpmDownloadInfoExample example = new PlcFetchCollectBpmDownloadInfoExample();
        example.createCriteria().andDownloadIdEqualTo(downloadId);
        List<PlcFetchCollectBpmDownloadInfo> list = plcFetchCollectBpmDownloadInfoMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(list)){
            throw new CjjClientException(10001,"下载记录不存在");
        }
        PlcFetchCollectBpmDownloadLog downloadLog = new PlcFetchCollectBpmDownloadLog();
        downloadLog.setBpmNo(list.get(0).getBpmNo());
        downloadLog.setDownloadId(downloadId);
        downloadLog.setUserUid(userName);
        plcFetchCollectBpmDownloadLogMapper.insertSelective(downloadLog);
        String token = IdUtil.fastSimpleUUID()+IdUtil.fastSimpleUUID();
        //存入redis
        redisClient.getRedisOps().opsForValue().set(token, downloadId,1L, TimeUnit.MINUTES);
        return configs.getAresHost()+token;
    }
}
