package cn.caijiajia.collection.service;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collection.bo.FirstDownloadELawyerLetterBo;
import cn.caijiajia.collection.common.constant.ErrorResponseConstants;
import cn.caijiajia.collection.common.constant.RabbitMqConstants;
import cn.caijiajia.collection.common.req.SendELayerLetterReq;
import cn.caijiajia.collection.common.resp.ELawyerLetterResp;
import cn.caijiajia.collection.common.resp.ELawyerLetterVo;
import cn.caijiajia.collection.common.utils.DesensitizedUtils;
import cn.caijiajia.collection.configuration.Configs;
import cn.caijiajia.collection.configuration.SwitchConfigs;
import cn.caijiajia.collection.domain.ElectronicLawyerLetterLog;
import cn.caijiajia.collection.domain.ElectronicLawyerLetterLogExample;
import cn.caijiajia.collection.feign.UrlFeignclient;
import cn.caijiajia.collection.mapper.ElectronicLawyerLetterLogMapper;
import cn.caijiajia.collection.producer.ApiLogProducer;
import cn.caijiajia.collection.producer.PlatformNoticeProducer;
import cn.caijiajia.collection.util.DateUtils;
import cn.caijiajia.esign.common.bo.CreateSnapshotReq;
import cn.caijiajia.esign.common.bo.CreateSnapshotResp;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.urlconverter.common.req.UrlReq;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
/**
 * @author xiongzixuan.
 * @date 2021/3/10.
 */
@Service
@Slf4j
public class ELawyerLetterService {

    @Resource
    private ElectronicLawyerLetterLogMapper electronicLawyerLetterLogMapper;

    @Resource
    private EsignFeignDelegator esignFeignDelegator;

    @Resource
    private PersonService personService;

    @Autowired
    private ApiLogProducer apiLogProducer;

    @Resource
    private UrlFeignclient urlFeignclient;

    @Autowired
    private OssService ossService;

    @Value("${apigateway.domain}")
    private String apiGatewayDomain;

    @Value("${oss.contract.bucket}")
    private String bucketName;

    @Value("${mokagateway.domain}")
    private String mokaGatewayDomain;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigs switchConfigs;

    @Autowired
    private EventProducer eventProducer;

    @Autowired
    private PlatformNoticeProducer platformNoticeProducer;

    /**
     * 发送电子律师函
     * @param sendELayerLetterReq
     * @return
     */
    public String sendELawyerLetter(SendELayerLetterReq sendELayerLetterReq) {
        // 获取用户信息
        UserApplyInfoResp userInfo = getUserInfo(sendELayerLetterReq.getUid());
        String userName = userInfo.getName();
        String idNo = userInfo.getIdentificationNo();

        // 构建日志对象
        ElectronicLawyerLetterLog lawyerLetterLog = buildLawyerLetterLog(sendELayerLetterReq);
        String lawyerLetterSerial=lawyerLetterLog.getLawyerLetterSerial();
        // 生成电子律师函
        String innerUrl = retryCreateLawyerLetter(sendELayerLetterReq.getUid(),userName, lawyerLetterSerial, sendELayerLetterReq.getLawyerLetterCode(),idNo);
        lawyerLetterLog.setInnerDownloadUrl(innerUrl);
        // 请求短链服务生成短链
        UrlReq urlReq = new UrlReq();
        urlReq.setRecycleTime(configs.getShortUrlRecycleTime());
        urlReq.setUrl(apiGatewayDomain+"/collection/electronic/lawyerLetter/download?serial="+lawyerLetterSerial);
        String shortUrl = urlFeignclient.convertTinyurl(urlReq);
        lawyerLetterLog.setShortUrl(shortUrl);
        // 发送消息
        String msgSerial = UUID.randomUUID().toString();
        //当等于0或者等于2时候 执行短信消息
        if(switchConfigs.getCreateLawyerLetterSendMsgSwitch()==0||switchConfigs.getCreateLawyerLetterSendMsgSwitch()==2){
            Map<String, Object> msg = Maps.newHashMap();
            msg.put("uid",sendELayerLetterReq.getUid());
            msg.put("userName",userName);
            msg.put("trigger","collection.trigger.electronic.lawyerLetter");
            msg.put("shortUrl",shortUrl);
            msg.put("msgSerial",msgSerial);
            msg.put("lawyerLetterSerial",lawyerLetterSerial);
            apiLogProducer.sendLawyerLetterMsg(msg);
        }
        //当等于1或者等于2的时候 执行事件
        if(switchConfigs.getCreateLawyerLetterSendMsgSwitch()==1||switchConfigs.getCreateLawyerLetterSendMsgSwitch()==2){
            Map<String,Object> msg = Maps.newHashMap();
            msg.put("uid",sendELayerLetterReq.getUid());
            msg.put("reqSerial",sendELayerLetterReq.getReqSerial());
            msg.put("lawyerLetterSerial",lawyerLetterSerial);
            log.info("电子律师事件code:{},信息:{}",configs.getLawyerLetterEventCode(), JSON.toJSONString(msg));
            eventProducer.send(configs.getLawyerLetterEventCode(),(new Date()).getTime(),sendELayerLetterReq.getUid(),msg);
        }

        lawyerLetterLog.setSendMsgSerial(msgSerial);
        lawyerLetterLog.setSendMsgTime(new Date());
        // 日志落表
        electronicLawyerLetterLogMapper.insertSelective(lawyerLetterLog);
        return lawyerLetterSerial;
    }


