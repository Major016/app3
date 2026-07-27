package cn.caijiajia.collectionchannel.application.service.log.bpo;

import cn.caijiajia.collectionchannel.application.service.log.LogStrategy;
import cn.caijiajia.collectionchannel.dto.req.log.LoginLogPageReq;
import cn.caijiajia.collectionchannel.dto.resp.log.LoginLogPageResp;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


/**
 * 日志-Bpo模式
 *
 * @author duanchengmin
 */
@Service
public class BpoLogStrategy extends LogStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.BPO;
    }

    @Override
    public LoginLogPageResp getLoginLogList(LoginLogPageReq loginLogPageReq) {
        //你我贷无登录信息
        LoginLogPageResp loginLogPageResp = new LoginLogPageResp();
        loginLogPageResp.initEmptyPage();
        return loginLogPageResp;
    }
}
