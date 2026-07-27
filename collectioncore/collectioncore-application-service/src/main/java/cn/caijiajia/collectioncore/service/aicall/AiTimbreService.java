package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.cloud.service.oss.api.model.PartETag;
import cn.caijiajia.collectioncore.common.req.AiTimbreAudioNameInfo;
import cn.caijiajia.collectioncore.common.req.AiTimbreTrainAudioUploadReq;
import cn.caijiajia.collectioncore.common.req.AiTimbreUploadPartDetail;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiTimbreInfoCreateReq;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiTimbreTrialListeningReq;
import cn.caijiajia.collectioncore.common.resp.AiCallTaskPushResp;
import cn.caijiajia.collectioncore.common.resp.AiTimbreTaskPageQueryResp;
import cn.caijiajia.collectioncore.common.resp.AiTimbreTrainAudioUploadResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiTimbreConfigsResp;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.TimbreSimpleVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aicall.AiTimbreInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreAudioInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreCacheInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiTimbreTrainAudio;
import cn.caijiajia.collectioncore.repository.AiTimbreRepository;
import cn.caijiajia.collectioncore.util.*;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.voiceadapter.feignclient.VoiceAdapterFeignClient;
import cn.caijiajia.voiceadapter.feignclient.dto.TTSSynthesizeRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.client.config.RequestConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 文件名：AiTimbreService
 * 创建日期：2025/1/13
 * 作者：wangtianqi
 */
@Slf4j
@Service
public class AiTimbreService {

    private static final String OSS_FOLDER_NAME = "ai_timbre_train_audio";


    @Value("${collection.oss.bucketName}")
    private String bucketName;

    @Autowired
    private OssService ossService;

    @Autowired
    private AiTimbreRepository aiTimbreRepository;

    @Autowired
    private Configs configs;

    @Resource(name = "collectioncore")
    private RedisClient redisClient;

    @Autowired
    private AiTimbreInfoMapper aiTimbreInfoMapper;

    @Autowired
    private VoiceAdapterFeignClient voiceAdapterFeignClient;

    private static final String UPLOAD_PART_LIST_KEY = "collectioncore:part:upload:list:";

    private static final String UPLOAD_START = "start";
    private static final String UPLOAD_LOAD = "load";


    /**
     * 管理员查询AI音色任务列表
     *
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param timbreName 音色名称
     * @param timbreKey 音色关键词
     * @param type 音色类型
     * @return 返回AI音色任务的分页信息
     */
    public PageBean<AiTimbreTaskPageQueryResp> manageQueryAiTimbreTaskList(int pageNum, int pageSize, String timbreName, String timbreKey, String type,String platform) {
        // 创建一个列表，用于存储音色的在线状态
        List<Integer> statusList = Lists.newArrayList(AiTimbreInfo.STATUS_ONLINE);

        // 调用仓库方法，按页查询AI音色任务（platform 下沉至 SQL 过滤，确保分页 total 正确）
        PageInfo<AiTimbreInfo> pageInfo = aiTimbreRepository.queryAiTimbreTaskByPage(pageNum, pageSize, timbreName, timbreKey, type, statusList, platform);

        // 创建一个映射，用于存储音色训练音频的列表
        Map<Long, List<AiTimbreTrainAudio>> aiTimbreTrainAudioMap = Maps.newHashMap();

        // 如果查询结果的列表不为空，则进一步处理
        if(CollectionUtils.isNotEmpty(pageInfo.getList())) {
            // 提取查询结果中所有音色的ID
            List<Long> timbreIds = pageInfo.getList().stream().map(AiTimbreInfo::getId).collect(Collectors.toList());

            // 根据音色ID查询相关的训练音频
            List<AiTimbreTrainAudio> aiTimbreTrainAudios = aiTimbreRepository.queryAiTimbreTrainAudioByTimbreId(timbreIds);

            // 如果查询到的训练音频不为空，则将其按音色ID分组
            if (CollectionUtils.isNotEmpty(aiTimbreTrainAudios)) {
                aiTimbreTrainAudioMap = aiTimbreTrainAudios.stream().collect(Collectors.groupingBy(AiTimbreTrainAudio::getTimbreId));
            }
        }

        // 转换分页信息并结合音色训练音频映射返回
        return convertPageInfo(pageInfo, aiTimbreTrainAudioMap);
    }


