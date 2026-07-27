package cn.caijiajia.themis.application.service.system;

import cn.caijiajia.themis.application.manager.system.SysRoleDataAuthManger;
import cn.caijiajia.themis.application.service.system.context.UserContext;
import cn.caijiajia.themis.application.utils.GuanbiUtils;
import cn.caijiajia.themis.domain.config.GuanbiConfig;
import cn.caijiajia.themis.dto.req.system.ReportReq;
import cn.caijiajia.themis.dto.resp.system.ReportResp;
import cn.caijiajia.themis.dto.vo.system.GuanbiReportVo;
import cn.caijiajia.themis.infrastructure.config.Configs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报表
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ReportService {
    @Resource
    private Configs configs;
    @Resource
    private CompanyService companyService;
    @Resource
    private SysRoleDataAuthManger sysRoleDataAuthManger;

    /**
     * 获取观远报表
     *
     * @param req req
     * @return ReportResp
     */
    public ReportResp getGuanbiReports(ReportReq req) {
        // 读取配置
        GuanbiConfig guanbiConfig = configs.getGuanbiConfig();
        // 未配置场景
        List<String> pageIds = guanbiConfig.getPageIds();
        if (CollectionUtils.isEmpty(pageIds)) {
            return ReportResp.builder()
                    .build();
        }
        String privateKey = guanbiConfig.getPrivateKey();
        String externalUserId = guanbiConfig.getExternalUserId();
        String companyNameFilterId = guanbiConfig.getCompanyNameFilterId();
        // 优先使用前端的当前域名，其次使用配置的域名
        String baseUrl = StringUtils.isBlank(req.getBaseUrl()) ? guanbiConfig.getUrl() : req.getBaseUrl();
        // 根据数据权限，获取用户公司权限
        List<String> companyCodeList;
        try {
            companyCodeList = sysRoleDataAuthManger.getCompanyCodeList();
        } catch (Exception e) {
            log.warn("no data auth,user:{}", UserContext.get(), e);
            return ReportResp.builder().build();
        }
        List<String> companyShortNameList = CollectionUtils.isEmpty(companyCodeList) ? Collections.emptyList() : companyService.getCompanyShortName(companyCodeList);
        // 生成ssoToken
        String ssoToken = GuanbiUtils.generateSsoToken(externalUserId, privateKey);
        // 获取数据
        List<GuanbiReportVo> guanbiReportList = pageIds.stream().map(pageId -> {
            // 拼接url
            String pageIdUrl = GuanbiUtils.appendCommonUrl(baseUrl, pageId, ssoToken);
            // 追加公司过滤条件
            if (CollectionUtils.isNotEmpty(companyShortNameList)) {
                pageIdUrl = GuanbiUtils.appendFilterCompanyName(pageIdUrl, companyNameFilterId, companyShortNameList);
            }
            GuanbiReportVo guanbiReport = new GuanbiReportVo();
            guanbiReport.setPageId(pageId);
            guanbiReport.setUrl(pageIdUrl);
            return guanbiReport;
        }).collect(Collectors.toList());
        // 返回
        return ReportResp.builder()
                .guanbiReports(guanbiReportList)
                .build();
    }

}
