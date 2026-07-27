package cn.caijiajia.themis.application.manager.company;

import cn.caijiajia.aresplus.dto.req.outsource.OutSourceCompanyRequest;
import cn.caijiajia.aresplus.dto.resp.outsource.OutSourceCompanyResponse;
import cn.caijiajia.aresplus.feignclient.AresPlusFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.themis.application.utils.SFTPUtil;
import cn.caijiajia.themis.domain.enums.ResponseCode;
import cn.caijiajia.themis.domain.system.SftpServer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * CompanyManager
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class CompanyManager {
    @Resource
    private AresPlusFeignClient aresPlusFeignClient;

    /**
     * 获取并且校验公司Sftp、邮件信息
     *
     * @param companyCode 公司Code
     * @return OutSourceCompanyResponse
     */
    public OutSourceCompanyResponse getAndCheckCompanyInfoSftp(String companyCode) {
        // 获取公司信息
        OutSourceCompanyRequest req = new OutSourceCompanyRequest();
        req.setCompanyCode(companyCode);
        OutSourceCompanyResponse outSourceCompanyResponse = aresPlusFeignClient.getCompany(req);
        if (Objects.isNull(outSourceCompanyResponse)) {
            throw new CjjClientException(ResponseCode.SFTP_PUSH_GET_COMPANY_INFO_EMPTY_ERROR.getCode(), ResponseCode.SFTP_PUSH_GET_COMPANY_INFO_EMPTY_ERROR.getMsg());
        }
        // 校验联系方式
        String contactEmail = outSourceCompanyResponse.getContactEmail();
        String companyName = outSourceCompanyResponse.getCompanyName();
        if (StringUtils.isBlank(contactEmail) || StringUtils.isBlank(companyName)) {
            throw new CjjClientException(ResponseCode.SFTP_PUSH_COMPANY_EMAIL_SEND_INFO_ERROR.getCode(), ResponseCode.SFTP_PUSH_COMPANY_EMAIL_SEND_INFO_ERROR.getMsg());
        }
        // 校验sftp信息
        String sftpHost = outSourceCompanyResponse.getSftpHost();
        String sftpPort = outSourceCompanyResponse.getSftpPort();
        String sftpAccount = outSourceCompanyResponse.getSftpAccount();
        String sftpPassword = outSourceCompanyResponse.getSftpPassword();
        String sftpPath = outSourceCompanyResponse.getSftpPath();
        boolean isValid = StringUtils.isBlank(sftpHost)
                || !StringUtils.isNumeric(sftpPort)
                || StringUtils.isBlank(sftpAccount)
                || StringUtils.isBlank(sftpPassword)
                || StringUtils.isBlank(sftpPath);
        if (isValid) {
            throw new CjjClientException(ResponseCode.SFTP_PUSH_GET_COMPANY_SFTP_INFO_ERROR.getCode(), ResponseCode.SFTP_PUSH_GET_COMPANY_SFTP_INFO_ERROR.getMsg());
        }
        // 校验sftp登录
        SftpServer sftpServer = SftpServer.builder()
                .host(sftpHost)
                .port(Integer.parseInt(sftpPort))
                .username(sftpAccount)
                .password(sftpPassword)
                .build();
        SFTPUtil sftp = new SFTPUtil(sftpServer);
        try {
            // sftp登录
            sftp.login();
        } catch (Exception e) {
            log.error("sftp login error,sftpHost:{},sftpPort:{},sftpAccount:{}", sftpHost, sftpPort, sftpAccount, e);
            throw new CjjClientException(ResponseCode.SFTP_PUSH_LOGIN_ERROR.getCode(), ResponseCode.SFTP_PUSH_LOGIN_ERROR.getMsg());
        } finally {
            sftp.logout();
        }
        return outSourceCompanyResponse;
    }

}
