package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.configuration.SwitchConfigs;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.MergeWechatDetailBo;
import cn.caijiajia.collectioncore.domain.bo.XunHuanMergeResultMsg;
import cn.caijiajia.collectioncore.domain.enums.cycle.QualityDataTypeEnum;
import cn.caijiajia.collectioncore.domain.enums.cycle.WechatMsgTypeEnum;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.WechatChatRecordDetailMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.*;
import cn.caijiajia.collectioncore.producer.XunHuanMergeProducer;
import cn.caijiajia.collectioncore.service.cycle.PushQualityOrderService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.InputStream;
import java.util.*;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/08
 */
@Slf4j
@Repository
public class WechatChatRecordDetailBORepository {

    public static final String DEFAULT_CONTENT_TYPE = "text";

    @Value("${collection.oss.aochuang.bucketName}")
    private String aochuangBucketName;

    @Value("${collection.oss.bucketName}")
    private String bucketName;

    @Value("${aochuang.oss.domain}")
    private String aochuangOssDomain;

    @Value("${aochuang.oss.account}")
    private String aochuangOssAccount;

    @Autowired
    private OssService ossService;

    @Autowired
    private WechatChatRecordDetailMapper wechatChatRecordDetailMapper;

    @Autowired
    private WechatChatRecordMainBORepository wechatChatRecordMainBORepository;

    @Autowired
    private XunHuanMergeProducer xunHuanMergeProducer;

    @Autowired
    private Configs configs;

    @Autowired
    private SwitchConfigs switchConfigs;


    public Integer add(WechatChatRecordDetail wechatChatRecordDetail) {
        if (Objects.nonNull(wechatChatRecordDetail)) {
            return wechatChatRecordDetailMapper.save(wechatChatRecordDetail);
        }
        return 0;
    }

    public Integer addAll(List<WechatChatRecordDetail> wechatChatRecordDetails) {
        if (CollectionUtils.isNotEmpty(wechatChatRecordDetails)) {
            wechatChatRecordDetailMapper.setCharsetToUtf8mb4();
            return wechatChatRecordDetailMapper.saveAll(wechatChatRecordDetails);
        }
        return 0;
    }

    public List<WechatChatRecordDetail> loadBySessionId(String sessionId) {
        Condition<WechatChatRecordDetail> condition = new Condition<>(WechatChatRecordDetail.class);
        condition.and().andEqual(WechatChatRecordDetail::getWechatSessionId, sessionId);
        return wechatChatRecordDetailMapper.findAllByCondition(condition);
    }

    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public boolean addWechatInfo(WechatChatRecordMain wechatChatRecordMain, List<MergeWechatDetailBo> mergeWechatDetailBos) {
        if (wechatChatRecordMain == null || CollectionUtils.isEmpty(mergeWechatDetailBos)) {
            log.error("param is null,wechatChatRecordMain[{}],mergeWechatDetailBos size[{}]", wechatChatRecordMain, CollectionUtils.isEmpty(mergeWechatDetailBos) ? 0 : mergeWechatDetailBos.size());
            return Boolean.FALSE;
        }
        WechatChatRecordMain sameData = wechatChatRecordMainBORepository.loadByCondition(wechatChatRecordMain);
        if (sameData != null) {
            log.error("wechatChatRecordMain is already exist [{}]", JSON.toJSONString(sameData));
            return Boolean.TRUE;
        }
        List<WechatChatRecordDetail> wechatChatRecordDetails = buildDetails(wechatChatRecordMain, mergeWechatDetailBos);
        if (CollectionUtils.isNotEmpty(wechatChatRecordDetails)) {
            Integer addWechatChatRecordDetailResult = addAll(wechatChatRecordDetails);
            if (addWechatChatRecordDetailResult.equals(wechatChatRecordDetails.size())) {
                return Boolean.TRUE;
            } else {
                log.error("addWechatChatRecordDetail fail,wechatSessionId[{}],success num:[{}]", wechatChatRecordMain.getId(), wechatChatRecordDetails.size());
                throw new CjjClientException(ErrorResponseConstant.INSERT_SMS_OR_WECHAT_DETAIL_ERROR_CODE, ErrorResponseConstant.INSERT_SMS_OR_WECHAT_DETAIL_ERROR_MSG);
            }
        } else {
            log.error("wechat detail is null or has upload fail data,wechatSessionId[{}]", wechatChatRecordMain.getId());
            throw new CjjClientException(ErrorResponseConstant.INSERT_SMS_OR_WECHAT_DETAIL_ERROR_CODE, ErrorResponseConstant.INSERT_SMS_OR_WECHAT_DETAIL_ERROR_MSG);
        }
    }

    public void sendTextMq(WechatChatRecordMain wechatChatRecordMain) {
        if (Boolean.TRUE.equals(switchConfigs.getMerseWeChatSwitch())) {
            XunHuanMergeResultMsg xunHuanMergeResultMsg = XunHuanMergeResultMsg.builder()
                    .textId(wechatChatRecordMain.getId())
                    .textType(QualityDataTypeEnum.WECHAT_TYPE.getCode())
                    .uid(StringUtils.isEmpty(wechatChatRecordMain.getUid()) ? PushQualityOrderService.UNKNOWN_999 : wechatChatRecordMain.getUid())
                    .staffId(wechatChatRecordMain.getStaffId())
                    .textDate(DateUtil.convertDateToStr(wechatChatRecordMain.getBeginTime(), DateUtil.DATE_FORMAT))
                    .build();
            xunHuanMergeProducer.sendMergeSmsOrWechatResultEvent(xunHuanMergeResultMsg);
        }
    }

