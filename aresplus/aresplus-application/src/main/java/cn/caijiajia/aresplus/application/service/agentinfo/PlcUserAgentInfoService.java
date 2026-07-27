package cn.caijiajia.aresplus.application.service.agentinfo;

import cn.caijiajia.aresplus.application.dao.PlcAgentServiceDao;
import cn.caijiajia.aresplus.application.dao.PlcUserAgentInfoDao;
import cn.caijiajia.aresplus.domain.vo.UserAgentInfoVo;
import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.CallServiceType;
import cn.caijiajia.aresplus.dto.enums.DeleteStatus;
import cn.caijiajia.aresplus.dto.enums.ProfessionalStatus;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.dto.req.agentinfo.GetAllUserListRequest;
import cn.caijiajia.aresplus.dto.resp.agentinfo.UserAgentInfoResponse;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcAgentServiceMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserAgentInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.CaseInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcAgentService;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUserAgentInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * The type Plc user agent info service.
 */
@Service
public class PlcUserAgentInfoService {
    @Autowired
    private PlcUserAgentInfoMapper plcUserAgentInfoMapper;
    @Autowired
    private PlcUserAgentInfoDao plcUserAgentInfoDao;

    @Autowired
    private PlcAgentServiceMapper plcAgentServiceMapper;

    @Autowired
    private PlcAgentServiceDao plcAgentServiceDao;

    @Autowired
    private PlcUserMapper plcUserMapper;

