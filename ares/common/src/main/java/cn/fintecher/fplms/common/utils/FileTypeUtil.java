package cn.fintecher.fplms.common.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;

/**
 *  @author
 */
public class FileTypeUtil {

    /**
     * 图片扩展名
     */
    private static final List<String> IMAGE_EXTENSION_NAME = Arrays.asList("BMP", "JPG", "JPEG", "PNG", "GIF");

    /**
     * 录音扩展名
     */
    private static final List<String> RECORDING_EXTENSION_NAME = Arrays.asList("WAV", "MP3");


    /**
     * 是否是图片
     *
     * @param extension 扩展名
     * @return
     */
    public static boolean isImage(String extension) {
        if (StringUtils.isNotBlank(extension)) {
            return IMAGE_EXTENSION_NAME.contains(StringUtils.trim(extension).toUpperCase());
        }
        return false;
    }

    /**
     * 是否是音频
     *
     * @param extension 扩展名
     * @return
     */
    public static boolean isRecording(String extension) {
        if (StringUtils.isNotBlank(extension)) {
            return RECORDING_EXTENSION_NAME.contains(StringUtils.trim(extension).toUpperCase());
        }
        return false;
    }


}
