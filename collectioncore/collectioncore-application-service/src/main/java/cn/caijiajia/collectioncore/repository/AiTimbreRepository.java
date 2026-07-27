package cn.caijiajia.collectioncore.repository;

import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aicall.*;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.*;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件名：AiTimbreRepository
 * 创建日期：2025/1/14
 * 作者：wangtianqi
 */
@Repository
@Slf4j
public class AiTimbreRepository {


    @Value("${collection.oss.bucketName}")
    private String bucketName;

    @Autowired
    private OssService ossService;

    @Autowired
    private AiTimbreInfoMapper aiTimbreInfoMapper;

    @Autowired
    private AiTimbreTrainAudioMapper aiTimbreTrainAudioMapper;

    @Autowired
    private AiTimbreInfoOperationLogMapper aiTimbreInfoOperationLogMapper;

    @Autowired
    private AiCallRecordTimbreMapper aiCallRecordTimbreMapper;

    @Autowired
    private AiTimbreCacheInfoMapper aiTimbreCacheInfoMapper;


    /**
     * 添加AI音色训练任务
     *
     * @param timbreName 音色名称
     * @param timbreInfo 音色信息
     * @param filePathMap 音频文件路径映射，键为音频名称，值为音频路径
     *
     * 此方法用于初始化AI音色信息，将音色信息插入数据库，
     * 并根据提供的文件路径映射插入相应的训练音频信息，
     * 最后记录操作日志以跟踪音色添加操作
     *
     * 注意：此方法在执行过程中如果遇到异常，将会回滚所有数据库操作
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void addAiTimbreTrainTask(String timbreName, String timbreInfo, Map<String, String> filePathMap) {
        // 初始化数据
        String operator = ParameterThreadLocal.getName();
        String operatorId = ParameterThreadLocal.getUid();
        // 构建并插入AI音色信息
        AiTimbreInfo aiTimbreInfo = AiTimbreInfo.builder()
                .timbreInfo(StringUtils.isEmpty(timbreInfo) ? "" : timbreInfo)
                .timbreName(timbreName)
                .createdBy(operatorId)
                .updatedBy(operatorId)
                .type(AiTimbreInfo.TYPE_SHUHE)
                .status(AiTimbreInfo.STATUS_CREATED)
                .creatorName(operator)
                .build();
        aiTimbreInfoMapper.insertSelective(aiTimbreInfo);

        // 遍历文件路径映射，构建并插入AI音色训练音频信息

        for (Map.Entry<String, String> entry : filePathMap.entrySet()) {
            AiTimbreTrainAudio aiTimbreTrainAudio = AiTimbreTrainAudio.builder()
                    .timbreId(aiTimbreInfo.getId())
                    .audioName(entry.getKey())
                    .audioAddress(entry.getValue())
                    .createdBy(operatorId)
                    .updatedBy(operatorId)
                    .build();
            aiTimbreTrainAudioMapper.insertSelective(aiTimbreTrainAudio);
        }

        // 构建并插入AI音色信息操作日志
        AiTimbreInfoOperationLog aiTimbreInfoOperationLog = AiTimbreInfoOperationLog.builder()
                .timbreId(aiTimbreInfo.getId())
                .timbreName(timbreName)
                .timbreInfo(timbreInfo)
                .operationType(AiTimbreInfoOperationLog.OPERATE_TYPE_ADD)
                .createdBy(operatorId)
                .build();
        aiTimbreInfoOperationLogMapper.insertSelective(aiTimbreInfoOperationLog);
    }


    /**
     * 新增音色配置（TTS直接上线模式）
     * <p>
     * 将已训练完成的音色信息直接插入数据库，状态默认为已上线，
     * 无需走训练任务流程，适用于通过外部 TTS 服务商直接接入的音色。
     * </p>
     *
     * @param aiTimbreInfo 完整的音色信息对象，包含 timbreKey、timbreName、type、platform 等字段
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void insertAiTimbreInfo(AiTimbreInfo aiTimbreInfo) {
        aiTimbreInfoMapper.insertSelective(aiTimbreInfo);
    }


    /**
     * 更新AI音色训练任务
     *
     * @param timbreId 音色ID
     * @param timbreName 音色名称
     * @param timbreInfo 音色信息
     * @param filePathMap 音频文件路径映射，键为音频名称，值为音频路径
     * @param recentAudioNameList 最近的音频名称列表
     *
     * 此方法用于更新AI音色信息，包括音色名称、音色信息和最近音频名称列表，
     * 并根据提供的文件路径映射更新相应的训练音频信息，
     *
     **/
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void updateAiTimbreTrainTask(Long timbreId, String timbreName, String timbreInfo, Map<String, String> filePathMap, List<String> recentAudioNameList) {
        // 初始化数据
        String operator = ParameterThreadLocal.getName();
        String operatorId = ParameterThreadLocal.getUid();
        // 构建并插入AI音色信息
        AiTimbreInfo aiTimbreInfo = AiTimbreInfo.builder()
                .id(timbreId)
                .timbreInfo(timbreInfo)
                .timbreName(timbreName)
                .updatedBy(operatorId)
                .type(AiTimbreInfo.TYPE_SHUHE)
                .creatorName(operator)
                .build();
        aiTimbreInfoMapper.updateByPrimaryKeySelective(aiTimbreInfo);
        // 获取当前音频
        List<AiTimbreTrainAudio> aiTimbreTrainAudioList = aiTimbreTrainAudioMapper.selectByTimbreId(Lists.newArrayList(timbreId));
        List<AiTimbreTrainAudio> needDeleteAiTimbreTrainAudioList = Lists.newArrayList();
        for (AiTimbreTrainAudio aiTimbreTrainAudio : aiTimbreTrainAudioList) {
            if(CollectionUtils.isEmpty(recentAudioNameList)) {
                needDeleteAiTimbreTrainAudioList.add(aiTimbreTrainAudio);
            } else {
                if(!recentAudioNameList.contains(aiTimbreTrainAudio.getAudioName())) {
                    needDeleteAiTimbreTrainAudioList.add(aiTimbreTrainAudio);
                }
            }
        }
        log.info("需要删除的音频：{}", JSON.toJSONString(needDeleteAiTimbreTrainAudioList));
        // 删除多余的音频
        if(CollectionUtils.isNotEmpty(needDeleteAiTimbreTrainAudioList)) {
            needDeleteAiTimbreTrainAudioList.forEach(this::deleteAiTimbreTrainAudio);
        }
        if(MapUtils.isNotEmpty(filePathMap)) {
            // 遍历文件路径映射，构建并插入AI音色训练音频信息
            for (Map.Entry<String, String> entry : filePathMap.entrySet()) {
                AiTimbreTrainAudio aiTimbreTrainAudio = AiTimbreTrainAudio.builder()
                        .timbreId(aiTimbreInfo.getId())
                        .audioName(entry.getKey())
                        .audioAddress(entry.getValue())
                        .createdBy(operatorId)
                        .updatedBy(operatorId)
                        .build();
                aiTimbreTrainAudioMapper.insertSelective(aiTimbreTrainAudio);
            }
        }

        // 构建并插入AI音色信息操作日志
        AiTimbreInfoOperationLog aiTimbreInfoOperationLog = AiTimbreInfoOperationLog.builder()
                .timbreId(aiTimbreInfo.getId())
                .timbreName(timbreName)
                .timbreInfo(timbreInfo)
                .operationType(AiTimbreInfoOperationLog.OPERATE_TYPE_MODIFY)
                .createdBy(operatorId)
                .build();
        aiTimbreInfoOperationLogMapper.insertSelective(aiTimbreInfoOperationLog);
    }





