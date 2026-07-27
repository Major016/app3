package cn.fintecher.fplms.service.config;

import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import cn.caijiajia.aresplus.dto.resp.CommonResult;
import cn.caijiajia.aresplus.dto.resp.CommonResultUtil;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.service.service.auth.CaseAuthService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 案件黑名单拦截器
 *
 * @author shijianpeng
 */
@Slf4j
@Component
public class BlackCaseInterceptor implements HandlerInterceptor {
    /**
     * 案件鉴权服务
     */
    @Lazy
    @Resource
    private CaseAuthService caseAuthService;

    /**
     * 请求处理前执行（Controller方法调用前）
     *
     * @return true：放行；false：拦截
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (caseAuthService == null) {
            log.warn("caseAuthService maybe init fail");
            return true;
        }
        // 从Param中获取caseNumber
        String caseNumber = request.getParameter("caseNumber");
        if (StringUtils.isBlank(caseNumber)) {
            return true;
        }
        // 是否在黑名单中
        boolean isCaseBlack = caseAuthService.checkBlackCase(caseNumber);
        if (isCaseBlack) {
            // 内容
            CommonResult<?> commonResult = CommonResultUtil.fail(ErrorResponseConstant.BLACK_CASE_ERROR_CODE, ErrorResponseConstant.BLACK_CASE_ERROR_MSG);
            // 响应头
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding(StandardCharsets.UTF_8.toString());
            // 响应
            PrintWriter writer = response.getWriter();
            writer.write(JSONObject.toJSONString(commonResult));
            writer.flush();
            return false;
        }
        return true;
    }

}
