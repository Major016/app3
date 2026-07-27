package cn.fintecher.fplms.service.config;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.common.utils.Constants;
import cn.fintecher.fplms.common.utils.RequestHeaderUtil;
import cn.fintecher.fplms.entity.domain.CaseInfo;
import cn.fintecher.fplms.service.auth.HorizontalUltraViresAuth;
import cn.fintecher.fplms.service.repository.CaseInfoRepository;
import cn.fintecher.fplms.service.service.UserService;
import cn.fintecher.fplms.service.service.enums.LoginStatus;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import cn.fintecher.fplms.service.utils.AddressUtils;
import cn.hutool.http.HttpStatus;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

/**
 * UrlFilter
 *
 * @author xiaqun
 */
public class UrlFilter implements Filter {
    private final Logger log = LoggerFactory.getLogger(UrlFilter.class);
    private static final String SRC_CASENUMBER = "caseNumber";
    @Autowired
    private RedisTemplate<String, Object> jsonRedisTemplate;
    @Autowired
    private CaseInfoRepository caseInfoRepository;
    @Autowired
    private HorizontalUltraViresAuth horizontalUltraViresAuth;
    @Autowired
    private UserService userService;

    @Autowired
    private Configs configs;

    UrlFilter() {
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        List<String> urls = configs.getUrlFileterUrl();
        boolean  bool = urls.stream().anyMatch(url-> StringUtils.contains(request.getRequestURL().toString(), url));
        if (bool) {
            filterChain.doFilter(request, response);
        } else {
            String accessToken = request.getHeader("X-UserToken");
            if (StringUtils.isBlank(accessToken)) {
                response.sendError(403, "用户未登录");
                log.debug("用户未登录:{}", RequestHeaderUtil.getHeaderInfo(request));
            } else {
                Object userIdObj = jsonRedisTemplate.opsForValue().get(Constants.USER_ID_REDIS + accessToken);
                if (null == userIdObj) {
                    userService.saveSystemLoginLog(RemarkTypeEnum.AUTO_LOGIN_OUT.getDesc(), AddressUtils.getIpAddr(request), LoginStatus.SUC.getCode(), ErrorResponseConstant.LOGIN_TIMEOUT_MSG);
                    response.sendError(HttpStatus.HTTP_FORBIDDEN, ErrorResponseConstant.LOGIN_TIMEOUT_MSG);
                    return;
                }
                String userId = userIdObj.toString();
                UserModel userModel = (UserModel) jsonRedisTemplate.opsForValue().get(Constants.USER_ENTITY_REDIS + userId);
                if (null == userModel) {
                    userService.saveSystemLoginLog(RemarkTypeEnum.AUTO_LOGIN_OUT.getDesc(), AddressUtils.getIpAddr(request), LoginStatus.SUC.getCode(), ErrorResponseConstant.LOGIN_TIMEOUT_MSG);
                    response.sendError(HttpStatus.HTTP_FORBIDDEN, ErrorResponseConstant.LOGIN_TIMEOUT_MSG);
                    return;
                }
                int timeLength = userService.getTimeLength(userModel);
                this.setSession(accessToken, userId, timeLength);
                MyResponseWrapper responseWrapper = new MyResponseWrapper(response);
                XyRequestWrapper requestWrapper = new XyRequestWrapper(request);
                try {
                    this.postPrefix(requestWrapper, request, userModel);
                    this.getPrefix(request, userModel);
                } catch (Exception e) {
                    if (e instanceof CjjClientException) {
                        CjjClientException cjjClientException = (CjjClientException) e;
                        response.sendError(cjjClientException.getHttpStatus(), cjjClientException.getMessage());
                        return;
                    }
                    throw e;
                }
                filterChain.doFilter(requestWrapper, responseWrapper);
                byte[] content = responseWrapper.getContent();
                ServletOutputStream out = response.getOutputStream();
                response.setContentLength(content.length);
                out.write(content);
            }
        }
    }

    public void  setSession(String accessToken,String userId,int timeLength){
        jsonRedisTemplate.expire(Constants.USER_ID_REDIS + accessToken, timeLength * 60, TimeUnit.SECONDS);
        jsonRedisTemplate.expire(Constants.USER_TOKEN_REDIS + userId, timeLength * 60, TimeUnit.SECONDS);
        jsonRedisTemplate.expire(Constants.USER_ENTITY_REDIS + userId, timeLength * 60, TimeUnit.SECONDS);
        jsonRedisTemplate.expire(Constants.USER_RESOURCE_REDIS + userId, timeLength * 60, TimeUnit.SECONDS);
    }

