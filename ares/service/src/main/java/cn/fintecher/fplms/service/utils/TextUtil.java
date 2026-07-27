package cn.fintecher.fplms.service.utils;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedOutputStream;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class TextUtil {


    /* 导出txt文件
     * @author
     * @param	response
     * @param	text 导出的字符串
     * @return
     */

    public void  exportTxt(HttpServletResponse response, String text,String fileName) throws UnsupportedEncodingException {
        response.setCharacterEncoding("utf-8");
        //设置响应的内容类型
        response.setContentType("application/x-download");
//设置文件的名称和格式   //设置名称格式，没有这个中文名称无法显示
//        response.addHeader("Content-Disposition","attachment;filename="+ fileName + ".txt");
        response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(fileName+".txt", "utf-8"));
        BufferedOutputStream buff = null;
        ServletOutputStream outStr = null;
        try {
            outStr = response.getOutputStream();
            buff = new BufferedOutputStream(outStr);
            buff.write(text.getBytes(StandardCharsets.UTF_8));
            buff.flush();
            buff.close();
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            try {
                buff.close();
                outStr.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public  String genAttachmentFileName(String cnName, String defaultName) {
        try {
            cnName = new String(cnName.getBytes("gb2312"), StandardCharsets.ISO_8859_1);
        }catch (Exception e){
            cnName = defaultName;
        }
        return cnName;
    }
}