    /**
     * 根据页面编号和大小查询AI音色训练任务
     *
     * @param pageNum  页面编号，用于指定从哪一页开始查询
     * @param pageSize 页面大小，用于指定每页显示的记录数
     * @param timbreName 音色名称，用于筛选查询结果
     * @param timbreKey 音色关键字，用于筛选查询结果
     * @param type 类型，用于进一步筛选查询结果
     * @param statusList 状态，用于进一步筛选查询结果
     *
     * @return 返回一个包含分页信息和音色信息的PageInfo对象
     */
    public PageInfo<AiTimbreInfo> queryAiTimbreTaskByPage(int pageNum, int pageSize, String timbreName, String timbreKey, String type, List<Integer> statusList,String platform) {
        // 开启分页
        PageHelper.startPage(pageNum, pageSize);
        // 执行分页查询
        List<AiTimbreInfo> timbreInfos = aiTimbreInfoMapper.queryByPage(timbreName, timbreKey, type, statusList,platform);
        // 获取分页信息
        return new PageInfo<>(timbreInfos);
    }

    /**
     * 删除音色训练音频记录
     * 通过更新记录的删除状态来实现逻辑删除
     *
     * @param del 需要删除的音色训练音频
     */
    public void deleteAiTimbreTrainAudio(AiTimbreTrainAudio del) {
        // 初始化数据
        String operatorId = ParameterThreadLocal.getUid();
        log.info("删除音色训练音频记录，文件地址：{}", del.getAudioAddress());
        ossService.delete(bucketName, del.getAudioAddress());
        del.setIsDeleted((byte)1);
        del.setUpdatedBy(operatorId);
        del.setUpdatedAt(new Date());
        aiTimbreTrainAudioMapper.updateByPrimaryKeySelective(del);
    }


