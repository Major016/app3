package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.MessageType;
import cn.fintecher.fplms.common.enums.PublishStatus;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.model.WebSocketMessage;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.ZwDateUtil;
import cn.fintecher.fplms.entity.domain.QSystemNotice;
import cn.fintecher.fplms.entity.domain.SystemNotice;
import cn.fintecher.fplms.service.model.request.SystemNoticeQueryReq;
import cn.fintecher.fplms.service.model.request.SystemNoticeRequest;
import cn.fintecher.fplms.service.model.response.SystemNoticeResponse;
import cn.fintecher.fplms.service.model.response.SystemNoticeWebScoketRes;
import cn.fintecher.fplms.service.repository.SystemNoticeRepository;
import com.alibaba.fastjson.JSONObject;
import com.querydsl.core.BooleanBuilder;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service("systemNoticeService")
public class SystemNoticeService {
    private static final Logger logger = LoggerFactory.getLogger(SystemNoticeService.class);
    @Autowired
    private SystemNoticeRepository systemNoticeRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private WebSocketService webSocketService;
    @Autowired
    private RedisTemplate<String,Object> jacksonObjectRedisTemplate;

    public void saveSystemNotice(SystemNoticeRequest systemNoticeRequest, UserModel userModel){
        logger.info("增加、编辑系统通知请求参数：{},用户ID：{}", JSONObject.toJSON(systemNoticeRequest),userModel.getUserId());
        String noticeContent = systemNoticeRequest.getNoticeContent();
        Date date = new Date();
        if(noticeContent.length() > 500){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"最大长度超过500位");
        }
        Long id = systemNoticeRequest.getId();
        Date noticeDueTime = systemNoticeRequest.getNoticeDueTime();
        PublishStatus publishStatus = systemNoticeRequest.getPublishStatus();
        SystemNotice systemNotice;
        if(id == null || id == 0){
            //新增
            systemNotice = new SystemNotice();
            try {
                if(!StringUtils.isEmpty(noticeDueTime) && !ZwDateUtil.getEndOfDay1(noticeDueTime).after(ZwDateUtil.getNowDate())){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"到期日必须大于当前时间");
                }
                if(noticeDueTime != null){
                    systemNotice.setNoticeDueTime(ZwDateUtil.getEndOfDay1(noticeDueTime));
                }
            } catch (Exception e) {
                logger.error("时间转换错误:{}",e.getMessage());
            }
            systemNotice.setNoticeContent(systemNoticeRequest.getNoticeContent());
            systemNotice.setCreatedId(userModel.getUserId());
            systemNotice.setCreatedRealName(userModel.getRealName());
            systemNotice.setCreatedAt(date);
            systemNotice.setUpdatedAt(date);
            systemNotice.setIsDelete(0);
            if(PublishStatus.PUBLISHING.equals(publishStatus)){
                systemNotice.setPublishStatus(publishStatus);
                systemNotice.setUpdateId(userModel.getUserId());
                systemNotice.setUpdateRealName(userModel.getRealName());
                systemNotice.setPublishTime(date);
            }else{
                systemNotice.setPublishStatus(PublishStatus.NOT_PUBLISH);
            }
        }else {
            //修改
            Optional<SystemNotice> byId = systemNoticeRepository.findById(id);
            if (!byId.isPresent()){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"广播不存在");
            }
            systemNotice = byId.get();
            try {
                if(!StringUtils.isEmpty(noticeDueTime) && !ZwDateUtil.getEndOfDay1(noticeDueTime).after(ZwDateUtil.getNowDate())){
                    throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"到期日必须大于当前时间");
                }
                if(noticeDueTime != null){
                    systemNotice.setNoticeDueTime(ZwDateUtil.getEndOfDay1(noticeDueTime));
                }
            } catch (Exception e) {
                logger.error("时间转换错误:{}",e.getMessage());
            }
            if(PublishStatus.PUBLISHING.equals(publishStatus)){
                systemNotice.setUpdateId(userModel.getUserId());
                systemNotice.setUpdateRealName(userModel.getRealName());
                systemNotice.setPublishTime(date);
            }
            systemNotice.setPublishStatus(publishStatus);
            systemNotice.setNoticeContent(systemNoticeRequest.getNoticeContent());
            systemNotice.setUpdatedAt(date);
        }
        try {
            systemNoticeRepository.save(systemNotice);
        } catch (Exception e) {
            logger.error("保存系统广播异常：{}",JSONObject.toJSON(e));
        }
        if(PublishStatus.PUBLISHING.equals(publishStatus)){
            CompletableFuture.runAsync(()->{
                Map<Object, Object> mapUsers = jacksonObjectRedisTemplate.opsForHash().entries(Constants.USER_NOTICE_REDIS);
                mapUsers.forEach((key, value) -> {
                    if (value != null) {
                        Map<String, String> map = (Map<String, String>) jacksonObjectRedisTemplate.opsForHash().get(Constants.USER_NOTICE_REDIS, String.valueOf(key));
                        //已发布
                        map.put("isPublish","false");
                        //在线
                        map.put("onLine","true");
                        jacksonObjectRedisTemplate.opsForHash().put(Constants.USER_NOTICE_REDIS, String.valueOf(key), map);
                    }
                });
            });
        }
    }

    public void updateSystemNoticeStatus(Long id, PublishStatus publishStatus, UserModel userModel){
        Optional<SystemNotice> byId = systemNoticeRepository.findById(id);
        if (!byId.isPresent()){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"广播不存在");
        }
        Date nowDate = ZwDateUtil.getNowDateTime();
        SystemNotice systemNotice = byId.get();
        Date noticeDueTime = systemNotice.getNoticeDueTime();
        if(PublishStatus.PUBLISHING.equals(publishStatus)){
            if(noticeDueTime.before(nowDate)){
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE,"到期日期不能小于当前时间");
            }
        }
        systemNotice.setUpdateId(userModel.getUserId());
        systemNotice.setUpdateRealName(userModel.getRealName());
        systemNotice.setPublishStatus(publishStatus);
        systemNotice.setPublishTime(nowDate);
        systemNotice.setUpdatedAt(nowDate);
        if(PublishStatus.INVALID.equals(publishStatus)){
            systemNotice.setNoticeDueTime(nowDate);
        }
        systemNoticeRepository.save(systemNotice);
        this.sendMessageToWeb(userModel.getUserId(),publishStatus);
    }

    public Page<SystemNoticeResponse> getSystemNotice(SystemNoticeQueryReq req, Pageable pageable){
        BooleanBuilder booleanBuilder = new BooleanBuilder();
        booleanBuilder.and(QSystemNotice.systemNotice.isDelete.eq(0));
        if(req.getId() != null){
            booleanBuilder.and(QSystemNotice.systemNotice.id.eq(req.getId()));
        }
        if(!StringUtils.isEmpty(req.getNoticeContent())){
            booleanBuilder.and(QSystemNotice.systemNotice.noticeContent.contains(req.getNoticeContent().trim()));
        }
        if(!StringUtils.isEmpty(req.getPublishStatus())){
            booleanBuilder.and(QSystemNotice.systemNotice.publishStatus.eq(req.getPublishStatus()));
        }
        if(req.getBeginTime() != null && req.getEndTime() != null){
            booleanBuilder.and(QSystemNotice.systemNotice.updatedAt.between(req.getBeginTime(),req.getEndTime()));
        }
        Sort sort = new Sort(Sort.Direction.DESC, "updatedAt");
        pageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        Page<SystemNotice> search = systemNoticeRepository.findAll(booleanBuilder, pageable);
        Type type = new TypeToken<List<SystemNoticeResponse>>() {}.getType();
        List<SystemNoticeResponse> systemNoticeResponseList = modelMapper.map(search.getContent(), type);
        return new PageImpl<>(systemNoticeResponseList, search.getPageable(), search.getTotalElements());
    }

    public void sendMessageToWeb(Long userId,PublishStatus publishStatus){
        if(PublishStatus.PUBLISHING.equals(publishStatus)){
            logger.info("开启线程发送消息，发送的用户ID[{}]", userId);
            new Thread(() -> {
                try {
                    BooleanBuilder booleanBuilder = new BooleanBuilder();
                    booleanBuilder.and(QSystemNotice.systemNotice.publishStatus.eq(PublishStatus.PUBLISHING))
                            .and(QSystemNotice.systemNotice.noticeDueTime.after(new Date()));
                    Sort sort = new Sort(Sort.Direction.DESC, "createdAt");
                    Iterable<SystemNotice> all = systemNoticeRepository.findAll(booleanBuilder);
                    Iterator<SystemNotice> iterator = all.iterator();
                    List<SystemNoticeWebScoketRes> list = new ArrayList<>();
                    while (iterator.hasNext()){
                        SystemNoticeWebScoketRes res = new SystemNoticeWebScoketRes();
                        SystemNotice next = iterator.next();
                        res.setId(next.getId());
                        res.setNoticeContent(next.getNoticeContent());
                        list.add(res);
                    }
                    WebSocketMessage webSocketMessage = new WebSocketMessage();
                    webSocketMessage.setData(list);
                    webSocketMessage.setMessageType(MessageType.SYSTEM_NOTICE);
                    webSocketService.sendMessageToAll(webSocketMessage);
                    logger.info("消息发送完毕，线程[{}]结束", Thread.currentThread().getId());
                } catch (Exception e) {
                    logger.error("组装消息体异常：{}",JSONObject.toJSON(e));
                }
            }).start();
        }
    }
}
