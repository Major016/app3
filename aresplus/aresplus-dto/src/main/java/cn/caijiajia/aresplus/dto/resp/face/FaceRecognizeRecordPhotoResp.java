package cn.caijiajia.aresplus.dto.resp.face;

import cn.caijiajia.aresplus.domain.bo.file.PictureFile;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * FaceRecognizeRecordPhotoResp
 *
 * @author shijianpeng
 */
@Data
public class FaceRecognizeRecordPhotoResp implements Serializable {
    private static final long serialVersionUID = -6408381637537952752L;
    @ApiModelProperty(value = "照片信息")
    private List<PictureFile> photos;
}