    /**
     * 查询用户的电子律师函
     * @param uid
     * @param pageNum
     * @param pageSize
     * @return
     */
    public ELawyerLetterResp listELawyerLetter(String uid, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum,pageSize);
        ElectronicLawyerLetterLogExample example = new ElectronicLawyerLetterLogExample();
        example.createCriteria().andUidEqualTo(uid);
        example.setOrderByClause("`send_msg_time` desc");
        List<ElectronicLawyerLetterLog> lawyerLetterLogs = electronicLawyerLetterLogMapper.selectByExample(example);
        List<ELawyerLetterVo> eLawyerLetterVos = lawyerLetterLogs.stream()
                .map(e -> ELawyerLetterVo.builder()
                        .lawyerLetterSerial(e.getLawyerLetterSerial())
                        .lawyerLetterDownloadUrl(mokaGatewayDomain+"/collection/electronic/lawyerLetter/inner/download?serial="+e.getLawyerLetterSerial())
                        .sendMsgTime(e.getSendMsgTime())
                        .openLawyerLetterFirstTime(e.getFirstTime())
                        .build())
                .collect(Collectors.toList());
        PageInfo<ElectronicLawyerLetterLog> pageInfo = new PageInfo<>(lawyerLetterLogs);
        return ELawyerLetterResp.builder().total(pageInfo.getTotal()).data(eLawyerLetterVos).build();
    }


    /**
     * 下载电子律师函
     * @param lawyerLetterSerial 电子律函流水号
     * @param response HttpServletResponse
     */
    public void downLoadELawyerLetter(String lawyerLetterSerial, HttpServletResponse response) {
        // 记录第一次打开时间
        ElectronicLawyerLetterLogExample example = new ElectronicLawyerLetterLogExample();
        example.createCriteria().andLawyerLetterSerialEqualTo(lawyerLetterSerial);
        List<ElectronicLawyerLetterLog> logs = electronicLawyerLetterLogMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(logs)){
            return;
        }
        ElectronicLawyerLetterLog log = logs.get(0);
        Date now = new Date();
        if(log.getFirstTime()==null){
            ElectronicLawyerLetterLog updateLog = new ElectronicLawyerLetterLog();
            updateLog.setFirstTime(now);
            updateLog.setId(log.getId());
            electronicLawyerLetterLogMapper.updateByPrimaryKeySelective(updateLog);

            //发送短信
            FirstDownloadELawyerLetterBo bo = FirstDownloadELawyerLetterBo.builder()
                    .serial(lawyerLetterSerial)
                    .uid(log.getUid())
                    .downloadTime(now)
                    .sendTime(log.getSendMsgTime()).build();
            platformNoticeProducer.sendMsg(RabbitMqConstants.EXCHANGE_FIRST_DOWNLOAD_ELAWYER_LETTER ,bo);
        }

        // 下载
        downLoad(log.getInnerDownloadUrl(),response);
    }

    /**
     * 内部下载
     * @param serial
     * @param response
     */
    public void innerDownLoadELawyerLetter(String serial, HttpServletResponse response) {
        ElectronicLawyerLetterLogExample example = new ElectronicLawyerLetterLogExample();
        example.createCriteria().andLawyerLetterSerialEqualTo(serial);
        List<ElectronicLawyerLetterLog> logs = electronicLawyerLetterLogMapper.selectByExample(example);
        if(CollectionUtils.isEmpty(logs)){
            return;
        }
        ElectronicLawyerLetterLog log = logs.get(0);
        downLoad(log.getInnerDownloadUrl(),response);
    }


    /**
     * 下载pdf
     * @param path
     * @param response
     */
    private void downLoad(String path,HttpServletResponse response)  {
        InputStream inputStream = ossService.downloadFile(bucketName, path);
        try (OutputStream out = response.getOutputStream()){
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"eLawyerLetter.pdf\"");
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            log.warn("download eLawyerLetter pdf error ,", e);
            throw new CjjServerException(ErrorResponseConstants.LAWYER_LETTER_DOWNLOAD_FAIL_CODE,ErrorResponseConstants.LAWYER_LETTER_DOWNLOAD_FAIL_MSG);
        } finally {
            if(inputStream!=null){
                try {
                    inputStream.close();
                } catch (IOException e) {
                }
            }
        }

    }


    /**
     * 获取用户信息
     * @param uid
     * @return
     */
    private UserApplyInfoResp getUserInfo(String uid){
        UserApplyInfoReq userApplyInfoReq = UserApplyInfoReq.builder().uid(uid).build();
        List<UserApplyInfoResp> userApplyInfo = null;
        try {
            userApplyInfo = personService.getUserApplyInfo(userApplyInfoReq);
        } catch (Exception e) {
            log.warn("invoke personas error,e:{}",e);
        }
        if(userApplyInfo==null || CollectionUtils.isEmpty(userApplyInfo)){
            throw new CjjServerException(ErrorResponseConstants.LAWYER_LETTER_CREATE_FAIL_CODE,ErrorResponseConstants.LAWYER_LETTER_CREATE_FAIL_MSG);
        }
        return userApplyInfo.get(0);
    }

    /**
     * 重试创建电子律师函
     * @param uid
     * @param userName
     * @param bizSerial
     * @param templateCode
     * @param idNo
     * @return 流水号
     */
    private String retryCreateLawyerLetter(String uid,String userName,String bizSerial,String templateCode,String idNo){
        int retryCount = 0;
        int maxRetries = configs.getCreateLawyerLetterRetryNum();
        while (retryCount<maxRetries){
            try {
                int sleepTime = 1000*retryCount;
                if(sleepTime>0){
                    try{
                        Thread.sleep(sleepTime);
                    }catch (InterruptedException e){
                        log.warn("retryCreateLawyerLetter sleep",e);
                    }
                }
                return createLawyerLetter(uid,userName,bizSerial,templateCode,idNo);
            }catch (Exception e){
                retryCount++;
                if (retryCount >= maxRetries) {
                    throw e; // 达到最大重试次数后抛出异常
                }
                log.info("重试第 " + retryCount + " 次");
            }
        }
        throw new CjjServerException(ErrorResponseConstants.LAWYER_LETTER_CREATE_FAIL_CODE,ErrorResponseConstants.LAWYER_LETTER_CREATE_FAIL_MSG);
    }


    /**
     * 生成电子律师函
     * @param uid
     * @param userName
     * @param bizSerial
     * @param templateCode
     * @return
     */
    private String createLawyerLetter(String uid,String userName,String bizSerial,String templateCode,String idNo){
        Map<String, String> params = Maps.newHashMap();
        params.put("userName",userName);
        params.put("userIdNoDst", DesensitizedUtils.desensitize(idNo,0,2,'X'));
        params.put("signDay", DateUtils.convert2Str(new Date(),"yyyy-MM-dd"));
        // 调用协议系统生成电子律师函
        CreateSnapshotReq req = CreateSnapshotReq.builder()
                .bizSerial(bizSerial)
                .borrowerUid(uid)
                .repair("true")
                .param(params)
                .templateCode(templateCode)
                .build();
        CreateSnapshotResp snapshot=null;
        try {
            snapshot = esignFeignDelegator.createSnapshot(req);
        } catch (Exception e) {
            log.warn("invoke esign create lawyer error,e:{}",e);
        }
        if(snapshot==null || snapshot.getResCode()!=200){
            throw new CjjServerException(ErrorResponseConstants.LAWYER_LETTER_CREATE_FAIL_CODE,ErrorResponseConstants.LAWYER_LETTER_CREATE_FAIL_MSG);
        }
        return snapshot.getContractPath();
    }


    /**
     * 构建日志对象
     * @param sendELayerLetterReq
     * @return
     */
    private ElectronicLawyerLetterLog buildLawyerLetterLog(SendELayerLetterReq sendELayerLetterReq){
        ElectronicLawyerLetterLog lawyerLetterLog = new ElectronicLawyerLetterLog();
        lawyerLetterLog.setReqSerial(sendELayerLetterReq.getReqSerial());
        lawyerLetterLog.setLawyerLetterSerial(UUID.randomUUID().toString());
        lawyerLetterLog.setLawyerLetterCode(sendELayerLetterReq.getLawyerLetterCode());
        lawyerLetterLog.setUid(sendELayerLetterReq.getUid());
        lawyerLetterLog.setOperator(sendELayerLetterReq.getOperator());
        lawyerLetterLog.setCreatedBy(sendELayerLetterReq.getOperator());
        lawyerLetterLog.setUpdatedBy(sendELayerLetterReq.getOperator());
        lawyerLetterLog.setCreatedAt(new Date());
        lawyerLetterLog.setUpdatedAt(new Date());
        return lawyerLetterLog;
    }


}
