package cn.caijiajia.collectionchannel.application.service.log;

import cn.caijiajia.collectionchannel.dto.req.log.LoginLogPageReq;
import cn.caijiajia.collectionchannel.dto.resp.log.LoginLogPageResp;

/**
 * 日志
 *
 * @author shijianpeng
 */
public interface Log {

    /**
     * 获取登陆日志
     *
     * @param loginLogPageReq req
     * @return LoginLogPageResp resp
     */
    LoginLogPageResp getLoginLogList(LoginLogPageReq loginLogPageReq);

}
