package cn.fintecher.fplms.service.service;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.entity.managentment.SystemLoginLog;
import cn.fintecher.fplms.service.auth.AuthRedisComponent;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.repository.SystemLoginLogRepository;
import cn.fintecher.fplms.service.service.enums.LoginStatus;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 系统日志
 *
 * @author shijianpeng
 */
@Service
public class SystemLogService {
    @Resource
    private SystemLoginLogRepository systemLoginLogRepository;

    @Autowired
    private AuthRedisComponent authRedisComponent;

    @Autowired
    private Configs configs;
    /**
     * 记录日志-当登陆时
     *
     * @param userModel     user
     * @param clientIp      clientIp
     * @param remark        备注
     * @param failureReason 失败原因
     */
    public void saveLoginLogWhenLogin(UserModel userModel, String clientIp, String remark, String failureReason,String caseNumber) {
        Date now = new Date();
        SystemLoginLog systemLoginLog = new SystemLoginLog();
        systemLoginLog.setClientIp(clientIp);
        systemLoginLog.setCaseNumber(caseNumber);
        systemLoginLog.setLoginStatus(LoginStatus.SUC.getCode());
        systemLoginLog.setOperateTime(now);
        systemLoginLog.setRemark(remark);
        systemLoginLog.setFailureReason(failureReason);
        systemLoginLog.setCreatedAt(now);
        systemLoginLog.setUpdatedAt(now);
        systemLoginLog.setOperator(userModel.getUserName());
        systemLoginLogRepository.save(systemLoginLog);
    }

    public Long getSessionExpireTime(HttpServletRequest request) {
        String accessToken = request.getHeader(Constants.USER_TOKEN);
        //请求没有token
        if (StringUtils.isBlank(accessToken)) {
            return -1l;
        }
        Long redisTime = authRedisComponent.getDataTimeByRedis(Constants.USER_ID_REDIS + accessToken);
        //redis key不存在
        if(redisTime == -2l) {
            return 0l;
        }
        Long configTime = configs.getAresSessionLogoutTime();
        Long logoutTime = redisTime - configTime;
        //剩余时间-配置时间<=0
        if (logoutTime <= 0l) {
            return 0l;
        }
        return logoutTime;
    }
}
