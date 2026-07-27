package cn.caijiajia.collectionchannel.application.service.log.shuhe;

import cn.caijiajia.collectionchannel.application.service.log.LogStrategy;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.CollectionFeignClient;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.resp.LoginLogInfoResp;
import cn.caijiajia.collectionchannel.application.service.person.shuhe.feginclient.vo.LoginLogInfoVO;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.dto.req.log.LoginLogPageReq;
import cn.caijiajia.collectionchannel.dto.resp.log.LoginLogPageResp;
import cn.caijiajia.collectionchannel.dto.vo.log.LoginLogVO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 日志-数禾
 *
 * @author shijianpeng
 */
@Service
public class ShuHeLogStrategy extends LogStrategy {
    @Resource
    private CollectionFeignClient collectionFeignClient;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.SHU_HE;
    }

    @Override
    public LoginLogPageResp getLoginLogList(LoginLogPageReq loginLogPageReq) {
        String uid = loginLogPageReq.getUid();
        String clientIp = loginLogPageReq.getClientIp();
        String userName = loginLogPageReq.getUserName();
        Integer pageNum = loginLogPageReq.getPageNum();
        Integer pageSize = loginLogPageReq.getPageSize();
        String sortOrder = loginLogPageReq.getSortOrder();
        LoginLogInfoResp loginLogInfoResp = collectionFeignClient.getLoginLogList(uid, userName, clientIp, pageNum, pageSize, sortOrder);
        LoginLogPageResp loginLogPageResp = LoginLogPageResp.success(new LoginLogPageResp());
        if (loginLogInfoResp == null || CollectionUtils.isEmpty(loginLogInfoResp.getData())) {
            loginLogPageResp.initEmptyPage();
            return loginLogPageResp;
        }
        List<LoginLogInfoVO> data = loginLogInfoResp.getData();
        List<LoginLogVO> loginLogVOList = data.stream().map(this::assembleLoginLog).collect(Collectors.toList());
        loginLogPageResp.setTotal((long) loginLogVOList.size());
        loginLogPageResp.setPageNum(loginLogPageReq.getPageNum());
        loginLogPageResp.setPageSize(loginLogPageReq.getPageSize());
        loginLogPageResp.setData(loginLogVOList);
        return loginLogPageResp;
    }

    /**
     * 组装登陆日志
     *
     * @param loginLogInfoVO loginLogInfoVO
     * @return LoginLogVO LoginLogVO
     */
    private LoginLogVO assembleLoginLog(LoginLogInfoVO loginLogInfoVO) {
        LoginLogVO loginLogVO = new LoginLogVO();
        loginLogVO.setUid(loginLogInfoVO.getUid());
        loginLogVO.setRcdTim(loginLogInfoVO.getRcdTim());
        loginLogVO.setLbsAdr1m(loginLogInfoVO.getLbsAdr1m());
        loginLogVO.setFstTim(loginLogInfoVO.getFstTim());
        loginLogVO.setEndTim(loginLogInfoVO.getEndTim());
        loginLogVO.setBotAppLbs(loginLogInfoVO.getBotAppLbs());
        loginLogVO.setCntLbs(loginLogInfoVO.getCntLbs());
        loginLogVO.setCntLad1m(loginLogInfoVO.getCntLad1m());
        loginLogVO.setIsLndPge(loginLogInfoVO.getIsLndPge());
        loginLogVO.setIsRepPge(loginLogInfoVO.getIsRepPge());
        return loginLogVO;
    }
}
