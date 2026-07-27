package cn.caijiajia.aresplus.resolver;

import cn.caijiajia.aresplus.dto.common.Constants;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 *  @author
 */
public class DateFormatter extends SimpleDateFormat {
    private static final long serialVersionUID = -1L;
    @Override
    public Date parse(String source) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(Constants.YYYY_MM_DD_HH_MM_SS);
            return sdf.parse(source);
        } catch (Exception ignored) {

        }
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            return sdf.parse(source);
        } catch (Exception ignored) {

        }
        try {
            return new Date(Long.parseLong(source));
        } catch (Exception ignored) {

        }
        return null;
    }

    public static String dateToStr(java.util.Date dateDate) {
        if (dateDate != null) {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
            return formatter.format(dateDate);
        } else {
            return "";
        }

    }
}

