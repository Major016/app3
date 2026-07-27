package cn.caijiajia.aresplus.application.service.msg;

import cn.caijiajia.aresplus.application.config.Configs;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.NoticeMsgStatus;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.req.system.MsgMarkReq;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcMsgNoticeMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcMsgNotice;
import cn.caijiajia.collectionbase.enums.CommonFlag;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * 消息
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class MsgService {
    @Resource
    private PlcMsgNoticeMapper plcMsgNoticeMapper;
    @Resource
    private Configs configs;
    @Resource
    private DistributedLock distributedLock;

    /**
     * 尝试消息处理
     *
     * @param req req
     */
    public void tryMsgMark(MsgMarkReq req) {
        // 操作人
        BaseUserModel baseUserModel = req.getBaseUserModel();
        Long userId = baseUserModel.getUserId();
        // 加锁
        String key = RedisLockKey.MSG_MARK.getCode() + userId;
        boolean isLock = distributedLock.tryLockV1(key, -1, -1);
        if (!isLock) {
            // 锁失败
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
        }
        try {
            // 处理业务
            this.msgMark(req);
        } finally {
            distributedLock.unlock(key);
        }
    }

    /**
     * 消息处理
     *
     * @param req req
     */
    public void msgMark(MsgMarkReq req) {
        // 操作人
        BaseUserModel baseUserModel = req.getBaseUserModel();
        Long userId = baseUserModel.getUserId();
        // 是否处理所有
        String markAll = req.getMarkAll();
        List<Long> targetIdList;
        // 是否全部处理
        if (CommonFlag.YES.name().equals(markAll)) {
            String noticeType = req.getNoticeType();
            String msgStatus = req.getMsgStatus();
            // 查询出要更新的id
            targetIdList = plcMsgNoticeMapper.selectIdByParam(userId, noticeType, msgStatus, CommonFlag.NO.getCodeIntValue());
            if (CollectionUtils.isEmpty(targetIdList)) {
                // 没有数据需要处理
                log.debug("msg mark no data found");
                return;
            }
        } else {
            // 指定处理
            targetIdList = req.getIdList();
            if (CollectionUtils.isEmpty(targetIdList)) {
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请选择要处理的消息");
            }
        }
        // 更新
        String noticeMsgStatus = req.getTargetNoticeMsgStatus();
        PlcMsgNotice updatePlcMsgNotice = new PlcMsgNotice();
        if (NoticeMsgStatus.DEL.name().equals(noticeMsgStatus)) {
            // 标记删除
            updatePlcMsgNotice.setIsDelete(CommonFlag.YES.getCodeIntValue());
        } else if (NoticeMsgStatus.READ.name().equals(noticeMsgStatus)) {
            // 标记消息为已读
            updatePlcMsgNotice.setMsgStatus(NoticeMsgStatus.READ.name());
        } else {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.PARAM_ERROR_MSG);
        }
        targetIdList.sort(Long::compareTo);
        // 更新
        Lists.partition(targetIdList, configs.getSqlBatchSize())
                .forEach(list -> {
                    Condition<PlcMsgNotice> updateCondition = new Condition<>(PlcMsgNotice.class);
                    updateCondition.and()
                            .andIn(PlcMsgNotice::getId, list)
                            .andEqual(PlcMsgNotice::getUserId, userId);
                    int row = plcMsgNoticeMapper.updateByHints(updatePlcMsgNotice, updateCondition, new Hints<>().ignoreNullValue(true));
                    log.debug("msg mark result,row:{}", row);
                });
    }

}