    /**
     * 根据音色ID查询训练音频信息
     *
     * 此方法通过接收一个音色ID列表作为参数，返回与这些音色ID相关的训练音频信息列表
     * 它利用aiTimbreTrainAudioMapper中的selectByTimbreId方法来查询数据库，获取相关信息
     *
     * @param timbreIds 音色ID列表，用于查询训练音频信息
     * @return 包含训练音频信息的列表，每个音频信息对应于输入的音色ID
     */
    public List<AiTimbreTrainAudio> queryAiTimbreTrainAudioByTimbreId(List<Long> timbreIds) {
        return aiTimbreTrainAudioMapper.selectByTimbreId(timbreIds);
    }

    /**
     * 根据音色ID和文件路径查询AI音色训练音频
     *
     * @param timbreId 音色ID，用于标识特定的音色
     * @param filePath 文件路径，用于指定音频文件的位置
     * @return 返回匹配的AI音色训练音频对象，如果没有找到匹配的音频，则返回null
     */
    public AiTimbreTrainAudio queryAiTimbreTrainAudioByTimbreIdAndFilePath(Long timbreId, String filePath) {
        return aiTimbreTrainAudioMapper.selectByTimbreIdAndAudioAddress(timbreId, filePath);
    }

    /**
     * 根据主键查询AI音色信息
     *
     * @param id 主键ID，用于标识特定的AI音色信息记录
     * @return 返回查询到的AI音色信息对象，如果没有找到，则返回null
     */
    public AiTimbreInfo queryAiTimbreInfoById(Long id) {
       return aiTimbreInfoMapper.selectByPrimaryKey(id);
    }

    /**
     * 根据音色名称查询AI音色信息
     *
     * 此方法通过调用Mapper层的selectByTimbreName方法来查询数据库中与给定名称对应的AI音色信息
     * 它主要用于在需要根据音色名称获取详细信息的场景中
     *
     * @param name 音色名称，用于数据库查询的关键词
     * @return AiTimbreInfo 返回查询到的AI音色信息对象，如果没有找到匹配的记录，则返回null
     */
    public AiTimbreInfo queryAiTimbreInfoByName(String name) {
        return aiTimbreInfoMapper.selectByTimbreName(name);
    }

    /**
     * 根据音频键查询AI音色信息
     *
     * 此方法用于通过音频的唯一键值和可选的状态参数来查询特定的AI音色信息
     * 它调用了aiTimbreInfoMapper中的selectByTimbreKey方法来实现查询逻辑
     *
     * @param key 音频的唯一键值，用于标识特定的音频记录
     * @param status 音频的状态，用于过滤查询结果根据指定的状态返回相关信息如果为null，则不考虑状态过滤
     * @return 返回查询到的AI音色信息对象如果未找到匹配的记录，则返回null
     */
    public AiTimbreInfo queryAiTimbreInfoByAudioKey(String key, Integer status) {
        return aiTimbreInfoMapper.selectByTimbreKey(key, status);
    }

    /**
     * 根据保存名称检查AI音色训练音频的信息
     * 此方法用于确定数据库中是否存在具有相同保存名称的音频记录
     * 通过调用此方法，可以确保音色训练数据的唯一性和准确性
     *
     * @param saveName 音频文件的保存名称，用于查询数据库
     * @return 返回一个AiTimbreTrainAudio对象，包含查询到的音频信息如果没有找到匹配的记录，则返回null
     */
    public AiTimbreTrainAudio checkAiTimbreTrainAudio(String saveName) {
        return aiTimbreTrainAudioMapper.checkAiTimbreTrainAudio(saveName);
    }

    /**
     * 根据音频密钥检查AI音色信息
     *
     * 此方法通过调用Mapper层的方法，根据给定的音频密钥查询数据库中的AI音色信息
     * 它主要用于在系统中检查是否存在与给定音频密钥关联的音色信息
     *
     * @param key 音频密钥，用于查询AI音色信息
     * @return 返回查询到的AI音色信息对象，如果没有找到相关信息，则返回null
     */
    public AiTimbreInfo checkAiTimbreInfoByAudioKey(String key) {
        return aiTimbreInfoMapper.checkAiTimbreInfoByAudioKey(key);
    }



