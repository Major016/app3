package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.entity.managentment.User;
import cn.fintecher.fplms.entity.managentment.UserChangeLog;
import cn.fintecher.fplms.entity.managentment.UserField;
import cn.fintecher.fplms.service.repository.UserChangeLogRepository;
import cn.fintecher.fplms.service.repository.UserFieldRepository;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class UserChangeLogService {
    private static final Logger logger = LoggerFactory.getLogger(UserChangeLogService.class);

    @Autowired
    private UserChangeLogRepository userChangeLogRepository;

    @Autowired
    private UserFieldRepository userFieldRepository;

    public void saveChangeLog(User user, Long preDeptId, Date preDeptChangeDate) {
        Date date = new Date();
        UserChangeLog userChangeLog = new UserChangeLog();
        BeanUtils.copyProperties(user, userChangeLog);
        userChangeLog.setId(null);
        userChangeLog.setUserId(user.getId());
        userChangeLog.setPreDeptId(preDeptId);
        userChangeLog.setPreDeptChangeDate(preDeptChangeDate);
        userChangeLog.setIsDelete(user.getIsDel());
        userChangeLog.setCreatedAt(date);
        userChangeLog.setUpdatedAt(date);
        List<UserField> fields = userFieldRepository.findByUserId(user.getId());
        if(!fields.isEmpty()){
            Map<String, String> collect = fields.stream()
                    .collect(Collectors.toMap(UserField::getFieldCode, f -> Optional.ofNullable(f.getFieldValue()).orElse(""),
                            (key1, key2) -> key2));
            userChangeLog.setDataInfo(JSONObject.toJSONString(collect));
        }
        logger.info("modifyUser-userChangeLog:{}", userChangeLog);
        userChangeLogRepository.save(userChangeLog);
    }
}
