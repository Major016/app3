package cn.caijiajia.aresplus.application.utils;

import com.google.common.base.Charsets;
import com.google.common.hash.Hashing;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

/**
 * SignUtil
 *
 * @author shijianpeng
 */
@Slf4j
public class SignUtil {

    /**
     * sign
     *
     * @param values values
     * @param ticket ticket
     * @return String
     */
    public static String sign(List<String> values, String ticket) {
        // values传ticket外的其他参数
        if (values == null) {
            throw new NullPointerException("values is null");
        }
        // remove null
        values.removeAll(Collections.singleton(null));
        values.add(ticket);
        java.util.Collections.sort(values);

        StringBuilder sb = new StringBuilder();
        for (String s : values) {
            sb.append(s);
        }
        String sign = Hashing.sha1().hashString(sb, Charsets.UTF_8).toString().toUpperCase();
        log.info("values:{},ticket:{},sign:{}", values, ticket, sign);
        return sign;
    }

}