    /**
     * 更新音色状态并记录操作日志
     *
     * @param aiTimbreInfo 音色信息对象，包含需要更新的音色ID和当前状态
     * @param status 新的音色状态
     */
    public void updateTimbreStatus(AiTimbreInfo aiTimbreInfo, Integer status) {
        // 创建一个新的音色信息对象，并设置需要更新的字段：ID、状态和更新者
        AiTimbreInfo aiTimbreInfoData = new AiTimbreInfo();
        aiTimbreInfoData.setId(aiTimbreInfo.getId());
        aiTimbreInfoData.setStatus(status);
        aiTimbreInfoData.setUpdatedBy(ParameterThreadLocal.getUid());
        // 选择性更新数据库中的音色信息记录
        aiTimbreInfoMapper.updateByPrimaryKeySelective(aiTimbreInfoData);

        // 构建并插入AI音色信息操作日志
        AiTimbreInfoOperationLog aiTimbreInfoOperationLog = AiTimbreInfoOperationLog.builder()
                .timbreId(aiTimbreInfo.getId())
                .timbreName(aiTimbreInfo.getTimbreName())
                .timbreInfo(aiTimbreInfo.getTimbreInfo())
                .createdBy(ParameterThreadLocal.getUid())
                .build();

        // 根据不同的状态设置操作日志的类型
        if(AiTimbreInfo.STATUS_ONLINE.equals(status)) {
            aiTimbreInfoOperationLog.setOperationType(AiTimbreInfoOperationLog.OPERATE_TYPE_ONLINE);
        }
        if(AiTimbreInfo.STATUS_OFFLINE.equals(status)) {
            aiTimbreInfoOperationLog.setOperationType(AiTimbreInfoOperationLog.OPERATE_TYPE_OFFLINE);
        }
        if(AiTimbreInfo.STATUS_TRAINING.equals(status)) {
            aiTimbreInfoOperationLog.setOperationType(AiTimbreInfoOperationLog.OPERATE_TYPE_STOP_TRAIN);
        }
        if(AiTimbreInfo.STATUS_DELETED.equals(status)) {
            aiTimbreInfoOperationLog.setOperationType(AiTimbreInfoOperationLog.OPERATE_TYPE_DELETE);
        }

        // 插入操作日志到数据库
        aiTimbreInfoOperationLogMapper.insertSelective(aiTimbreInfoOperationLog);
    }


    /**
     * 更新音色密钥和状态
     *
     * 此方法用于更新音色信息中的音色密钥和状态字段，同时记录操作日志
     *
     * @param aiTimbreInfo 需要更新的音色信息对象
     * @param timbreKey 新的音色密钥
     * @param status 新的状态值
     */
    public void updateTimbreKey(AiTimbreInfo aiTimbreInfo, String timbreKey, Integer status) {
        // 创建一个新的音色信息对象，并设置需要更新的字段
        AiTimbreInfo aiTimbreInfoData = new AiTimbreInfo();
        aiTimbreInfoData.setId(aiTimbreInfo.getId());
        aiTimbreInfoData.setStatus(status);
        aiTimbreInfoData.setTimbreKey(timbreKey);
        // 设置更新者的UID，使用线程局部变量获取当前操作用户ID
        aiTimbreInfoData.setUpdatedBy(ParameterThreadLocal.getUid());
        // 执行数据库更新操作，仅更新部分字段
        aiTimbreInfoMapper.updateByPrimaryKeySelective(aiTimbreInfoData);

        // 构建并插入AI音色信息操作日志
        AiTimbreInfoOperationLog aiTimbreInfoOperationLog = AiTimbreInfoOperationLog.builder()
                .timbreId(aiTimbreInfo.getId())
                .timbreName(aiTimbreInfo.getTimbreName())
                .timbreInfo(aiTimbreInfo.getTimbreInfo())
                .operationType(AiTimbreInfoOperationLog.OPERATE_TYPE_START_TRAIN)
                .createdBy(ParameterThreadLocal.getUid())
                .build();
        // 插入操作日志到数据库
        aiTimbreInfoOperationLogMapper.insertSelective(aiTimbreInfoOperationLog);
    }


