package cn.caijiajia.collectionchannel.application.service.log.zhongxin;

import cn.caijiajia.collectionchannel.application.service.log.LogStrategy;
import cn.caijiajia.collectionchannel.infrastructure.enums.CommonFlag;
import cn.caijiajia.collectionchannel.infrastructure.enums.ChannelTenantCode;
import cn.caijiajia.collectionchannel.dto.req.log.LoginLogPageReq;
import cn.caijiajia.collectionchannel.dto.resp.log.LoginLogPageResp;
import cn.caijiajia.collectionchannel.dto.vo.log.LoginLogVO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantCaseExtInfoDAO;
import cn.caijiajia.collectionchannel.infrastructure.dao.TenantPersonalDAO;
import cn.caijiajia.guaranteefront.common.dto.LoginInfoDto;
import cn.caijiajia.guaranteefront.common.dto.LoginInfoView;
import cn.caijiajia.guaranteefront.common.req.QueryLoginInfoReq;
import cn.caijiajia.guaranteefront.common.resp.QueryLoginInfoResp;
import cn.caijiajia.guaranteefront.feignclient.GuaranteefrontViewFeign;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 日志-中信
 *
 * @author shijianpeng
 */
@Service
public class ZhongXinLogStrategy extends LogStrategy {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private GuaranteefrontViewFeign guaranteefrontViewFeign;
    @Resource
    private TenantPersonalDAO tenantPersonalDAO;
    @Resource
    private TenantCaseExtInfoDAO tenantCaseExtInfoDAO;

    @Override
    public ChannelTenantCode getChannelTenantCode() {
        return ChannelTenantCode.ZHONG_XIN;
    }

    @Override
    public LoginLogPageResp getLoginLogList(LoginLogPageReq loginLogPageReq) {
        String uid = loginLogPageReq.getUid();
        Integer pageNum = loginLogPageReq.getPageNum();
        Integer pageSize = loginLogPageReq.getPageSize();
        String channelCustNo = tenantPersonalDAO.selectChannelCustNoByTenantCodeAndUid(super.getTenantCode(), uid);
        LoginLogPageResp loginLogPageResp = LoginLogPageResp.success(new LoginLogPageResp());
        if (StringUtils.isBlank(channelCustNo)) {
            logger.info("channelCustNo is blank,uid:{}", uid);
            loginLogPageResp.initEmptyPage();
            return loginLogPageResp;
        }
        String specialCode = tenantCaseExtInfoDAO.selectSpecialCodeByTenantCodeAndUid(super.getTenantCode(), uid);
        if (StringUtils.isBlank(specialCode)) {
            logger.info("specialCode is blank,uid:{}", uid);
            loginLogPageResp.initEmptyPage();
            return loginLogPageResp;
        }
        QueryLoginInfoReq queryLoginInfoReq = new QueryLoginInfoReq();
        queryLoginInfoReq.setBizSerial(UUID.randomUUID().toString());
        queryLoginInfoReq.setRequestDate(new Date());
        queryLoginInfoReq.setUid(channelCustNo);
        queryLoginInfoReq.setSpecialChannel(specialCode);
        queryLoginInfoReq.setPartnerOrg(super.getPartnerOrg());
        queryLoginInfoReq.setPageNum(pageNum);
        queryLoginInfoReq.setPageSize(pageSize);
        QueryLoginInfoResp queryLoginInfoResp = guaranteefrontViewFeign.queryLoginInfo(queryLoginInfoReq);
        if (queryLoginInfoResp == null) {
            logger.info("queryLoginInfoResp is null,uid:{}", uid);
            loginLogPageResp.initEmptyPage();
            return loginLogPageResp;
        }
        LoginInfoDto loginInfoDto = queryLoginInfoResp.getLoginInfo();
        if (loginInfoDto == null) {
            logger.info("loginInfo is null,uid:{}", uid);
            loginLogPageResp.initEmptyPage();
            return loginLogPageResp;
        }
        List<LoginInfoView> loginInfoViewList = loginInfoDto.getLoginInfoList();
        if (CollectionUtils.isEmpty(loginInfoViewList)) {
            logger.info("loginInfoViewList is empty,uid:{}", uid);
            loginLogPageResp.initEmptyPage();
            return loginLogPageResp;
        }
        List<LoginLogVO> loginLogVOList = loginInfoViewList.stream()
                .map(loginInfoView -> this.assembleLoginLog(uid, loginInfoDto, loginInfoView))
                .collect(Collectors.toList());
        loginLogPageResp.setTotal((long) Optional.ofNullable(loginInfoDto.getTotalCount()).orElse(0));
        loginLogPageResp.setPageNum(pageNum);
        loginLogPageResp.setPageSize(pageSize);
        loginLogPageResp.setData(loginLogVOList);
        return loginLogPageResp;
    }

    /**
     * 组装登陆日志
     *
     * @param uid           uid
     * @param loginInfoDto  loginInfoDto
     * @param loginInfoView loginInfoView
     * @return LoginLogVO
     */
    private LoginLogVO assembleLoginLog(String uid, LoginInfoDto loginInfoDto, LoginInfoView loginInfoView) {
        LoginLogVO loginLogVO = new LoginLogVO();
        loginLogVO.setUid(uid);
        loginLogVO.setRcdTim(loginInfoView.getLoginTime());
        loginLogVO.setBotAppLbs(loginInfoView.getLoginAddress());
        Optional.ofNullable(loginInfoDto.getLoginNum()).ifPresent(loginNum -> loginLogVO.setCntLbs(loginNum.toString()));
        Optional.ofNullable(loginInfoDto.getTotalCount()).ifPresent(totalCount -> loginLogVO.setCntLad1m(totalCount.toString()));
        Optional.ofNullable(loginInfoView.getLoanInfo())
                .ifPresent(loanInfo -> loginLogVO.setIsLndPge(loanInfo ? CommonFlag.YES.getDesc() : CommonFlag.NO.getDesc()));
        Optional.ofNullable(loginInfoView.getRepayInfo())
                .ifPresent(repayInfo -> loginLogVO.setIsRepPge(repayInfo ? CommonFlag.YES.getDesc() : CommonFlag.NO.getDesc()));
        return loginLogVO;
    }

}
