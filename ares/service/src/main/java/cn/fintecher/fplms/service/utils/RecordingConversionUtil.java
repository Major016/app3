package cn.fintecher.fplms.service.utils;

/**
 * @ClassName RecordingConversionUtil
 * @Description: 录音地址转换类
 * @Auther: BaiZN
 * @Date: 2021/8/7 12:08
 * @Version: 1.0.0
 */

public class RecordingConversionUtil {

    private RecordingConversionUtil() {
        throw new IllegalStateException("Utility class");
    }

    /**
     * OSS FileName
     */
    public static String sourceUrlToFileName(String sourceUrl) {
        return sourceUrl.substring(sourceUrl.lastIndexOf("/"));
    }

    /**
     * OSS path
     */
    public static String fileNameToOSSPath(String fileName) {
        String[] pathStr = fileName.split("_");
        String pathStrPrefixYMD = pathStr[1].replace("-", "/");
        String pathStrSuffixHMS = pathStr[2].substring(0, 2);
        return "/" + pathStrPrefixYMD + "/" + pathStrSuffixHMS;
    }

    /**
     * OSS path
     */
    public static String ossDirectoryToOSSPath(String sourceUrl) {
        String fileName = sourceUrlToFileName(sourceUrl);
        return fileNameToOSSPath(fileName) + fileName;
    }

    /**
     * 008H2O2DGS8CN2U2EECJ42LAES00394C_2021-07-19_01-45-15_20014_10014_600213880576166_0001031c4eca243e-00CF020F-100028FD-00000001.wav
     *
     * @param
     * @return
     */
    public static String conversionToOSSPath(String sourceUrl) {
        String substringSuffix = sourceUrl.substring(sourceUrl.lastIndexOf("/"));
        String[] pathStr = substringSuffix.split("_");
        String pathStrPrefixYMD = pathStr[1].replace("-", "/");
        String pathStrSuffixHMS = pathStr[2].substring(0, 3);
        return pathStrPrefixYMD + "/" + pathStrSuffixHMS;
    }

}