    /**
     * 根据页面查询AI音色训练任务
     *
     * @param pageNum 页面编号
     * @param pageSize 页面大小
     * @param timbreName 音色名称
     * @param timbreKey 音色关键字
     * @param statusList 状态列表，用于过滤查询结果
     * @return 返回一个PageBean对象，包含查询到的AI音色任务页面查询响应
     */
    public PageBean<AiTimbreTaskPageQueryResp> queryAiTimbreTrainTaskByPage(int pageNum, int pageSize, String timbreName, String timbreKey, List<Integer> statusList) {
        if(CollectionUtils.isEmpty(statusList)) {
            statusList = Lists.newArrayList(AiTimbreInfo.STATUS_ONLINE, AiTimbreInfo.STATUS_OFFLINE,
                    AiTimbreInfo.STATUS_TRAINING, AiTimbreInfo.STATUS_CREATED);
        }
        PageInfo<AiTimbreInfo> pageInfo = aiTimbreRepository.queryAiTimbreTaskByPage(pageNum, pageSize, timbreName, timbreKey, AiTimbreInfo.TYPE_SHUHE, statusList,null);
        Map<Long, List<AiTimbreTrainAudio>> aiTimbreTrainAudioMap = Maps.newHashMap();
        if(CollectionUtils.isNotEmpty(pageInfo.getList())) {
            List<Long> timbreIds = pageInfo.getList().stream().map(AiTimbreInfo::getId).collect(Collectors.toList());
            List<AiTimbreTrainAudio> aiTimbreTrainAudios = aiTimbreRepository.queryAiTimbreTrainAudioByTimbreId(timbreIds);
            if (CollectionUtils.isNotEmpty(aiTimbreTrainAudios)) {
                aiTimbreTrainAudioMap = aiTimbreTrainAudios.stream().collect(Collectors.groupingBy(AiTimbreTrainAudio::getTimbreId));
            }
        }
        return convertPageInfo(pageInfo, aiTimbreTrainAudioMap);
    }


    /**
     * 将分页信息转换为页面查询结果对象
     * 此方法主要用于将包含音色信息的PageInfo对象转换为AiTimbreTaskPageQueryResp类型的PageBean对象
     * 它还处理音色训练音频的映射，以便将相关音频名称列表添加到每个音色任务查询响应中
     *
     * @param pageInfo 音色信息的分页结果，包含多条音色信息记录
     * @param aiTimbreTrainAudioMap 音色训练音频映射，键为音色ID，值为该音色相关的训练音频列表
     * @return 包含转换后音色任务查询响应对象的PageBean对象
     */
    private PageBean<AiTimbreTaskPageQueryResp> convertPageInfo(PageInfo<AiTimbreInfo> pageInfo, Map<Long, List<AiTimbreTrainAudio>> aiTimbreTrainAudioMap) {
        PageBean<AiTimbreTaskPageQueryResp> pageBean = new PageBean<>();
        pageBean.setTotal(pageInfo.getTotal());
        List<AiTimbreTaskPageQueryResp> aiTimbreTaskPageQueryResps = Lists.newArrayList();
        if(CollectionUtils.isNotEmpty(pageInfo.getList())) {
            pageInfo.getList().forEach(aiTimbreInfo -> {
                AiTimbreTaskPageQueryResp aiTimbreTaskPageQueryResp = AiTimbreTaskPageQueryResp.builder()
                        .timbreId(aiTimbreInfo.getId())
                        .timbreKey(aiTimbreInfo.getTimbreKey())
                        .timbreName(aiTimbreInfo.getTimbreName())
                        .type(aiTimbreInfo.getType())
                        .timbreInfo(aiTimbreInfo.getTimbreInfo())
                        .timbreMode(aiTimbreInfo.getTimbreMode())
                        .platform(aiTimbreInfo.getPlatform())
                        .createdAt(DateUtil.convertDateToStr(aiTimbreInfo.getCreatedAt()))
                        .updatedAt(DateUtil.convertDateToStr(aiTimbreInfo.getUpdatedAt()))
                        .creatorName(aiTimbreInfo.getCreatorName())
                        .status(aiTimbreInfo.getStatus())
                        .build();
                if(aiTimbreTrainAudioMap.containsKey(aiTimbreInfo.getId())) {
                    aiTimbreTaskPageQueryResp.setAudioNameList(aiTimbreTrainAudioMap.get(aiTimbreInfo.getId()).stream().map(AiTimbreTrainAudio::getAudioName).collect(Collectors.toList()));
                }
                Map<String,String> robotTtsLanguage = configs.getRobotTtsLanguage();
                String language = robotTtsLanguage.get(aiTimbreInfo.getTimbreMode());
                aiTimbreTaskPageQueryResp.setLanguage(language);
                aiTimbreTaskPageQueryResps.add(aiTimbreTaskPageQueryResp);
            });
        }
        pageBean.setList(aiTimbreTaskPageQueryResps);
        return pageBean;
    }


    /**
     * 添加AI音色训练任务
     *
     * @param timbreName 音色名称，用于标识特定的音色
     * @param timbreInfo 音色信息，提供关于音色的详细描述
     * @param files 用户上传的文件列表，用于音色训练
     */
    public void addAiTimbreTrainTask(String timbreName, String timbreInfo, List<AiTimbreAudioNameInfo> files) {
        // 创建一个map，用于存储文件名和对应的存储路径
        Map<String, String> filePathMap = Maps.newHashMap();
        // 遍历用户上传的文件列表
        for (AiTimbreAudioNameInfo nameInfo : files) {
            filePathMap.put(nameInfo.getRealName(), OSS_FOLDER_NAME + "/" + nameInfo.getSaveName());
        }
        // 调用AI音色库的添加训练任务方法，传递音色名称、音色信息和文件路径映射
        aiTimbreRepository.addAiTimbreTrainTask(timbreName, timbreInfo, filePathMap);
        log.info("addAiTimbreTrainTask success,timbreName:{},timbreInfo:{},filePathMap:{}", timbreName, timbreInfo, filePathMap);
    }