    /**
     * Gets all user list.
     *
     * @param req the req
     * @return the all user list
     */
    public UserAgentInfoResponse getAllUserList(GetAllUserListRequest req) {
        if (CollectionUtils.isNotEmpty(req.getAccountIds()) && req.getAccountIds().size() > 500) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "超出最大限制500条!");
        }
        UserAgentInfoResponse userAgentInfoResponse = new UserAgentInfoResponse();
        Page<CaseInfo> page = PageHelper.startPage(req.getPage(), req.getSize());
        List<UserAgentInfoVo> userAgentInfos = plcUserAgentInfoMapper.getAllUserList(req.getRealName(), req.getUserName(), req.getAccountId(), req.getUserNames(), req.getAccountIds());
        userAgentInfoResponse.setContent(userAgentInfos);
        userAgentInfoResponse.setTotalElements(page.getTotal());
        return userAgentInfoResponse;
    }

    /**
     * Batch allocation.
     *
     * @param userNames the user names
     * @param userModel the user model
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchAllocation(List<String> userNames, UserModel userModel) {
        StringJoiner stringJoiner = new StringJoiner("、");
        Map<String, Long> userNameMap = userNames.stream().collect(Collectors.groupingBy(item -> item, Collectors.counting()));
        List<String> duplicateNserNames = userNameMap.keySet().stream().filter(key -> userNameMap.get(key) > 1).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(duplicateNserNames)) {
            duplicateNserNames.forEach(v -> stringJoiner.add("用户名" + v + "重复"));
        }
        List<PlcAgentService> plcAgentServices = plcAgentServiceDao.findByCallServiceAndIsUser(CallServiceType.DUYAN.name(), 0);
        if (CollectionUtils.isEmpty(plcAgentServices)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有可分配的度言账号!");
        }
        Condition<PlcUser> condition = new Condition<>(PlcUser.class);
        condition.and().andEqual(PlcUser::getUserStatus, ProfessionalStatus.ONTHEJOB.name()).andIn(PlcUser::getUserName, userNames);
        List<PlcUser> users = plcUserMapper.findAllByCondition(condition);
        Map<Long, PlcUser> userMap = users.stream().collect(Collectors.toMap(PlcUser::getId, v -> v));
        List<Long> ids = users.stream().map(PlcUser::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(userNames)) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "请输入用户名!");
        }
        if (userNames.size() > 200) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "至多支持200条记录，请重新填写");
        }

        if (userNames.size() > plcAgentServices.size()) {
            stringJoiner.add("当前度言账号不足，剩余" + plcAgentServices.size() + "个");
        }
        if (CollectionUtils.isNotEmpty(ids)) {
            List<PlcUserAgentInfo> userAgentInfos = plcUserAgentInfoDao.findByDeleteStatusAndUserIdIn(0, ids);
            if (CollectionUtils.isNotEmpty(userAgentInfos)) {
                userAgentInfos.forEach(v -> stringJoiner.add("用户" + userMap.get(v.getUserId()).getUserName() + "已分配度言账号"));
            }
        }
        if (userNames.size() != users.size()) {
            List<String> userNamesDB = users.stream().map(PlcUser::getUserName).collect(Collectors.toList());
            userNames.removeAll(userNamesDB);
            userNames.forEach(v -> stringJoiner.add("未找到用户名" + v));
        }

        if(stringJoiner.length() > 0){
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, stringJoiner.toString() + "!");
        }
        List<PlcUserAgentInfo> insertUserAgentInfos = Lists.newArrayList();
        List<Long> agentServicesIds = Lists.newArrayList();
        Date now = new Date();
        for (int i = 0; i < userNames.size(); i++) {
            PlcUser user = users.get(i);
            PlcAgentService plcAgentService = plcAgentServices.get(i);
            PlcUserAgentInfo plcUserAgentInfo = new PlcUserAgentInfo();
            plcUserAgentInfo.setUserId(user.getId());
            plcUserAgentInfo.setCallService(CallServiceType.DUYAN.name());
            plcUserAgentInfo.setAccountId(plcAgentService.getAccountId());
            plcUserAgentInfo.setAgentExt(plcAgentService.getAgentExt());
            plcUserAgentInfo.setCreatedAt(now);
            plcUserAgentInfo.setCreatedId(userModel.getUserId());
            plcUserAgentInfo.setCreatedRealName(userModel.getRealName());
            plcUserAgentInfo.setUpdatedAt(now);
            plcUserAgentInfo.setUpdatedId(userModel.getUserId());
            plcUserAgentInfo.setUpdatedRealName(userModel.getRealName());
            plcUserAgentInfo.setDeleteStatus(0);
            insertUserAgentInfos.add(plcUserAgentInfo);
            agentServicesIds.add(plcAgentService.getId());
        }
        plcUserAgentInfoMapper.saveAll(insertUserAgentInfos);
        PlcAgentService plcAgentService = new PlcAgentService();
        plcAgentService.setIsUse(1);
        plcAgentService.setUpdatedAt(now);
        Condition<PlcAgentService> agentServiceCondition = new Condition<>(PlcAgentService.class);
        agentServiceCondition.and().andIn(PlcAgentService::getId, agentServicesIds);
        plcAgentServiceMapper.update(plcAgentService, agentServiceCondition);
    }

    /**
     * Batch remove.
     *
     * @param userNames the user names
     * @param userModel the user model
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchRemove(List<String> userNames, UserModel userModel) {
        int size = userNames.size();
        StringJoiner stringJoiner = new StringJoiner("、");
        Map<String, Long> userNameMap = userNames.stream().collect(Collectors.groupingBy(item -> item, Collectors.counting()));
        List<String> duplicateNserNames = userNameMap.keySet().stream().filter(key -> userNameMap.get(key) > 1).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(duplicateNserNames)) {
            duplicateNserNames.forEach(v -> stringJoiner.add("用户名" + v + "重复"));
        }
        Condition<PlcUser> userCondition = new Condition<>(PlcUser.class);
        userCondition.and().andIn(PlcUser::getUserName, userNames);
        List<PlcUser> users = plcUserMapper.findAllByCondition(userCondition);
        List<Long> ids = users.stream().map(PlcUser::getId).collect(Collectors.toList());
        List<String> collect = users.stream().map(PlcUser::getUserName).collect(Collectors.toList());

        if (size > users.size()) {
            userNames.removeIf(v -> collect.contains(v));
            userNames.forEach(v -> stringJoiner.add("未找到用户名" + v));
        }
        List<PlcUserAgentInfo> userAgentInfos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(ids)) {
            userAgentInfos = plcUserAgentInfoDao.findByDeleteStatusAndUserIdIn(0, ids);
            if (size > userAgentInfos.size()) {
                List<Long> userIds = userAgentInfos.stream().map(PlcUserAgentInfo::getUserId).collect(Collectors.toList());
                users.removeIf(v -> userIds.contains(v.getId()));
                users.forEach(v -> stringJoiner.add("用户" + v.getUserName() + "未分配度言账号"));
            }
        }
        if (stringJoiner.length() > 0) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, stringJoiner + "！");
        }
        List<String> accountIds = userAgentInfos.stream().map(PlcUserAgentInfo::getAccountId).collect(Collectors.toList());
        List<Long> userAgentInfoIds = userAgentInfos.stream().map(PlcUserAgentInfo::getId).collect(Collectors.toList());
        List<PlcAgentService> agentServices = plcAgentServiceDao.findByAccountIdIn(accountIds);
        Date date = new Date();
        //失效供应商用户表
        PlcUserAgentInfo plcUserAgentInfo = new PlcUserAgentInfo();
        plcUserAgentInfo.setDeleteStatus(1);
        plcUserAgentInfo.setUpdatedAt(date);
        plcUserAgentInfo.setUpdatedId(userModel.getUserId());
        plcUserAgentInfo.setUpdatedRealName(userModel.getRealName());
        Condition<PlcUserAgentInfo> agentInfoCondition = new Condition<>(PlcUserAgentInfo.class);
        agentInfoCondition.and().andIn(PlcUserAgentInfo::getId, userAgentInfoIds);
        plcUserAgentInfoMapper.update(plcUserAgentInfo, agentInfoCondition);
        //回收账号
        List<Long> agentServicesIds = agentServices.stream().map(PlcAgentService::getId).collect(Collectors.toList());
        PlcAgentService plcAgentService = new PlcAgentService();
        plcAgentService.setIsUse(0);
        plcAgentService.setUpdatedAt(date);
        Condition<PlcAgentService> agentServiceCondition = new Condition<>(PlcAgentService.class);
        agentServiceCondition.and().andIn(PlcAgentService::getId, agentServicesIds);
        plcAgentServiceMapper.update(plcAgentService, agentServiceCondition);
    }

    /**
     * remove
     *
     * @param userId    userId
     * @param userModel userModel
     */
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long userId, UserModel userModel) {
        PlcUserAgentInfo plcUserAgentInfo = plcUserAgentInfoMapper.getByUserIdAndDeleteStatus(userId, DeleteStatus.NO.getCode());
        if (plcUserAgentInfo == null) {
            return;
        }
        PlcUserAgentInfo plcUserAgentInfoUpdate = new PlcUserAgentInfo();
        plcUserAgentInfoUpdate.setDeleteStatus(DeleteStatus.YES.getCode());
        plcUserAgentInfoUpdate.setUpdatedId(userModel.getUserId());
        plcUserAgentInfoUpdate.setUpdatedRealName(userModel.getRealName());
        Condition<PlcUserAgentInfo> agentInfoCondition = new Condition<>(PlcUserAgentInfo.class);
        agentInfoCondition.and().andEqual(PlcUserAgentInfo::getId, plcUserAgentInfo.getId());
        plcUserAgentInfoMapper.update(plcUserAgentInfoUpdate, agentInfoCondition);
        PlcAgentService plcAgentService = new PlcAgentService();
        plcAgentService.setIsUse(0);
        Condition<PlcAgentService> agentServiceCondition = new Condition<>(PlcAgentService.class);
        agentServiceCondition.and().andEqual(PlcAgentService::getAccountId, plcUserAgentInfo.getAccountId());
        plcAgentServiceMapper.update(plcAgentService, agentServiceCondition);
    }
}