    private List<WechatChatRecordDetail> buildDetails(WechatChatRecordMain wechatChatRecordMain, List<MergeWechatDetailBo> mergeWechatDetailBos) {
        Integer addWechatChatRecordMainResult = wechatChatRecordMainBORepository.add(wechatChatRecordMain);
        if (addWechatChatRecordMainResult.equals(1)) {
            return addDetails(wechatChatRecordMain, mergeWechatDetailBos);
        } else {
            log.error("add wechatChatRecordMain error,body[{}]", JSON.toJSONString(wechatChatRecordMain));
            return new ArrayList<>();
        }
    }

    private List<WechatChatRecordDetail> addDetails(WechatChatRecordMain wechatChatRecordMain, List<MergeWechatDetailBo> mergeWechatDetailBos) {
        List<WechatChatRecordDetail> wechatChatRecordDetails = new ArrayList<>();
        for (MergeWechatDetailBo mergeWechatDetailBo : mergeWechatDetailBos) {
            WechatChatRecordDetail wechatChatRecordDetail = WechatChatRecordDetail.builder()
                    .wechatSessionId(wechatChatRecordMain.getId())
                    .role(mergeWechatDetailBo.getRole())
                    .sendTime(mergeWechatDetailBo.getSendTime())
                    .contentType(WechatMsgTypeEnum.getEnum(mergeWechatDetailBo.getMsgType()) == null ? WechatChatRecordDetailBORepository.DEFAULT_CONTENT_TYPE : WechatMsgTypeEnum.getEnum(mergeWechatDetailBo.getMsgType()).getClassify())
                    .subContentType(mergeWechatDetailBo.getSubContentType())
                    .isRecalled(mergeWechatDetailBo.getIsRecalled())
                    .externalId(mergeWechatDetailBo.getExternalId())
                    .content(getContent(mergeWechatDetailBo.getContent(), mergeWechatDetailBo.getMsgType()))
                    .build();

            wechatChatRecordDetails.add(wechatChatRecordDetail);
        }
        return wechatChatRecordDetails;
    }

    /**
     * 根据消息类型获取内容
     * 此方法旨在处理不同类型的消息内容，特别是那些需要从特定URL下载的文件或图像
     * 它根据消息类型决定是否需要下载内容，以及如何处理和上传这些内容
     *
     * @param originalContent 原始消息内容，可能是一个JSON字符串或其他类型的字符串
     * @param msgType 消息类型，用于确定消息的处理方式
     * @return 处理后的消息内容或文件的URL，具体取决于消息类型和处理结果
     */
    public String getContent(String originalContent,Integer msgType) {
        // 检查消息类型是否需要下载文件或图像
        WechatMsgTypeEnum needDownloadEnum = WechatMsgTypeEnum.isNeedDownload(msgType);

        if (needDownloadEnum != null) {
            String recordFileUrl = "";
            try {
                // 根据不同的消息类型，解析原始内容以获取文件或图像的URL
                if (needDownloadEnum.getCode().equals(43)) {
                    JSONObject result = JSON.parseObject(originalContent, JSONObject.class);
                    recordFileUrl = result == null ? "" : result.getString("previewImage");
                } else if (needDownloadEnum.getCode().equals(34)) {
                    JSONObject result = JSON.parseObject(originalContent, JSONObject.class);
                    recordFileUrl = result == null ? "" : result.getString("url");
                }else if (needDownloadEnum.getCode() == 47) {
                    recordFileUrl = originalContent;
                    String fileName = StringUtils.substringAfterLast(recordFileUrl, "/");
                    // 处理文件名中的特殊字符
                    if (fileName.contains("#")) {
                        recordFileUrl=StringUtils.substringBeforeLast(recordFileUrl,"#");
                    }
                } else {
                    recordFileUrl = originalContent;
                }
            } catch (JSONException e) {
                // 日志记录不符合预期格式的内容
                log.error("content is no specification[{}]", originalContent, e);
                recordFileUrl = originalContent;
            }
            // 下载文件
            File downloadFile = getRecordFile(recordFileUrl);
            // 构建文件夹名称，用于存储下载的文件
            String folderName = needDownloadEnum.getFolderName() + DateUtils.convert2Str(new Date(), DateUtils.YMD);
            // 上传文件并返回相应的URL
            return uploadRecordFile(folderName, downloadFile) ? configs.getWorkphoneOssPrefix() + folderName + "/" + downloadFile.getName() : "";
        } else {
            // 如果消息类型不需要下载文件，则直接返回原始内容
            return originalContent;
        }
    }

    /**
     * 获取录音文件
     *
     * @param recordFileUrl
     * @return
     */
    public File getRecordFile(String recordFileUrl) {
        String ossUrl = StringUtils.substringAfterLast(recordFileUrl, aochuangOssDomain);
        String fileName = StringUtils.substringAfterLast(ossUrl, "/");
        AliyunVaultContext.setAccount(aochuangOssAccount);
        File file = new File(fileName);
        try (InputStream inputStream = ossService.downloadFile(aochuangBucketName, ossUrl)) {
            FileUtils.copyToFile(inputStream, file);
        } catch (Exception e) {
            log.error("download wechat content error,bucketName:{},url:{},", aochuangBucketName, ossUrl, e);
        } finally {
            AliyunVaultContext.removeAccount();
        }
        return file;
    }


    /**
     * 上传录音文件
     *
     * @param folderName
     * @param file
     * @return
     */
    public boolean uploadRecordFile(String folderName, File file) {
        boolean result = false;
        try {
            result = ossService.uploadFile(bucketName, folderName, file);
        } catch (Exception e) {
            log.error("upload wechat content fail,path:{},fileName:{}", folderName, file.getName(), e);
        }
        return result;
    }
}