    /**
     * 修改AI音色任务
     *
     * 此方法用于修改AI音色训练任务的详细信息，包括音色名称、音色信息和相关音频文件
     * 它首先检查任务是否存在以及是否处于可编辑状态，然后处理上传的音频文件（如果有），
     * 最后更新任务信息
     *
     * @param timbreId 音色ID，用于标识特定的音色任务
     * @param timbreName 新的音色名称
     * @param timbreInfo 新的音色信息或描述
     * @param files 包含待上传音频文件的映射，其中键为文件名，值为文件流
     * @param recentAudioNameList 最近使用的音频文件名列表，用于记录用户最近使用的音频
     * @throws CjjServerException 如果任务不存在或任务当前状态不可编辑，将抛出此异常
     */
    public void aiTimbreTaskModify(Long timbreId, String timbreName, String timbreInfo, List<AiTimbreAudioNameInfo> files, List<String> recentAudioNameList) {
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoById(timbreId);
        if(Objects.isNull(aiTimbreInfo)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        if(!Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_CREATED)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务当前状态不可编辑");
        }
        // 创建一个map，用于存储文件名和对应的存储路径
        Map<String, String> filePathMap = Maps.newHashMap();
        // 遍历用户上传的文件列表
        for (AiTimbreAudioNameInfo nameInfo : files) {
            filePathMap.put(nameInfo.getRealName(), OSS_FOLDER_NAME + "/" + nameInfo.getSaveName());
        }
        // 调用AI音色库的添加训练任务方法，传递音色名称、音色信息和文件路径映射
        aiTimbreRepository.updateAiTimbreTrainTask(timbreId, timbreName, timbreInfo, filePathMap, recentAudioNameList);
        log.info("aiTimbreTaskModify success,timbreName:{},timbreInfo:{},filePathMap:{}", timbreName, timbreInfo, filePathMap);

    }

