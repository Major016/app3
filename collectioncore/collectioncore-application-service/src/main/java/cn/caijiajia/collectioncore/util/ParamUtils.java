package cn.caijiajia.collectioncore.util;

import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 短信工具类
 * @author andone1024
 */
public class ParamUtils {


    //参数名为${paramKey}或{paramKey}
    private static Pattern pattern = Pattern.compile("(|\\$)(\\{((?!\").+?)\\})");

    /**
     * 取占位符参数
     * @param contents 短信模板
     * @return 占位符参数
     */
    public static List<String> fetchParamKeys(String... contents) {
        List<String> paramKeys = Lists.newArrayList();
        if (contents != null && contents.length > 0) {
            for (String content : contents) {
                if (StringUtils.isNotBlank(content)) {
                    Matcher matcher = pattern.matcher(content);
                    while (matcher.find()) {
                        String paramKey = matcher.group(3);
                        paramKeys.add(paramKey);
                    }
                }
            }
        }
        return paramKeys;
    }

}
