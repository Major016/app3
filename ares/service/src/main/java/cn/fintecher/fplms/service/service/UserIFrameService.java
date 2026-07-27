package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.fintecher.fplms.common.constant.AresContstant;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.constant.Constant;
import cn.fintecher.fplms.service.dto.GuanYuanConfigDTO;
import cn.fintecher.fplms.service.repository.UserRepository;
import cn.fintecher.fplms.service.utils.UserIFrameUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.security.NoSuchAlgorithmException;
import java.security.spec.InvalidKeySpecException;
import java.util.*;

@Service
public class UserIFrameService {
    private static final Logger logger = LoggerFactory.getLogger(UserIFrameService.class);
    @Resource
    private Configs configs;
    @Resource
    private UserService userService;

    public static final String DOMAIN_ID = "guanbi";
    public static final String CONTEXT = "/page";
    public static final String PARAM_STR = "?provider=guanbi&ps=iframe2&ssoToken=";

    public HashMap<Long, List<String>> getGuan(Set<Long> roleIds) {
        HashMap<Long, List<String>> map = new HashMap<>();
        roleIds.forEach(r -> {
            String pageIds = configs.getGuanYuanConfigDTO().getPageIds();
            if (StringUtils.isNotBlank(pageIds)) {
                String[] split = pageIds.split(Constant.SEMICOLON_EN);
                for (String s : split) {
                    String[] split1 = s.split(":");
                    String roleId = split1[0];
                    if (r.equals(Long.parseLong(roleId))) {
                        String pages = split[1];
                        String[] split2 = pages.split(",");
                        for (int i = 0; i < split2.length; i++) {
                            if (CollectionUtils.isEmpty(map.get(r))) {
                                ArrayList<String> list = new ArrayList<>();
                                list.add(split2[i]);
                                map.put(r, list);
                            } else {
                                map.get(r).add(split2[i]);
                            }
                        }
                    }
                }
            }
        });
        return map;
    }

    public Set<String> getGuanSet(Set<Long> roleIds) {
        Set<String> pageids = new HashSet<>();
        roleIds.forEach(r -> {
            String pageIds = configs.getGuanYuanConfigDTO().getPageIds();
            if (StringUtils.isNotBlank(pageIds)) {
                String[] split = pageIds.split(Constant.SEMICOLON_EN);
                for (String s : split) {
                    String[] split1 = s.split(":");
                    String roleId = split1[0];
                    if (r.equals(Long.parseLong(roleId))) {
                        String pages = split1[1];
                        String[] split2 = pages.split(",");
                        for (int i = 0; i < split2.length; i++) {
                            pageids.add(split2[i]);
                        }
                    }
                }
            }
        });
        return pageids;
    }

    /**
     * 获取观远报表Url
     *
     * @param pageId    观远报表Id
     * @param userModel 当前用户
     * @param baseUrl   当前访问域名
     * @return String
     */
    public String getGuan(String pageId, UserModel userModel, String baseUrl) {
        // 基本Url
        String url = this.getGuandataPageUrl(pageId, baseUrl);
        // 动态参数
        String param = this.getGuanParam(pageId, userModel);
        // 判断参数
        if (StringUtils.isBlank(param)) {
            // 不存在参数
            return StringUtils.EMPTY;
        }
        return url + param;
    }

    /**
     * 获取观远报表Url参数
     *
     * @param pageId    观远报表Id
     * @param userModel 当前用户
     * @return String
     */
    private String getGuanParam(String pageId, UserModel userModel) {
        // 参数
        StringBuilder param = new StringBuilder();
        // 配置
        GuanYuanConfigDTO guanYuanConfigDTO = configs.getGuanYuanConfigDTO();
        // 拼接参数:realName
        String realNameConfig = guanYuanConfigDTO.getRealName();
        String realNameFilterId = this.getGuanYuanFilterId(userModel, pageId, realNameConfig);
        // 是否配置了【姓名】筛选项Id
        if (StringUtils.isNotBlank(realNameFilterId)) {
            // 姓名
            String realName = userModel.getRealName();
            if (StringUtils.isBlank(realName)) {
                // 不存在姓名属性
                return null;
            }
            // 拼接参数:realName
            param.append("&")
                    .append(realNameFilterId)
                    .append("=")
                    .append(realName);
        }
        // 拼接参数:jobMarket
        String jobMarketConfig = guanYuanConfigDTO.getJobMarket();
        String jobMarketFilterId = this.getGuanYuanFilterId(userModel, pageId, jobMarketConfig);
        // 是否配置了【职场】筛选项Id
        if (StringUtils.isNotBlank(jobMarketFilterId)) {
            // 职场
            String jobMarket = userService.getJobMarket(userModel.getUserId());
            if (StringUtils.isBlank(jobMarket)) {
                // 不存在职场属性
                return null;
            }
            // 拼接参数:jobMarket
            param.append("&")
                    .append(jobMarketFilterId)
                    .append("=")
                    .append(jobMarket);
        }
        return param.toString();
    }

    /**
     * 获取观远基本Url
     *
     * @param pageId   观远报表Id
     * @param baseUrl  当前访问域名
     * @return String
     */
    public String getGuandataPageUrl(String pageId, String baseUrl) {
        // 配置
        GuanYuanConfigDTO guanYuanConfigDTO = configs.getGuanYuanConfigDTO();
        // 参数
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("domainId", DOMAIN_ID);
        paramsMap.put("externalUserId", guanYuanConfigDTO.getUser());
        paramsMap.put("timestamp", new Date().getTime() / 1000);
        String ssoToken = "";
        try {
            String encodeData = UserIFrameUtils.privateEncrypt(JSON.toJSONString(paramsMap, SerializerFeature.MapSortField),
                    UserIFrameUtils.getPrivateKey(guanYuanConfigDTO.getPrivateKey()));
            ssoToken = UserIFrameUtils.toHexString(encodeData);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            logger.error("error,paramsMap:{}", paramsMap, e);
            throw new CjjServerException(ErrorResponseConstant.GUAN_YUAN_TOKEN_ERROR_CODE,
                    ErrorResponseConstant.GUAN_YUAN_TOKEN_ERROR_MSG);
        }
        return baseUrl + CONTEXT + "/" + pageId + PARAM_STR + ssoToken;
    }

    /**
     * 获取观远对应pageId的筛选项Id
     *
     * @param userModel      userModel
     * @param pageId         pageId
     * @param filterIdConfig filterIdConfig
     * @return String
     */
    private String getGuanYuanFilterId(UserModel userModel, String pageId, String filterIdConfig) {
        Set<Long> roleIds = userModel.getRoleIds();
        // 格式：{角色}:{pageId}:{筛选项id};{角色}:{pageId}:{筛选项id}
        String[] filterIdConfigs = filterIdConfig.split(Constant.SEMICOLON_EN);
        // 查询筛选项Id
        Optional<String> filterIdOptional = Arrays.stream(filterIdConfigs).map(str -> {
            // 格式：{角色}:{pageId}:{筛选项id}
            String[] strs = str.split(AresContstant.COLON_CHAR_EN);
            if (roleIds.contains(Long.parseLong(strs[0])) && pageId.equals(strs[1])) {
                return strs[2];
            }
            return null;
        }).filter(Objects::nonNull).findFirst();
        return filterIdOptional.orElse(StringUtils.EMPTY);
    }

}