    /**
     * 删除AI音色训练任务
     * @param timbreId 音色ID
     */
    public void deleteAiTimbreTrainTask(Long timbreId) {
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoById(timbreId);
        if(Objects.isNull(aiTimbreInfo)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        if(Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_TRAINING)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "训练中的任务不可以删除");
        }
        aiTimbreRepository.updateTimbreStatus(aiTimbreInfo, AiTimbreInfo.STATUS_DELETED);
        // 删除文件
        List<AiTimbreTrainAudio> aiTimbreTrainAudios = aiTimbreRepository.queryAiTimbreTrainAudioByTimbreId(Lists.newArrayList(timbreId));
        if (CollectionUtils.isNotEmpty(aiTimbreTrainAudios)) {
            aiTimbreTrainAudios.forEach(aiTimbreTrainAudio -> {
                aiTimbreRepository.deleteAiTimbreTrainAudio(aiTimbreTrainAudio);
            });
        }
    }




    /**
     * AI音色训练任务开始训练
     * @param timbreId 音色ID
     */
    public void aiTimbreTrainTaskStartTrain(Long timbreId) {
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoById(timbreId);
        if(Objects.isNull(aiTimbreInfo)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        if(!Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_CREATED)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务状态不是待训练");
        }
        aiTimbreRepository.updateTimbreStatus(aiTimbreInfo, AiTimbreInfo.STATUS_TRAINING);
    }


    /**
     * 完成音色训练任务
     * 当训练任务完成后，使用此方法进行处理，包括验证任务的存在性、状态和音色key的唯一性，并更新音色信息
     *
     * @param timbreId 音色ID，用于查询和验证音色信息
     * @param timbreKey 音色密钥，用于验证唯一性并更新到音色信息中
     * @throws CjjServerException 如果任务不存在、任务状态不是训练中或音色key重复，抛出此异常
     */
    public void aiTimbreTrainTaskFinishTrain(Long timbreId, String timbreKey) {
        // 根据音色ID查询音色信息
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoById(timbreId);
        // 如果音色信息为空，抛出异常，提示任务不存在
        if(Objects.isNull(aiTimbreInfo)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        // 如果音色信息的状态不是训练中，抛出异常，提示任务状态不是训练中
        if(!Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_TRAINING)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务状态不是训练中");
        }
        // 检查音色密钥是否已存在于其他音色信息中
        AiTimbreInfo check = aiTimbreRepository.checkAiTimbreInfoByAudioKey(timbreKey);
        // 如果音色密钥已存在，抛出异常，提示音色key重复
        if(Objects.nonNull(check) && !Objects.equals(check.getId(), aiTimbreInfo.getId())) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "音色KEY已存在，请更改音色KEY后再提交");
        }
        // 更新音色信息的音色密钥和状态为离线
        aiTimbreRepository.updateTimbreKey(aiTimbreInfo, timbreKey, AiTimbreInfo.STATUS_OFFLINE);
    }



    /**
     * AI音色训练任务重新训练
     * @param timbreId 音色ID
     */
    public void aiTimbreTrainTaskReTrain(Long timbreId) {
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoById(timbreId);
        if(Objects.isNull(aiTimbreInfo)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        if(!Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_OFFLINE)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务状态不是训练完成");
        }
        aiTimbreRepository.updateTimbreStatus(aiTimbreInfo, AiTimbreInfo.STATUS_CREATED);
    }




    /**
     * AI音色训练任务上线
     * @param timbreId 音色ID
     */
    public void aiTimbreTrainTaskOnline(Long timbreId) {
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoById(timbreId);
        if(Objects.isNull(aiTimbreInfo)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        if(!Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_OFFLINE)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务状态不是训练完成");
        }
        aiTimbreRepository.updateTimbreStatus(aiTimbreInfo, AiTimbreInfo.STATUS_ONLINE);
    }




    /**
     * AI音色训练音频列表获取
     * 该方法用于根据音色ID获取AI音色训练任务的音频列表
     * 主要用于处理音色训练任务的音频数据获取
     *
     * @param timbreId 音色ID，用于标识特定的音色训练任务
     * @return 返回一个字符串列表，包含音色训练音频的地址
     * @throws CjjServerException 如果音色信息不存在，则抛出系统错误异常
     */
    public List<String> getAiTimbreTrainTaskAudio(Long timbreId) {
        // 根据音色ID查询AI音色信息
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoById(timbreId);
        // 检查音色信息是否存在
        if(Objects.isNull(aiTimbreInfo)) {
            // 如果音色信息不存在，抛出系统错误异常
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        if(Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_ONLINE)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务已上线, 不能下载音频");
        }
        // 获取文件
        // 根据音色ID查询AI音色训练音频信息列表
        List<AiTimbreTrainAudio> aiTimbreTrainAudios = aiTimbreRepository.queryAiTimbreTrainAudioByTimbreId(Lists.newArrayList(timbreId));
        // 提取音频地址并返回
        // 将查询到的音频信息映射为音频地址列表并返回
        return aiTimbreTrainAudios.stream().map(AiTimbreTrainAudio::getAudioAddress).collect(Collectors.toList());
    }



    /**
     * 上传训练音频文件
     *
     * 该方法通过OSS服务实现音频文件的分部分上传和合并处理
     *
     * @param audioUploadReq 包含上传信息的请求对象，包括上传ID、当前部分编号、总部分数、部分大小等
     * @return 返回上传结果对象，包含上传ID和保存名称
     * @throws IOException 如果文件读取过程中发生错误
     */
    public AiTimbreTrainAudioUploadResp uploadTrainAudio(AiTimbreTrainAudioUploadReq audioUploadReq) throws IOException {

        // 生成或保留文件保存名称
        String fileKey = StringUtils.isEmpty(audioUploadReq.getKey()) ? UUID.randomUUID() + ".wav" : audioUploadReq.getKey();
        // 开始上传
        if(UPLOAD_START.equals(audioUploadReq.getStatus())) {
            // 为空的时候是首次上传，初始化缓存信息
            // 获取OSS上传ID
            String uploadId = ossService.initiateMultipartUpload(bucketName, OSS_FOLDER_NAME + "/" + fileKey);
            return AiTimbreTrainAudioUploadResp.builder().uploadId(uploadId).key(fileKey).build();
        }

        // 上传中
        if(UPLOAD_LOAD.equals(audioUploadReq.getStatus())) {
            // 获取当前部分编号、总部分数和部分大小
            Integer currentPartNum = audioUploadReq.getPartNumber();
            Long partSize = audioUploadReq.getPartSize();
            // 上传当前部分文件
            PartETag currPartEtag = ossService.uploadPart(audioUploadReq.getUploadId(), bucketName, OSS_FOLDER_NAME + "/" + fileKey,
                    audioUploadReq.getFile().getInputStream(), currentPartNum, partSize);
            // 如果未完成上传，更新缓存信息currPartEtag
            redisClient.getRedisOps().opsForValue().set(UPLOAD_PART_LIST_KEY + currPartEtag.getETag(), JSON.toJSONString(currPartEtag), 10L, TimeUnit.MINUTES);
            // 返回当前上传信息
            return AiTimbreTrainAudioUploadResp.builder().uploadId(audioUploadReq.getUploadId()).key(fileKey).eTag(currPartEtag.getETag()).build();

        }
        throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "状态异常");
    }


    /**
     * 完成音频文件上传
     *
     * 该方法用于通知服务器音频文件上传已完成，并进行文件合并及缓存清理
     *
     * @param uploadId 文件上传的唯一标识符，用于跟踪和管理文件上传过程
     * @param key 文件在OSS中的唯一标识符，通常用于指定文件路径
     * @param partList 包含已上传部分的ETag列表
     * @return 返回包含上传ID和文件路径的响应对象
     * @throws CjjServerException 如果文件合并失败，抛出此异常
     */
    public AiTimbreTrainAudioUploadResp uploadAudioFileFinish(String uploadId, String key, List<AiTimbreUploadPartDetail> partList) {
        // 获取已上传部分的ETag列表
        List<String> partListKeys = Lists.newArrayList();
        List<PartETag> partTags = Lists.newArrayList();
        for (AiTimbreUploadPartDetail partDetail : partList) {
            String partListKey = UPLOAD_PART_LIST_KEY + partDetail.getETag();
            String partListStr = redisClient.getRedisOps().opsForValue().get(partListKey);
            partListKeys.add(partListKey);
            partTags.add(JSON.parseObject(partListStr, PartETag.class));
        }
        // 执行文件合并
        if (ossService.completeMultipartUpload(bucketName, OSS_FOLDER_NAME + "/" + key, uploadId, partTags)) {
            // 清理缓存
            for (String partListKey : partListKeys) {
                redisClient.delete(partListKey);
            }
            // 返回文件路径
            return AiTimbreTrainAudioUploadResp.builder().uploadId(uploadId).value(key).build();
        } else {
            log.error("文件合并失败");
            // 如果合并失败，抛出异常
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "文件上传失败");
        }
    }





    /**
     * 删除音频文件
     *
     * 通过调用OSS服务的delete方法来删除指定的音频文件
     * 此方法不处理文件是否存在的问题，调用前应确保文件存在
     *
     * @param fileName 需要删除的音频文件名不为空
     */
    public void deleteAudioFile(String fileName) {
        // 只有没有在库里被绑定的才能删除
        AiTimbreTrainAudio audio = aiTimbreRepository.checkAiTimbreTrainAudio(fileName);
        if(Objects.nonNull(audio)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "文件正在使用中，不能删除");
        }
        String operatorId = ParameterThreadLocal.getUid();
        log.info("删除音频文件：{}, 操作人：{}", fileName, operatorId);
        // 删除文件
        ossService.delete(bucketName, OSS_FOLDER_NAME+'/'+fileName);
    }



    /**
     * 根据音色ID和文件路径下载音频文件
     *
     * @param timbreId 音色ID，用于标识特定的音色
     * @param filePath 音频文件的路径，用于定位存储在OSS中的文件
     * @return 返回一个包含音频信息和输入流的对象
     * @throws CjjServerException 如果音色或音频文件不存在，则抛出此异常
     */
    public AiTimbreAudioInfo downloadAudioFile(Long timbreId, String filePath) {
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoById(timbreId);
        if(Objects.isNull(aiTimbreInfo)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        AiTimbreTrainAudio aiTimbreTrainAudio = aiTimbreRepository.queryAiTimbreTrainAudioByTimbreIdAndFilePath(timbreId, filePath);
        if (Objects.isNull(aiTimbreTrainAudio)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "音频文件不存在");
        }
        InputStream inputStream = null;
        try {
            inputStream = ossService.downloadFile(bucketName, filePath.split("/")[0], filePath.split("/")[1]);
        } catch (Exception e) {
            log.error("download file fail,fileName:{}", filePath, e);
        }
        if(Objects.isNull(inputStream)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "音频文件不存在");
        }
        return new AiTimbreAudioInfo(aiTimbreTrainAudio.getAudioName(), inputStream);
    }

    /**
     * 预览音色方法
     * 该方法用于通过WebSocket连接预览特定音色的合成语音
     *
     * @param text 要合成语音的文本
     * @param timbreKey 音色的键值，用于指定希望合成的音色
     * @param speed 语音的速度，可选参数，如果非空将被包含在配置中
     * @param volume 语音的音量，可选参数，如果非空将被包含在配置中
     * @return 返回合成语音的字节流，通常以PCM格式编码
     */
    public byte[] previewTimbre(String text, String timbreKey, Integer speed, Integer volume) {
        // 根据音色ID查询AI音色信息
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.checkAiTimbreInfoByAudioKey(timbreKey);
        // 检查音色信息是否存在
        if(Objects.isNull(aiTimbreInfo)) {
            // 如果音色信息不存在，抛出系统错误异常
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "任务不存在");
        }
        if(!Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_ONLINE) && !Objects.equals(aiTimbreInfo.getStatus(), AiTimbreInfo.STATUS_OFFLINE)) {
            // 如果音色状态不是训练完成或者待上线，抛出系统错误异常
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "音色状态不是训练完成或上线");
        }
        Map<String, Object> config = new HashMap<>();
        config.put("format", "pcm");
        config.put("sampleRate", "16000");
        if(Objects.nonNull(speed)) {
            config.put("speed", speed);
        }
        if(Objects.nonNull(volume)) {
            config.put("volume", volume);
        }
        Map<String, Object> startCommand = new HashMap<>();
        startCommand.put("text", text);
        startCommand.put("config", config);
        startCommand.put("command", "START");
        Map<String, Object> getCommand = new HashMap<>();
        getCommand.put("command", "GET_AUDIO");
        getCommand.put("config", new HashMap<String, Object>(){{
            put("timeSlice", 200);
        }});
        List<String> requestMessage = Lists.newArrayList(JSON.toJSONString(startCommand), JSON.toJSONString(getCommand));
        byte[] result = OkHttpWebSocketWrapper.sendWSRequest(configs.getTtsServerUrl()+"/"+timbreKey, requestMessage);
        // 将原始的RAW数据转换为WAV格式
        return RawToWavConvertUtil.convertRawToWav(result);
    }


    /**
     * 根据音色键和文本查询缓存文本
     *
     * @param timbreKey 音色键，用于标识特定的音色
     * @param text 文本内容，与音色键一起用于查询缓存
     * @return 返回一个字符串列表，包含查询到的缓存文本如果没有找到匹配的缓存，
     *         则返回一个空列表
     */
    public List<String> queryCacheText(String timbreKey, String text) {
        if(StringUtils.isEmpty(timbreKey) || StringUtils.isEmpty(text)) {
            return Lists.newArrayList();
        }
       return aiTimbreRepository.queryCacheText(timbreKey, text);
    }



    /**
     * 刷新缓存信息
     *
     * @param timbreKey 音色键，用于标识特定的音色
     * @param cacheText 需要刷新到缓存的文本信息
     * @param forceRefresh 是否强制刷新缓存的标志
     * @return boolean 表示缓存刷新操作是否成功
     */
    public boolean refreshCache(String timbreKey, String cacheText, boolean forceRefresh) {
        // 创建请求消息映射，包含需要发送给服务器的数据
        Map<String, Object> requestMessage = new HashMap<>();
        requestMessage.put("texts", Lists.newArrayList(cacheText));
        requestMessage.put("force", forceRefresh);
        // 获取当前时间戳，用于请求的唯一标识
        String timestamp = System.currentTimeMillis() + "";

        // 创建头部参数映射，包含请求的Content-Type, timestamp和Accept头部信息
        Map<String, String> headersParams = new HashMap<>();
        headersParams.put("Content-Type", "application/json");
        headersParams.put("timestamp", timestamp);
        headersParams.put("Accept", "application/json");
        log.info("refreshCache timbreKey:{} requestMessage:{}", timbreKey, JSON.toJSONString(requestMessage));
        try {
            // 发起HTTP POST请求到配置的TTS缓存服务器URL，并附带音色键、请求消息和头部参数
            String result = HttpClientUtil.httpPost(configs.getTtsCacheServerUrl()+"/"+timbreKey, JSON.toJSONString(requestMessage), headersParams, String.class,
                    RequestConfig.custom()
                    .setSocketTimeout(200000)
                    .setConnectTimeout(2000)
                    .build());

            // 如果返回结果不为空且包含"cache_key"字段，表示缓存刷新成功
            if(StringUtils.isNotEmpty(result) && result.contains("cache_key")) {
                // 构建音色缓存信息对象，并插入到数据库中
                AiTimbreCacheInfo aiTimbreCacheInfo = AiTimbreCacheInfo.builder()
                        .timbreKey(timbreKey)
                        .cacheText(cacheText)
                        .createdAt(new Date())
                        .updatedAt(new Date())
                        .createdBy("system")
                        .updatedBy("system")
                        .build();
                aiTimbreRepository.insertAiTimbreCacheInfo(aiTimbreCacheInfo);
            }
        } catch (IOException e) {
            // 记录错误日志，并返回false表示缓存刷新失败
            log.error("refresh cache fail,text:{}", cacheText, e);
            return false;
        }

        // 返回true表示缓存刷新操作完成
        return true;
    }




    /**
     * 刷新缓存信息
     *
     * @param timbreKey 音色键，用于标识特定的音色
     * @param cacheText 需要刷新到缓存的文本信息
     * @param forceRefresh 是否强制刷新缓存的标志
     * @return boolean 表示缓存刷新操作是否成功
     */
    public String refreshJobCache(String timbreKey, String cacheText, boolean forceRefresh) {
        // 创建请求消息映射，包含需要发送给服务器的数据
        Map<String, Object> requestMessage = new HashMap<>();
        requestMessage.put("texts", Lists.newArrayList(cacheText));
        requestMessage.put("force", forceRefresh);
        // 获取当前时间戳，用于请求的唯一标识
        String timestamp = System.currentTimeMillis() + "";
        String result =  "";
        // 创建头部参数映射，包含请求的Content-Type, timestamp和Accept头部信息
        Map<String, String> headersParams = new HashMap<>();
        headersParams.put("Content-Type", "application/json");
        headersParams.put("timestamp", timestamp);
        headersParams.put("Accept", "application/json");
        log.info("refreshCache timbreKey:{} requestMessage:{}", timbreKey, JSON.toJSONString(requestMessage));
        try {
            // 发起HTTP POST请求到配置的TTS缓存服务器URL，并附带音色键、请求消息和头部参数
            result = HttpClientUtil.httpPost(configs.getTtsCacheServerUrl()+"/"+timbreKey, JSON.toJSONString(requestMessage), headersParams, String.class,
                    RequestConfig.custom()
                            .setSocketTimeout(200000)
                            .setConnectTimeout(2000)
                            .build());

            // 如果返回结果不为空且包含"cache_key"字段，表示缓存刷新成功
            if(StringUtils.isNotEmpty(result) && result.contains("cache_key")) {
                // 构建音色缓存信息对象，并插入到数据库中
                AiTimbreCacheInfo aiTimbreCacheInfo = AiTimbreCacheInfo.builder()
                        .timbreKey(timbreKey)
                        .cacheText(cacheText)
                        .createdAt(new Date())
                        .updatedAt(new Date())
                        .createdBy("system")
                        .updatedBy("system")
                        .build();
                aiTimbreRepository.insertAiTimbreCacheInfo(aiTimbreCacheInfo);
            }
        } catch (IOException e) {
            // 记录错误日志，并返回false表示缓存刷新失败
            log.error("refresh cache fail,text:{}", cacheText, e);
            return StringUtils.EMPTY;
        }

        // 返回true表示缓存刷新操作完成
        return result;
    }
    /**
     * 获取音色配置列表
     * <p>
     * 查询所有已上线且平台为机器人平台的音色信息，并转换为音色配置响应对象列表。
     * 仅返回状态为已上线（status=3）且适用于AI机器人平台的音色。
     * </p>
     *
     * @return List<AiTimbreConfigsResp> 返回音色配置响应列表，包含音色键值、名称、类型、模式等信息；
     *         如果没有符合条件的音色则返回空列表
     */
    public ResultDto<List<AiTimbreConfigsResp>> timbreConfigList() {
        // 查询状态为3（已上线）且平台为机器人平台的音色列表
        List<AiTimbreInfo> timbreInfoList = aiTimbreRepository.queryByStatusAndPlatform(
                AiTimbreInfo.STATUS_ONLINE, AiTimbreInfo.PLATFORM_AIBOT);

        if (CollectionUtils.isEmpty(timbreInfoList)) {
            return ResultDto.fail(ResultDto.CODE_FAIL,"无可用音色");
        }

        // 将 AiTimbreInfo 转换为 AiTimbreConfigsResp
        List<AiTimbreConfigsResp> datas = timbreInfoList.stream()
                .map(info -> AiTimbreConfigsResp.builder()
                        .timbreKey(info.getTimbreKey())
                        .timbreName(info.getTimbreName())
                        .type(info.getType())
                        .timbreInfo(info.getTimbreInfo())
                        .timbreMode(info.getTimbreMode())
                        .platform(info.getPlatform())
                        .build())
                .collect(Collectors.toList());
        return ResultDto.success(datas);
    }
    /**
     * 创建TTS音色配置
     * <p>
     * 根据请求参数创建新的TTS音色信息，包含音色唯一性校验、创建人信息填充等逻辑。
     * 新创建的音色默认状态为已上线（STATUS_ONLINE=3）。
     * </p>
     *
     * @param aiRobotManageCreateReq 音色信息创建请求对象，包含：
     *                               - timbreKey: 音色键值，必须唯一
     *                               - timbreName: 音色名称
     *                               - timbreInfo: 音色详细信息（可选）
     *                               - type: TTS服务商类型
     *                               - timbreMode: 音色模式
     *                               - platform: 平台标识
     *                               - creatorName: 创建人名称（可选，不传则使用当前登录用户）
     * @return ResultDto<TimbreSimpleVo> 返回创建结果，成功时包含新音色的ID；失败时返回错误信息和错误码
     */
    public ResultDto<TimbreSimpleVo> createTts(AiTimbreInfoCreateReq aiRobotManageCreateReq) {
        try {
            // 创建人
            String operator = ParameterThreadLocal.getName();
            // uid
            String uid = ParameterThreadLocal.getUid();

            // 校验音色key是否已存在（按 TTS 服务商 type 字段范围内不可重复）
            AiTimbreInfo existInfo = aiTimbreRepository.checkAiTimbreInfoByAudioKey(aiRobotManageCreateReq.getTimbreKey());
            if (Objects.nonNull(existInfo)) {
                return ResultDto.fail(ResultDto.CODE_FAIL, "音色已存在");
            }

            // 创建人没传就使用当前登录人 operator 赋值
            String creatorName = StringUtils.isNotEmpty(aiRobotManageCreateReq.getCreatorName())
                    ? aiRobotManageCreateReq.getCreatorName()
                    : operator;

            // 根据请求参数初始化音色数据，默认状态为 STATUS_ONLINE（3，已上线）
            AiTimbreInfo aiTimbreInfo = AiTimbreInfo.builder()
                    .timbreKey(aiRobotManageCreateReq.getTimbreKey())
                    .timbreName(aiRobotManageCreateReq.getTimbreName())
                    .timbreInfo(StringUtils.isEmpty(aiRobotManageCreateReq.getTimbreInfo()) ? "" : aiRobotManageCreateReq.getTimbreInfo())
                    .type(aiRobotManageCreateReq.getType())
                    .timbreMode(aiRobotManageCreateReq.getTimbreMode())
                    .platform(aiRobotManageCreateReq.getPlatform())
                    .status(AiTimbreInfo.STATUS_ONLINE)
                    .creatorName(creatorName)
                    .createdBy(uid)
                    .updatedBy(uid)
                    .createdAt(new Date())
                    .updatedAt(new Date())
                    .build();

            aiTimbreRepository.insertAiTimbreInfo(aiTimbreInfo);
            log.info("createTts success, timbreKey:{}, timbreName:{}, type:{}, operator:{}", aiRobotManageCreateReq.getTimbreKey(), aiRobotManageCreateReq.getTimbreName(), aiRobotManageCreateReq.getType(), operator);

            return ResultDto.success(TimbreSimpleVo.builder().Id(aiTimbreInfo.getId()).build());
        } catch (Exception e) {
            log.error("新增音色配置失败:{}", e.getMessage());
            return ResultDto.fail(ResultDto.CODE_FAIL, "新增音色配置失败 " + e.getMessage());
        }
    }

    /**
     * 音色试听接口
     * <p>
     * 根据请求参数调用 voiceadapter 服务进行 TTS 合成，将返回的 PCM 音频字节流
     * 包装为 WAV 格式返回，前端可直接用 Web Audio API 解码播放。
     * </p>
     *
     * @param req 试听请求参数，包含待合成文本、音色key、采样率、音色模型
     * @return WAV 格式音频字节数组
     * @throws CjjServerException 当音色不存在、状态非法或 TTS 合成失败时抛出业务异常
     */
    public byte[] listening(AiTimbreTrialListeningReq req) {
        // 查询音色信息（仅允许已上线的音色试听）
        AiTimbreInfo aiTimbreInfo = aiTimbreRepository.queryAiTimbreInfoByAudioKey(req.getTimbreKey(), AiTimbreInfo.STATUS_ONLINE);
        if (Objects.isNull(aiTimbreInfo)) {
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "音色不存在或未上线");
        }

        // 拼接 voiceId 格式：type + timbreMode + timbreKey
        String voiceId = aiTimbreInfo.getType() + "_" + aiTimbreInfo.getTimbreMode() + "_" + aiTimbreInfo.getTimbreKey();
        // 采样率：优先使用请求中传入的，若未传则默认 16000
        int sampleRate = req.getSampleRate() != null ? req.getSampleRate() : 16000;

        TTSSynthesizeRequest synthesizeRequest = TTSSynthesizeRequest.builder()
                .voiceId(voiceId)
                .sampleRate(sampleRate)
                .text(req.getText())
                .build();

        log.info("listening synthesize, timbreKey:{}, voiceId:{}, sampleRate:{}", req.getTimbreKey(), voiceId, sampleRate);

        Response feignResponse = voiceAdapterFeignClient.synthesize(synthesizeRequest, null);

        if (Objects.isNull(feignResponse) || feignResponse.status() != 200) {
            int status = Objects.isNull(feignResponse) ? -1 : feignResponse.status();
            log.error("listening synthesize failed, timbreKey:{}, httpStatus:{}", req.getTimbreKey(), status);
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "TTS 合成失败，请稍后重试");
        }

        // 读取 PCM 裸流
        byte[] pcmBytes;
        try (java.io.InputStream inputStream = feignResponse.body().asInputStream();
             java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            pcmBytes = outputStream.toByteArray();
        } catch (java.io.IOException e) {
            log.error("listening stream read error, timbreKey:{}, error:{}", req.getTimbreKey(), e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "音频流读取失败");
        }

        // 将 PCM 裸流包装为 WAV 格式（单声道、16bit）
        try {
            return pcmToWav(pcmBytes, sampleRate);
        } catch (java.io.IOException e) {
            log.error("listening pcm to wav error, timbreKey:{}, error:{}", req.getTimbreKey(), e.getMessage());
            throw new CjjServerException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "音频格式转换失败");
        }
    }

    /**
     * 将 PCM 裸流包装为 WAV 格式（单声道、16bit 小端序）
     *
     * @param pcm        PCM 裸流字节数组
     * @param sampleRate 采样率（如 16000）
     * @return WAV 格式字节数组
     */
    private byte[] pcmToWav(byte[] pcm, int sampleRate) throws java.io.IOException {
        int channels = 1;
        int bitDepth = 16;
        int byteRate = sampleRate * channels * bitDepth / 8;
        int blockAlign = channels * bitDepth / 8;
        int dataSize = pcm.length;

        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        java.io.DataOutputStream dos = new java.io.DataOutputStream(out);

        // RIFF 块
        dos.writeBytes("RIFF");
        writeIntLE(dos, 36 + dataSize);         // 文件总大小 - 8
        dos.writeBytes("WAVE");
        // fmt 子块
        dos.writeBytes("fmt ");
        writeIntLE(dos, 16);                     // fmt 块大小固定 16
        writeShortLE(dos, (short) 1);            // 音频格式：PCM = 1
        writeShortLE(dos, (short) channels);     // 声道数
        writeIntLE(dos, sampleRate);             // 采样率
        writeIntLE(dos, byteRate);               // 字节率
        writeShortLE(dos, (short) blockAlign);   // 块对齐
        writeShortLE(dos, (short) bitDepth);     // 位深
        // data 子块
        dos.writeBytes("data");
        writeIntLE(dos, dataSize);               // PCM 数据大小
        dos.write(pcm);

        return out.toByteArray();
    }

    /**
     * 以小端序写入整数值
     * <p>
     * 将整数按小端序（Little-Endian）格式写入数据输出流，符合WAV文件格式规范要求。
     * WAV文件头中的多字节数值必须使用小端序存储。
     * </p>
     *
     * @param dos 数据输出流，用于写入字节数据
     * @param value 要写入的整数值（32位）
     * @throws java.io.IOException 当写入操作失败时抛出IO异常
     */
    private void writeIntLE(java.io.DataOutputStream dos, int value) throws java.io.IOException {
        dos.write(value & 0xFF);
        dos.write((value >> 8) & 0xFF);
        dos.write((value >> 16) & 0xFF);
        dos.write((value >> 24) & 0xFF);
    }

    /**
     * 以小端序写入短整数值
     * <p>
     * 将短整数按小端序（Little-Endian）格式写入数据输出流，符合WAV文件格式规范要求。
     * WAV文件头中的多字节数值必须使用小端序存储。
     * </p>
     *
     * @param dos 数据输出流，用于写入字节数据
     * @param value 要写入的短整数值（16位）
     * @throws java.io.IOException 当写入操作失败时抛出IO异常
     */
    private void writeShortLE(java.io.DataOutputStream dos, short value) throws java.io.IOException {
        dos.write(value & 0xFF);
        dos.write((value >> 8) & 0xFF);
    }
}