    public void postPrefix(XyRequestWrapper requestWrapper,HttpServletRequest request,UserModel userModel){
        //post请求
        if (StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/addPersonalContact")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/collectionHistory/applyInfoQuery")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/collectionHistory/repaymentInfoQuery")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPage/stopAndReleaseOperator")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/CaseFollowupRecordController/addfollowup")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/smsTemplate/sendSms")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/PlcCallRecordController/saveCallRecordNumber")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/PlcCallRecordController/callWorkPhone")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseInfoController/caseInfoHandWorkCode")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseTagTypeApply/singleAdjustment")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/addCaseRemark")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/personalContactController/findPersonalPhone")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseStopService/caseStop")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseApplyRecord/handRecover")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/deduct/manual/single")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/case/screen/assist")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/HccAgentStatusController/closeCallSession")
        ) {
            TreeMap paramsMaps = new TreeMap();
            if ("POST".equalsIgnoreCase(request.getMethod())) {
                String body = requestWrapper.getBody();
                paramsMaps = JSONObject.parseObject(body, TreeMap.class);
            }
            String caseNumber = "";
            List caseNumbers = new ArrayList();
            if (paramsMaps.containsKey(SRC_CASENUMBER)) {
                if (StringUtils.contains(request.getRequestURL().toString(), "/api/caseApplyRecord/handRecover")) {
                    caseNumbers = JSONObject.parseObject(JSONObject.toJSONString(paramsMaps.get(SRC_CASENUMBER)), ArrayList.class);
                } else {
                    caseNumber = String.valueOf(paramsMaps.get(SRC_CASENUMBER));
                }
            }
            if (paramsMaps.containsKey("caseNumbers")) {
                caseNumbers = JSONObject.parseObject(JSONObject.toJSONString(paramsMaps.get("caseNumbers")), ArrayList.class);
            }
            if (paramsMaps.containsKey("caseNumberList")) {
                caseNumbers = JSONObject.parseObject(JSONObject.toJSONString(paramsMaps.get("caseNumberList")), ArrayList.class);
            }
            if (paramsMaps.containsKey("uid")) {
                CaseInfo uid = caseInfoRepository.findByUid(String.valueOf(paramsMaps.get("uid")));
                caseNumber = uid.getCaseNumber();
            }
            //拦截解除申请
            if(StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPage/stopAndReleaseOperator")
                    && StringUtils.equalsAny(String.valueOf(paramsMaps.get(SRC_CASENUMBER)), "RELEASE_PHONE", "RELEASE_CASE","RELEASE_SMS")){
                caseNumber = "";
                caseNumbers = null;
            }

            // 调用水平校验公用方法
            if (StringUtils.isNotBlank(caseNumber)) {
                if(StringUtils.contains(request.getRequestURL().toString(), "/api/CaseFollowupRecordController/addfollowup")){
                    log.debug("post请求参数校验拦截：addfollowup,caseNumber:{}", caseNumber);
                    horizontalUltraViresAuth.caseAction(userModel, caseNumber);
                }else if(StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/addCaseRemark")){
                    log.debug("post请求参数校验拦截：addCaseRemark,caseNumber:{}", caseNumber);
                    horizontalUltraViresAuth.caseAction(userModel, caseNumber);
                }else{
                    log.debug("post请求参数校验拦截：caseNumber:{}", caseNumber);
                    horizontalUltraViresAuth.caseDetailQuery(userModel, caseNumber);
                }
            }
            if (null != caseNumbers && caseNumbers.size() > 0) {
                log.debug("post请求参数校验拦截: caseNumbers:{}", caseNumbers);
                horizontalUltraViresAuth.caseDetailQuery(userModel, caseNumbers);
            }
        }
    }

    public void getPrefix(HttpServletRequest request,UserModel userModel){
        //get请求参数校验
        if (StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/personalContacts")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/queryPersonalInfo")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/queryLoanInfoList")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseTagAdjustApply/getCaseTags")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/queryApp")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/queryCaseDetailInfo")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/lawyerLetterList")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/caseRemark")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/credit")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/addPersonalContact")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/queryStopList")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/smsRecord/findSmsRecordLog")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/queryCaseAction")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseTurnRecordController/getCaseTurnHistory")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/caseFollowupRecord")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseTagAdjustApply/findAllCaseTags")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/caseOperatorPageController/queryCaseInfo")
                || StringUtils.contains(request.getRequestURL().toString(), "/api/outSourceCase/queryNextCaseInfo")) {
            String caseNumber = "";
            if (request.getParameterMap().containsKey(SRC_CASENUMBER)) {
                caseNumber = request.getParameter(SRC_CASENUMBER);
            }
            if (request.getParameterMap().containsKey("currentCaseNumber")) {
                caseNumber = request.getParameter("currentCaseNumber");
            }
            // 调用水平校验公用方法
            if (StringUtils.isNotBlank(caseNumber)) {
                log.debug("get请求参数校验拦截：caseNumber:{}", caseNumber);
                horizontalUltraViresAuth.caseDetailQuery(userModel, caseNumber);
            }
        }
    }

    @Override
    public void destroy() {
    }

}
