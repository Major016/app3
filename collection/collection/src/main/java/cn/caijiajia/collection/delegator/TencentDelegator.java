package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.common.constant.CollectionConstants;
import cn.caijiajia.collection.common.req.amque.BlackApplyReq;
import cn.caijiajia.collection.common.req.tencent.AudioFinishedNotifyReq;
import cn.caijiajia.collection.common.resp.tencent.AudioFinishedNotifyResp;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.util.MD5Utils;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Maps;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.cr.v20180321.CrClient;
import com.tencentcloudapi.cr.v20180321.models.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.ServiceInstanceChooser;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class TencentDelegator {

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private ServiceInstanceChooser serviceInstanceChooser;

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    private static final String API_POST_AUDIO_FINISHED_NOTIFY = "/iqic/iqic-server/automatic/callBatch/batchDownLoadAudio";


    public UploadDataFileResponse importCase(OutSourceParamConf outSourceParamConf, byte[] file, String fileName) throws Exception {

        try {
            distributedLock.lock(CollectionConstants.TENCENT_UPLOADDATAFILE_LOCK, 300);
            Thread.sleep(2000);
            // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey
            Credential cred = new Credential(outSourceParamConf.getTencentSecretId()
                    , outSourceParamConf.getTencentSecretKey());

            // 实例化要请求产品(以cvm为例)的client对象
            // https://cr.tencentcloudapi.com/
            // https://cr.ap-shenzhen-fsi.tencentcloudapi.com
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setSignMethod(ClientProfile.SIGN_SHA256);
            CrClient client = new CrClient(serviceInstanceChooser.choose("egressgateway").getUri().toString() + outSourceParamConf.getApi(), cred, "ap-shenzhen-fsi", clientProfile);

            // 实例化一个请求对象
            UploadDataFileRequest req = new UploadDataFileRequest();
            req.setFile(file);
            req.setFileName(fileName);
            req.setUploadModel("data");
            req.setOperation("Upload");
            req.setModule("Data");
            // 通过client对象调用想要访问的接口，需要传入请求对象
            return client.UploadDataFile(req);
        } finally {
            distributedLock.unlock(CollectionConstants.TENCENT_UPLOADDATAFILE_LOCK);
        }
    }

    public UploadDataFileResponse updateCase(OutSourceParamConf outSourceParamConf, byte[] file, String fileName) throws Exception {

        try {
            distributedLock.lock(CollectionConstants.TENCENT_UPLOADDATAFILE_LOCK, 300);
            Thread.sleep(2000);
            // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey
            Credential cred = new Credential(outSourceParamConf.getTencentSecretId()
                    , outSourceParamConf.getTencentSecretKey());

            // 实例化要请求产品(以cvm为例)的client对象
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setSignMethod(ClientProfile.SIGN_TC3_256);
            CrClient client = new CrClient(serviceInstanceChooser.choose("egressgateway").getUri().toString() + outSourceParamConf.getApi(), cred, "ap-shenzhen-fsi", clientProfile);

            // 实例化一个请求对象
            UploadDataFileRequest req = new UploadDataFileRequest();
            req.setFile(file);
            req.setFileName(fileName);
            req.setUploadModel("repay");
            req.setOperation("Upload");
            req.setModule("Data");

            // 通过client对象调用想要访问的接口，需要传入请求对象
            return client.UploadDataFile(req);
        } finally {
            distributedLock.unlock(CollectionConstants.TENCENT_UPLOADDATAFILE_LOCK);
        }
    }

    public DescribeTaskStatusResponse getTaskStatus(OutSourceParamConf outSourceParamConf, String taskId) throws Exception {
        try {
            distributedLock.lock(CollectionConstants.TENCENT_DESCRIBETASKSTATUS_LOCK, 300);
            Thread.sleep(2000);
            // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey
            Credential cred = new Credential(outSourceParamConf.getTencentSecretId()
                    , outSourceParamConf.getTencentSecretKey());

            // 实例化要请求产品(以cvm为例)的client对象
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setSignMethod(ClientProfile.SIGN_SHA256);
            CrClient client = new CrClient(serviceInstanceChooser.choose("egressgateway").getUri().toString() + outSourceParamConf.getApi(), cred, "ap-shenzhen-fsi", clientProfile);

            // 实例化一个请求对象
            DescribeTaskStatusRequest req = new DescribeTaskStatusRequest();
            req.setTaskId(taskId);
            req.setModule("Task");
            req.setOperation("DescribeTaskStatus");

            // 通过client对象调用想要访问的接口，需要传入请求对象
            return client.DescribeTaskStatus(req);
        } finally {
            distributedLock.unlock(CollectionConstants.TENCENT_DESCRIBETASKSTATUS_LOCK);
        }
    }

    // 提交黑名单申请
    public ApplyBlackListResponse applyBlackList(OutSourceParamConf outSourceParamConf, List<BlackApplyReq> form) throws Exception {
        // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey
        Credential cred = new Credential(outSourceParamConf.getTencentSecretId()
                , outSourceParamConf.getTencentSecretKey());

        // 实例化要请求产品(以cvm为例)的client对象
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setSignMethod(ClientProfile.SIGN_SHA256);
        CrClient client = new CrClient(serviceInstanceChooser.choose("egressgateway").getUri().toString() + outSourceParamConf.getApi(), cred, "ap-shenzhen-fsi", clientProfile);

        // 实例化一个请求对象
        ApplyBlackListRequest req = new ApplyBlackListRequest();
        req.setModule("account");
        req.setOperation("ApplyBlackList");
        SingleBlackApply[] BlackList = new SingleBlackApply[form.size()];
        for (int i = 0; i < form.size(); i++) {
            BlackApplyReq blackApplyReq = form.get(i);

            SingleBlackApply singleBlackApply = new SingleBlackApply();
            singleBlackApply.setBlackType("01");
            singleBlackApply.setOperationType(blackApplyReq.getOperationType());
            singleBlackApply.setBlackValue(blackApplyReq.getBlackValue());
            singleBlackApply.setBlackDescription(blackApplyReq.getBlackDescription());
            if (StringUtils.isNotEmpty(blackApplyReq.getBlackValidDate())) {
                singleBlackApply.setBlackValidDate(blackApplyReq.getBlackValidDate());
            }

            BlackList[i] = singleBlackApply;
        }
        req.setBlackList(BlackList);

        // 通过client对象调用想要访问的接口，需要传入请求对象
        return client.ApplyBlackList(req);
    }

    // 下载报告
    public DownloadReportResponse downloadReport(OutSourceParamConf outSourceParamConf, String form) throws Exception {
        // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey
        Credential cred = new Credential(outSourceParamConf.getTencentSecretId()
                , outSourceParamConf.getTencentSecretKey());

        // 实例化要请求产品(以cvm为例)的client对象
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setSignMethod(ClientProfile.SIGN_SHA256);
        CrClient client = new CrClient(serviceInstanceChooser.choose("egressgateway").getUri().toString() + outSourceParamConf.getApi(), cred, "ap-shenzhen-fsi", clientProfile);

        // 实例化一个请求对象
        DownloadReportRequest req = new DownloadReportRequest();
        req.setModule("Report");
        req.setOperation("DownloadReport");
        req.setReportDate(form);

        // 通过client对象调用想要访问的接口，需要传入请求对象
        return client.DownloadReport(req);
    }

    // 获取录音列表文档地址
    public DownloadRecordListResponse getDownloadRecordList(
            OutSourceParamConf outSourceParamConf,
            String bizDate) throws Exception {
        // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey
        Credential cred = new Credential(outSourceParamConf.getTencentSecretId()
                , outSourceParamConf.getTencentSecretKey());

        // 实例化要请求产品(以cvm为例)的client对象
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setSignMethod(ClientProfile.SIGN_SHA256);
        CrClient client = new CrClient(serviceInstanceChooser.choose("egressgateway").getUri().toString() + outSourceParamConf.getApi(), cred, "ap-shenzhen-fsi", clientProfile);

        // 实例化一个请求对象
        DownloadRecordListRequest req = new DownloadRecordListRequest();
        req.setModule("Record");
        req.setOperation("DownloadList");
        req.setBizDate(bizDate);
        req.setInstId(outSourceParamConf.getTencentInstId());

        // 通过client对象调用想要访问的接口，需要传入请求对象
        return client.DownloadRecordList(req);
    }

    // 获取对话文本文档地址
    public DownloadDialogueTextResponse getDownloadDialogueText(
            OutSourceParamConf outSourceParamConf,
            String reportDate) throws Exception {
        // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey
        Credential cred = new Credential(outSourceParamConf.getTencentSecretId()
                , outSourceParamConf.getTencentSecretKey());

        // 实例化要请求产品(以cvm为例)的client对象
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setSignMethod(ClientProfile.SIGN_SHA256);
        CrClient client = new CrClient(serviceInstanceChooser.choose("egressgateway").getUri().toString() + outSourceParamConf.getApi(), cred, "ap-shenzhen-fsi", clientProfile);

        // 实例化一个请求对象
        DownloadDialogueTextRequest req = new DownloadDialogueTextRequest();
        req.setModule("Report");
        req.setOperation("DownloadTextReport");
        req.setInstId(outSourceParamConf.getTencentInstId());
        req.setReportDate(reportDate);

        // 通过client对象调用想要访问的接口，需要传入请求对象
        return client.DownloadDialogueText(req);
    }

    // 获取录音列表
    public DescribeRecordsResponse getDescribeRecords(
            OutSourceParamConf outSourceParamConf,
            String startBizDate, String endBizDate) throws Exception {
        // 实例化一个认证对象，入参需要传入腾讯云账户secretId，secretKey
        Credential cred = new Credential(outSourceParamConf.getTencentSecretId()
                , outSourceParamConf.getTencentSecretKey());

        // 实例化要请求产品(以cvm为例)的client对象
        ClientProfile clientProfile = new ClientProfile();
        clientProfile.setSignMethod(ClientProfile.SIGN_SHA256);
        CrClient client = new CrClient(serviceInstanceChooser.choose("egressgateway").getUri().toString() + outSourceParamConf.getApi(), cred, "ap-shenzhen-fsi", clientProfile);

        // 实例化一个请求对象
        DescribeRecordsRequest req = new DescribeRecordsRequest();
        req.setModule("Record");
        req.setOperation("List");
        req.setInstId(outSourceParamConf.getTencentInstId());
        req.setStartBizDate(startBizDate);
        req.setEndBizDate(endBizDate);

        // 通过client对象调用想要访问的接口，需要传入请求对象
        return client.DescribeRecords(req);
    }

    /**
     * 质检录音上传完成通知
     */
    public AudioFinishedNotifyResp
    audioFinishedNotify(OutSourceParamConf outSourceParamConf, AudioFinishedNotifyReq audioFinishedNotifyReq) throws Exception {

        String appId = outSourceParamConf.getTencentQiAppId();
        String accessKey = outSourceParamConf.getTencentQiAccessKey();
        String secretKey = outSourceParamConf.getTencentQiSecretKey();

        String requestStr = JSON.toJSONString(audioFinishedNotifyReq, SerializerFeature.MapSortField) + appId + accessKey;
        String requestMd5Str = MD5Utils.MD5(requestStr);
        String signature = MD5Utils.getSign(requestMd5Str, secretKey);

        Map<String, String> headers = Maps.newHashMap();
        headers.put("Content-Type", "application/json");
        headers.put("appId", appId);
        headers.put("accessKey", accessKey);
        headers.put("signature", signature);

        System.out.println(headers);
        System.out.println(audioFinishedNotifyReq);

        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApiV2() + API_POST_AUDIO_FINISHED_NOTIFY,
                        JSON.toJSONString(audioFinishedNotifyReq),
                        headers,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                AudioFinishedNotifyResp.class);

    }


    public static void main(String[] args) {
        String appId = "IQICCLOUD-52467189";
        String accessKey = "iqic@1234!";
        AudioFinishedNotifyReq req = AudioFinishedNotifyReq.builder()
                .batchName("20201124-Audio")
                .trackType(1)
                .industryId(2)
                .isComplete(0)
                .totalCount(1723)
                .build();

        System.out.println(JSON.toJSONString(req, SerializerFeature.MapSortField));

        String requestStr = JSON.toJSONString(req, SerializerFeature.MapSortField) + appId + accessKey;
        System.out.println("requestStr:"+requestStr);
        // MD5加密
        String requestMd5Str = MD5Utils.MD5(requestStr);
        System.out.println("requestMd5Str:"+requestMd5Str);
        // HmacSHA256加密
        String signature = MD5Utils.getSign(requestMd5Str, "Cs7!58H@Zxf");
        System.out.println("signature签名:"+ signature);
    }



}
