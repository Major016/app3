package cn.caijiajia.collection.delegator;

import cn.caijiajia.collection.bo.ftp.FtpServer;
import cn.caijiajia.collection.bo.sftp.SftpServer;
import cn.caijiajia.collection.common.req.woyang.AudioFinishedNotifyReq;
import cn.caijiajia.collection.common.req.woyang.RepayRecordReq;
import cn.caijiajia.collection.common.resp.woyang.RepayRecordResp;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.OutSourceParamConf;
import cn.caijiajia.collection.service.ftp.FtpService;
import cn.caijiajia.collection.service.sftp.SftpService;
import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.feign.constant.HttpMediaTypeConstant;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Map;

/**
 *
 * @author changyong
 * @date 2020/4/26 | 11:26 上午
 *
 * @Description:
 */
@Component
@Slf4j
public class WoYangDelegator {

    @Autowired
    private Configs configs;

    //更新实时还款接口
    private static final String API_POST_REPAY_RECORD = "/repayRecord.do";
    private static final String API_POST_AUDIO_FINISHED_NOTIFY = "/notify/audioFinishedNotify";

    @Autowired
    FtpService ftpService;

    @Autowired
    SftpService sftpService;

    @Autowired
    private HttpClientServiceTemplate httpClientServiceTemplate;

    /**
     *
     * @author changyong
     * @date 2020/4/26 | 5:40 下午
     *
     * @Description:
     * 上传逾期客户文本数据
     *
     * @param:
     * @return:
     */
    public void uploadFile(InputStream inputStream, String ftpFolder, String ftpFileName) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("woyang_ai");
//        FtpServer ftpServer = FtpServer.builder()
//                .host(outSourceParamConf.getWoyangFtpIp())
//                .port(outSourceParamConf.getWoyangFtpPort())
//                .username(outSourceParamConf.getWoyangFtpUser())
//                .password(outSourceParamConf.getWoyangFtpPwd())
//                .build();
//        ftpService.uploadForIs(ftpServer, inputStream, outSourceParamConf.getWoyangFtpPath()+"/"+ftpFolder, ftpFileName);

        SftpServer sftpServer = SftpServer.builder()
                .host(outSourceParamConf.getWoyangFtpIp())
                .port(outSourceParamConf.getWoyangFtpPort())
                .username(outSourceParamConf.getWoyangFtpUser())
                .password(outSourceParamConf.getWoyangFtpPwd())
                .build();
        sftpService.uploadForIsByMk(sftpServer, inputStream, outSourceParamConf.getWoyangFtpPath()+"/"+ftpFolder, ftpFileName);
    }

    /**
     *
     * @author changyong
     * @date 2020/4/26 | 11:33 上午
     *
     * @Description: 更新还款，部分还款等客户数据
     *
     * @param: 
     * @return: 
     */
    public RepayRecordResp repayRecord(RepayRecordReq req) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("woyang_ai");
        req.setRequestCode(outSourceParamConf.getWoyangRequestCode());
        req.setKey(req.getMd5Key(outSourceParamConf.getWoyangReqCode()));
        return JSON.parseObject(
                httpClientServiceTemplate.doPostJson("egressgateway",
                        outSourceParamConf.getApi() + API_POST_REPAY_RECORD,
                        JSON.toJSONString(req),
                        null,
                        HttpMediaTypeConstant.MEDIA_TYPE_JSON),
                RepayRecordResp.class
        );
    }


    /**
     * 质检录音上传完成通知
     */
    public void audioFinishedNotify(AudioFinishedNotifyReq notifyReq) {
        OutSourceParamConf outSourceParamConf = configs.getOutSourceParamConfMap().get("woyang_ai");
        httpClientServiceTemplate.doPostJson("egressgateway",
                outSourceParamConf.getApiV2() + API_POST_AUDIO_FINISHED_NOTIFY,
                JSON.toJSONString(notifyReq),
                null,
                HttpMediaTypeConstant.MEDIA_TYPE_JSON);
    }
}
