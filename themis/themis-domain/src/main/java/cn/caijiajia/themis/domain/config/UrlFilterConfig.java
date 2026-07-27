package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * UrlFilterConfig
 *
 * @author shijianpeng
 */
@Data
public class UrlFilterConfig implements Serializable {
    private static final long serialVersionUID = -7202219452007913183L;
    /**
     * 白名单
     */
    private Set<String> whiteList;


    /**
     * defaultConfig
     *
     * @return UrlFilterConfig
     */
    public static UrlFilterConfig defaultConfig() {
        Set<String> whiteList = new HashSet<>();
        whiteList.add("/themis/home");
        whiteList.add("/themis/system/login");
        UrlFilterConfig urlFilterConfig = new UrlFilterConfig();
        urlFilterConfig.setWhiteList(whiteList);
        return urlFilterConfig;
    }
}
