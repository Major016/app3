package cn.caijiajia.aresplus.application.service.caseinfo;

import cn.caijiajia.aresplus.application.converter.caseInfo.CaseScreenAssistConverter;
import cn.caijiajia.aresplus.application.service.EncryptService;
import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.domain.bo.CaseScreenAssistInitMsg;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.common.PageResponse;
import cn.caijiajia.aresplus.dto.enums.CallTypeEnum;
import cn.caijiajia.aresplus.dto.enums.RedisLockKey;
import cn.caijiajia.aresplus.dto.enums.ScreenAssistChannel;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseScreenAssistAuthReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseScreenAssistCallIdCheckReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseScreenAssistCreateReq;
import cn.caijiajia.aresplus.dto.req.caseinfo.CaseScreenAssistRecordListReq;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseScreenAssistCallIdCheckResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseScreenAssistCreateResp;
import cn.caijiajia.aresplus.dto.resp.caseinfo.CaseScreenAssistRecordListResp;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCallRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCaseInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcScreenAssistRecordMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCallRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcScreenAssistRecord;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.copilot.common.coordination.model.resp.CoordinationSessionResp;
import cn.caijiajia.copilot.feignclient.CoordinationSessionFeignClient;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.redis.client.DistributedLock;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 同屏辅助
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CaseScreenAssistService {
    @Resource
    private PlcScreenAssistRecordMapper plcScreenAssistRecordMapper;
    @Resource
    private PlcCaseInfoMapper plcCaseInfoMapper;
    @Resource
    private PlcCallRecordMapper plcCallRecordMapper;
    @Resource
    private CaseScreenAssistConverter caseScreenAssistConverter;
    @Resource
    private CoordinationSessionFeignClient coordinationSessionFeignClient;
    @Resource
    private EncryptService encryptService;
    @Resource
    private DistributedLock distributedLock;
    @Resource
    private PlcUserMapper plcUserMapper;

    /**
     * 同屏辅助权限校验
     *
     * @param req req
     * @return CaseScreenAssistAuthResp
     */
    public boolean authScreenAssist(@Valid CaseScreenAssistAuthReq req) {
        // 解析参数
        Map<String, Object> variables = req.getVariables();
        // 同屏辅助流水Id
        Object screenAssistRecordIdEnObj = variables.get("screenAssistRecordIdEn");
        if (screenAssistRecordIdEnObj == null) {
            // 越权
            return false;
        }
        // 解密同屏辅助流水Id
        String screenAssistRecordIdEn = screenAssistRecordIdEnObj.toString();
        Long screenAssistRecordId = encryptService.decrypt(screenAssistRecordIdEn);
        if (screenAssistRecordId == null) {
            // 越权
            return false;
        }
        // 查询数据
        PlcScreenAssistRecord plcScreenAssistRecord = plcScreenAssistRecordMapper.selectByPrimaryKey(screenAssistRecordId);
        if (plcScreenAssistRecord == null) {
            log.info("screenAssistRecordId not exist,id:{}", screenAssistRecordId);
            // 越权
            return false;
        }
        // 校验发起人是否一致
        String helpId = req.getHelpId();
        Long applyUserId = plcScreenAssistRecord.getApplyUserId();
        if (!helpId.equals(applyUserId.toString())) {
            log.debug("helpId not equal applyUserId,helpId:{},applyUserId:{}", helpId, applyUserId);
            // 越权
            return false;
        }
        // 校验案件是否一致
        String uid = req.getUid();
        if (!uid.equals(plcScreenAssistRecord.getUid())) {
            log.debug("uid equal plcScreenAssistRecord.uid,uid:{},plcScreenAssistRecord.uid:{}", uid, plcScreenAssistRecord.getUid());
            // 越权
            return false;
        }
        return true;
    }

    /**
     * 尝试记录同屏辅助流水
     *
     * @param req req
     * @return CaseScreenAssistCreateResp
     */
    public CaseScreenAssistCreateResp tryCreateScreenAssistRecord(CaseScreenAssistCreateReq req) {
        Long userId = req.getUserId();
        // 锁key
        String key = RedisLockKey.SCREEN_ASSIST_CREATE.getCode() + userId;
        // 加锁
        boolean isLock = distributedLock.tryLock(key);
        if (isLock) {
            try {
                // 处理业务
                return this.createScreenAssistRecord(req);
            } catch (CjjException e) {
                throw e;
            } catch (Exception e) {
                log.error("createScreenAssistRecord error,req:{}", req, e);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "发起同屏辅助失败，请稍后重试！");
            } finally {
                distributedLock.unlock(key);
            }
        }
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.BUSY_OPERATION_MSG);
    }

    /**
     * 记录同屏辅助流水
     *
     * @param req req
     * @return CaseScreenAssistCreateResp
     */
    public CaseScreenAssistCreateResp createScreenAssistRecord(CaseScreenAssistCreateReq req) {
        // 当前客户
        String caseNumber = req.getCaseNumber();
        // 案件
        CaseInfo caseInfo = plcCaseInfoMapper.selectByCaseNumber(caseNumber);
        if (caseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "该客户号不存在，请稍后重试！");
        }
        String uid = caseInfo.getUid();
        // 当前用户
        Long userId = req.getUserId();
        // 租户
        String selectTenantCode = req.getSelectTenantCode();
        // 当前呼叫
        String callId = req.getCallId();
        // 记录同屏辅助流水
        PlcScreenAssistRecord plcScreenAssistRecord = new PlcScreenAssistRecord();
        plcScreenAssistRecord.setCallId(callId);
        // 话务流水
        PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callId);
        Long contId = null;
        if (plcCallRecord != null) {
            contId = plcCallRecord.getContId();
            plcScreenAssistRecord.setCallType(plcCallRecord.getCallType());
            plcScreenAssistRecord.setContId(contId);
            plcScreenAssistRecord.setContName(plcCallRecord.getContName());
        }
        plcScreenAssistRecord.setUid(caseInfo.getUid());
        plcScreenAssistRecord.setCaseNumber(caseNumber);
        plcScreenAssistRecord.setApplyUserId(userId);
        plcScreenAssistRecord.setApplyTime(new Date());
        plcScreenAssistRecord.setTenantCode(selectTenantCode);
        int row = plcScreenAssistRecordMapper.insertSelective(plcScreenAssistRecord);
        Long screenAssistRecordId = plcScreenAssistRecord.getId();
        log.debug("add screen assist record,screenAssistRecordId:{},row:{}", screenAssistRecordId, row);
        // 组装参数
        CaseScreenAssistCreateResp resp = new CaseScreenAssistCreateResp();
        resp.setChannel(ScreenAssistChannel.COLLECTION.getChannel());
        resp.setUid(uid);
        // 联系人Id
        resp.setContId(contId);
        resp.setHelperId(String.valueOf(userId));
        // 话务流水Id
        resp.setCallId(callId);
        // 加密
        String screenAssistRecordIdEn = encryptService.encrypt(screenAssistRecordId);
        // 同屏辅助流水Id
        resp.setScreenAssistRecordIdEn(screenAssistRecordIdEn);
        return resp;
    }

    /**
     * 同屏辅助回调
     *
     * @param caseScreenAssistInitMsg caseScreenAssistInitMsg
     */
    public void callbackScreenAssistRecord(CaseScreenAssistInitMsg caseScreenAssistInitMsg) {
        Map<String, Object> variables = caseScreenAssistInitMsg.getVariables();
        if (variables == null) {
            // 参数不存在
            log.debug("variables is null");
            return;
        }
        // 同屏辅助流水Id
        Object screenAssistRecordIdEnObj = variables.get("screenAssistRecordIdEn");
        if (screenAssistRecordIdEnObj == null) {
            // 参数不存在
            log.debug("screenAssistRecordIdEn is null");
            return;
        }
        // 解密同屏辅助流水Id
        String screenAssistRecordIdEn = screenAssistRecordIdEnObj.toString();
        Long screenAssistRecordId = encryptService.decrypt(screenAssistRecordIdEn);
        if (screenAssistRecordId == null) {
            // 参数不存在
            log.info("screenAssistRecordIdEn decrypt error,screenAssistRecordIdEn:{}", screenAssistRecordIdEn);
            return;
        }
        // 查询同屏辅助流水
        PlcScreenAssistRecord plcScreenAssistRecord = plcScreenAssistRecordMapper.selectByPrimaryKey(screenAssistRecordId);
        if (plcScreenAssistRecord == null) {
            log.info("screen assist record is null,screenAssistRecordId:{}", screenAssistRecordId);
            return;
        }
        PlcScreenAssistRecord updataPlcScreenAssistRecord = new PlcScreenAssistRecord();
        // 主键
        updataPlcScreenAssistRecord.setId(screenAssistRecordId);
        // 记录会话Id
        String sessionId = caseScreenAssistInitMsg.getSessionId();
        // 更新话务信息(补偿更新)
        String callId = plcScreenAssistRecord.getCallId();
        PlcCallRecord plcCallRecord = plcCallRecordMapper.selectByCallId(callId);
        if (plcCallRecord != null) {
            updataPlcScreenAssistRecord.setCallType(plcCallRecord.getCallType());
            updataPlcScreenAssistRecord.setContId(plcCallRecord.getContId());
            updataPlcScreenAssistRecord.setContName(plcCallRecord.getContName());
        }
        updataPlcScreenAssistRecord.setSessionId(sessionId);
        int row = plcScreenAssistRecordMapper.updateByPrimaryKeySelective(updataPlcScreenAssistRecord);
        log.info("update screen assist record,id:{},row:{}", screenAssistRecordId, row);
    }

    /**
     * callId下同屏辅助流水校验
     *
     * @param req req
     * @return CaseScreenAssistCallIdCheckResp
     */
    public CaseScreenAssistCallIdCheckResp checkCallIdHasScreenAssist(CaseScreenAssistCallIdCheckReq req) {
        List<String> callIdList = req.getCallIdList();
        // 查询同屏辅助流水
        List<String> dbExistsCallIdList = plcScreenAssistRecordMapper.selectCallIdByCallId(callIdList);
        // 组装返回
        CaseScreenAssistCallIdCheckResp resp = new CaseScreenAssistCallIdCheckResp();
        resp.setCallIdList(dbExistsCallIdList);
        return resp;
    }

    /**
     * callId下同屏辅助流水校验
     *
     * @param callIdList callIdList
     * @return List<String>
     */
    public List<String> checkCallIdHasScreenAssist(List<String> callIdList) {
        // 查询同屏辅助流水
        return plcScreenAssistRecordMapper.selectCallIdByCallId(callIdList);
    }

    /**
     * 同屏辅助流水列表
     *
     * @param req req
     * @return PageResponse<CaseScreenAssistRecordListResp>
     */
    public PageResponse<CaseScreenAssistRecordListResp> listScreenAssistRecord(CaseScreenAssistRecordListReq req) {
        String caseNumber = req.getCaseNumber();
        String callId = req.getCallId();
        try (Page<Object> page = PageHelper.startPage(req.getPage(), req.getSize())) {
            // 查询同屏辅助流水
            List<PlcScreenAssistRecord> list = plcScreenAssistRecordMapper.selectByCaseNumberAndCallId(caseNumber, callId);
            if (CollectionUtils.isEmpty(list)) {
                return PageResponse.empty();
            }
            // 获取会话Id
            List<String> sessionIdList = new ArrayList<>();
            // 获取用户Id
            List<Long> userIdList = new ArrayList<>();
            list.forEach(item -> {
                sessionIdList.add(item.getSessionId());
                userIdList.add(item.getApplyUserId());
            });
            // 补充当页额外字段
            Map<String, List<CoordinationSessionResp>> extraScreenAssistRecordMap = this.getExtraScreenAssistRecord(sessionIdList);
            // 获取发起人
            List<PlcUser> userList = plcUserMapper.selectRealNameByUserId(userIdList);
            Map<Long, String> idAndRealNameMap = userList.stream()
                    .collect(Collectors.toMap(PlcUser::getId, PlcUser::getRealName, (v1, v2) -> v1));
            // 转化
            List<CaseScreenAssistRecordListResp> respList = list.stream().map(item -> {
                // 转化
                CaseScreenAssistRecordListResp resp = caseScreenAssistConverter.toCaseScreenAssistRecordListResp(item);
                // 发起人
                Long applyUserId = item.getApplyUserId();
                resp.setApplyName(idAndRealNameMap.get(applyUserId));
                // 话务场景
                Integer callType = item.getCallType();
                CallTypeEnum callTypeEnum = CallTypeEnum.getByCode(String.valueOf(callType));
                if (callTypeEnum != null) {
                    resp.setCallTypeDesc(callTypeEnum.getDesc());
                }
                // 补充当页额外字段
                List<CoordinationSessionResp> extraList = extraScreenAssistRecordMap.get(item.getSessionId());
                if (CollectionUtils.isNotEmpty(extraList)) {
                    CoordinationSessionResp coordinationSessionResp = extraList.get(0);
                    Long clientStartTime = coordinationSessionResp.getClientStartTime();
                    Long clientEndTime = coordinationSessionResp.getClientEndTime();
                    // 会话时长
                    if (clientStartTime != null && clientEndTime != null) {
                        resp.setTime(DateUtils.minutesBt(clientEndTime, clientStartTime));
                    }
                    resp.setResult(coordinationSessionResp.getResult());
                }
                return resp;
            }).collect(Collectors.toList());
            return PageResponse.of(respList, page.getTotal(), page.getPages());
        }
    }

    /**
     * 补充当页额外字段
     *
     * @param sessionIdList sessionIdList
     * @return Map<String, List < CoordinationSessionResp>>
     */
    private Map<String, List<CoordinationSessionResp>> getExtraScreenAssistRecord(List<String> sessionIdList) {
        // 查询
        cn.caijiajia.copilot.common.model.Page<CoordinationSessionResp> coordinationSessionRespPage = coordinationSessionFeignClient.getSessions(null, ScreenAssistChannel.COLLECTION.getChannel(),
                sessionIdList, null, null, sessionIdList.size(), 1, null);
        if (coordinationSessionRespPage == null) {
            return new HashMap<>();
        }
        // 组装返回
        List<CoordinationSessionResp> coordinationSessionRespList = coordinationSessionRespPage.getList();
        if (CollectionUtils.isEmpty(coordinationSessionRespList)) {
            return new HashMap<>();
        }
        return coordinationSessionRespList.stream().collect(Collectors.groupingBy(CoordinationSessionResp::getSessionId));
    }

}