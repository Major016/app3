package cn.caijiajia.aresplus.application.service.personmgm;

import cn.caijiajia.aresplus.application.repository.user.UserFieldRepository;
import cn.caijiajia.aresplus.application.repository.user.UserRepository;
import cn.caijiajia.aresplus.dto.enums.personmgm.ItemCodeEnum;
import cn.caijiajia.aresplus.infrastructure.mapper.PersonManagementUserInfoMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementTask;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementTaskExecution;
import cn.caijiajia.aresplus.infrastructure.pojo.PersonManagementUserInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.util.StringUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2023/7/4
 */
@Service
@Slf4j
public class PersonChangeService {
    @Resource
    private PersonManagementUserInfoMapper personManagementUserInfoMapper;
    @Resource
    private UserRepository userRepository;
    @Resource
    private UserFieldRepository userFieldRepository;
    @Resource
    private ModelMapper modelMapper;

    public void personModuleInfoChange(PersonManagementTask task, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Long> userIds) {
        personManagementUserInfoMapper.deleteByTaskId(task.getId());
        //先处理递补人
        if (Objects.nonNull(task.getReplaceUserId())) {
            replaceModuleInfoChange(task, personManagementTaskExecutions, userIds);
        }
        primaryModuleInfoChange(task, personManagementTaskExecutions, userIds);
    }

    public void primaryModuleInfoChange(PersonManagementTask task, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Long> userIds) {
        String module = null;
        String userType = null;
        boolean changeAdmin = false;
        short admin = 0;
        if (CollectionUtils.isEmpty(userIds)) {
            log.error("userIds为空");
            return;
        }
        List<PersonManagementTaskExecution> moduleExecutionList = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.PERSON_INFO_MODEL.name())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(moduleExecutionList)) {
            JSONObject moduleExecuteValue = JSON.parseObject(moduleExecutionList.get(0).getExecuteValue());
            module = moduleExecuteValue.getString("value");
        }
        List<PersonManagementTaskExecution> adminExecutionList = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.PERSON_INFO_ADMIN.name())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(adminExecutionList)) {
            JSONObject adminExecuteValue = JSON.parseObject(adminExecutionList.get(0).getExecuteValue());
            String value = adminExecuteValue.getString("value");
            if (StringUtil.isNotEmpty(value)) {
                changeAdmin = true;
                if ("OPEN".equals(value)) {
                    admin = 1;
                } else {
                    admin = 0;
                }
            }
        }
        List<PersonManagementTaskExecution> personTypeExecutionList = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.PERSON_INFO_TYPE.name())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(personTypeExecutionList)) {
            JSONObject personTypeExecuteValue = JSON.parseObject(personTypeExecutionList.get(0).getExecuteValue());
            userType = personTypeExecuteValue.getString("value");
        }

        for (Long userId : userIds) {
            PlcUser user = userRepository.findById(userId);
            if (Objects.isNull(user)) {
                log.error("无效用户：{}",userId);
                continue;
            }
            PersonManagementUserInfo personManagementUserInfo = modelMapper.map(user, PersonManagementUserInfo.class);
            personManagementUserInfo.setId(null);
            personManagementUserInfo.setTaskId(task.getId());
            personManagementUserInfo.setUserId(userId);
            List<String> moduleByUserIds = userFieldRepository.findModuleByUserIds(Lists.newArrayList(userId));
            if (!CollectionUtils.isEmpty(moduleByUserIds)) {
                personManagementUserInfo.setModule(moduleByUserIds.get(0));
            }
            if (Objects.nonNull(module)) {
                personManagementUserInfo.setModule(module);
            }
            if (Objects.nonNull(userType)) {
                personManagementUserInfo.setUserType(userType);
            }
            if (changeAdmin) {
                personManagementUserInfo.setIsAdmin(admin);
            }
            personManagementUserInfoMapper.insertSelective(personManagementUserInfo);

        }

    }

    public void replaceModuleInfoChange(PersonManagementTask task, List<PersonManagementTaskExecution> personManagementTaskExecutions, List<Long> userIds) {
        PlcUser replaceUser = userRepository.findById(task.getReplaceUserId());
        if (Objects.isNull(replaceUser)) {
            log.error("replaceUser为空");
            return;
        }
        PersonManagementUserInfo personManagementUserInfo = modelMapper.map(replaceUser, PersonManagementUserInfo.class);
        personManagementUserInfo.setId(null);
        personManagementUserInfo.setTaskId(task.getId());
        personManagementUserInfo.setUserId(replaceUser.getId());
        List<String> originModules = userFieldRepository.findModuleByUserIds(Lists.newArrayList(task.getReplaceUserId()));
        if (!CollectionUtils.isEmpty(originModules)) {
            personManagementUserInfo.setModule(originModules.get(0));
        }
        Long primaryUserId = userIds.get(0);

        List<PersonManagementTaskExecution> replaceModuleExecutionList = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.REPLACE_MODLE_SWITCH.name())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(replaceModuleExecutionList)) {
            List<String> moduleByUserIds = userFieldRepository.findModuleByUserIds(Lists.newArrayList(primaryUserId));
            if (!CollectionUtils.isEmpty(moduleByUserIds)) {
                personManagementUserInfo.setModule(moduleByUserIds.get(0));
            }
        }
        PlcUser primaryUser = userRepository.findById(primaryUserId);
        List<PersonManagementTaskExecution> replaceAdminExecutionList = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.REPLACE_ADMIN_SWITCH.name())).collect(Collectors.toList());
        List<PersonManagementTaskExecution> replaceUserTypeExecutionList = personManagementTaskExecutions.stream().filter(i -> i.getItemCode().equals(ItemCodeEnum.REPLACE_PERSON_TYPE_SWITCH.name())).collect(Collectors.toList());

        if (Objects.nonNull(primaryUser) && !CollectionUtils.isEmpty(replaceAdminExecutionList)) {
            personManagementUserInfo.setIsAdmin(primaryUser.getIsAdmin());
        }
        if (Objects.nonNull(primaryUser) && !CollectionUtils.isEmpty(replaceUserTypeExecutionList) && StringUtils.isNotBlank(primaryUser.getUserType())) {
            personManagementUserInfo.setUserType(primaryUser.getUserType());
        }
        personManagementUserInfoMapper.insertSelective(personManagementUserInfo);
    }

}
