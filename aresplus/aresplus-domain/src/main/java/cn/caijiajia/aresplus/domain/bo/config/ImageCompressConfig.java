package cn.caijiajia.aresplus.domain.bo.config;

import lombok.Data;

import java.io.Serializable;

/**
 * 图片压缩配置
 *
 * @author shijianpeng
 */
@Data
public class ImageCompressConfig implements Serializable {
    private static final long serialVersionUID = 2050001250326895648L;
    /**
     * 按比例缩放
     */
    private Float scale;
    /**
     * 指定大小压缩-宽
     */
    private Integer width;
    /**
     * 指定大小压缩-高
     */
    private Integer height;
    /**
     * 输出质量
     */
    private Float outputQuality;

    /**
     * 默认值
     *
     * @return HttpClientApiConfigDTO
     */
    public static ImageCompressConfig defaultConfig() {
        ImageCompressConfig config = new ImageCompressConfig();
        config.setScale(0.5f);
        config.setOutputQuality(0.8f);
        return config;
    }
}