    /**
     * 添加AI通话记录音色
     *
     * 此方法用于记录AI通话的音色设置，包括音色的唯一业务序列号、音色键、语速、音量以及租户信息
     * 它将这些信息封装成一个AiCallRecordTimbre对象，并插入到数据库中
     *
     * @param bizSerial 业务序列号，用于唯一标识此次通话记录
     * @param timbreKey 音色键，标识使用的音色类型
     * @param speed 语速，表示播放速度的级别
     * @param volume 音量，表示播放音量的级别
     * @param tenant 租户，表示使用此音色设置的租户信息
     */
    public void addAiCallRecordTimbre(String bizSerial, String timbreKey, Integer speed, Integer volume, String tenant) {
        // 构建AiCallRecordTimbre对象，设置各项属性
        AiCallRecordTimbre aiCallRecordTimbre = AiCallRecordTimbre.builder()
                .bizSerial(bizSerial)
                .timbreKey(timbreKey)
                .createdBy("system") // 系统自动创建
                .speed(Objects.isNull(speed)? -999 : speed)
                .tenant(tenant)
                .volume(Objects.isNull(volume)? -999 : volume)
                .updatedBy("system") // 系统自动更新
                .build();

        // 将构建好的对象插入数据库
        aiCallRecordTimbreMapper.insertSelective(aiCallRecordTimbre);
    }


    /**
     * 更新AI通话记录的实际音色
     *
     * @param bizSerial 业务序列号，用于标识特定的通话记录
     * @param realityTimbreKey 实际音色键值，表示通话记录中实际使用的音色
     */
    public void updateAiCallRecordRealTimbre(String bizSerial, String realityTimbreKey) {
        // 创建AI通话记录音色对象
        AiCallRecordTimbre aiCallRecordTimbre = new AiCallRecordTimbre();
        // 设置业务序列号
        aiCallRecordTimbre.setBizSerial(bizSerial);
        // 设置实际音色键值
        aiCallRecordTimbre.setRealityTimbreKey(realityTimbreKey);
        // 调用Mapper方法更新数据库中对应业务序列号的通话记录的实际音色键值
        aiCallRecordTimbreMapper.updateRealityTimbreKeyByBizSerial(bizSerial, realityTimbreKey);
    }


    /**
     * 插入AI音色缓存信息
     *
     * @param aiTimbreCacheInfo 待插入的AI音色缓存信息对象
     */
    public void insertAiTimbreCacheInfo(AiTimbreCacheInfo aiTimbreCacheInfo) {
        // 确认数据是否已存在，存在就不插入
        Condition<AiTimbreCacheInfo> condition = new Condition<>(AiTimbreCacheInfo.class);
        condition.and().andEqual(AiTimbreCacheInfo::getTimbreKey, aiTimbreCacheInfo.getTimbreKey())
                .andEqual(AiTimbreCacheInfo::getCacheText, aiTimbreCacheInfo.getCacheText());
        if(!aiTimbreCacheInfoMapper.findAllByCondition(condition).isEmpty()) {
            return;
        }
        aiTimbreCacheInfoMapper.save(aiTimbreCacheInfo);
    }


    /**
     * 根据更新时间查询上线的查询AI音色训练任务
     *
     * @return 返回一个包含分页信息和音色信息的对象
     */
    public List<AiTimbreInfo> queryAiTimbreTaskOnlineByUpdatedAt(Date startTime, Date endTime) {
        return aiTimbreInfoMapper.queryByUpdatedAt(startTime, endTime, AiTimbreInfo.TYPE_SHUHE);
    }


    /**
     * 查询全部上线的查询AI音色训练任务
     *
     * @return 返回一个包含分页信息和音色信息的对象
     */
    public List<AiTimbreInfo> queryAiTimbreTaskOnline() {
        return aiTimbreInfoMapper.queryByOnline(AiTimbreInfo.TYPE_SHUHE);
    }

    /**
     * 查询指定状态和平台的音色列表
     *
     * @param status   音色状态
     * @param platform 音色使用平台
     * @return 音色列表
     */
    public List<AiTimbreInfo> queryByStatusAndPlatform(Integer status, String platform) {
        return aiTimbreInfoMapper.queryByStatusAndPlatform(status, platform);
    }



    /**
     * 根据音色键和缓存文本查询缓存的文本信息
     *
     * @param timbreKey 音色的唯一键，用于定位特定的音色
     * @param cacheText 缓存文本的前缀，用于模糊匹配缓存的文本信息
     * @return 匹配到的缓存文本列表
     *
     */
    public List<String> queryCacheText(String timbreKey, String cacheText) {
        Condition<AiTimbreCacheInfo> condition = new Condition<>(AiTimbreCacheInfo.class);
        condition.and().andEqual(AiTimbreCacheInfo::getTimbreKey, timbreKey)
                .andLike(AiTimbreCacheInfo::getCacheText, cacheText + "%");
        List<AiTimbreCacheInfo> cacheInfos = aiTimbreCacheInfoMapper.findAllByConditionHints(condition, new Hints<>().limit(5));
        if(CollectionUtils.isEmpty(cacheInfos)) {
            return Collections.emptyList();
        }
        return cacheInfos.stream().map(AiTimbreCacheInfo::getCacheText).collect(Collectors.toList());
    }
}