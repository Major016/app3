package cn.fintecher.fplms.common.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneralQueryImgInfo {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 影像ID
     */
    private String imgId;

    /**
     * 业务序列号（非必填）
     */
    private String bizSerial;

    /**
     * 供应商（非必填）
     */
    private String supplier;

    /**
     * 业务影像类型 （必填）
     * 1.传大类：获取身份证正反面时传大类身份证 idcard ；获取人脸照片第1/2/3/4张时，传face
     * 2.传子项：补件提额,比如：微信分，借呗
     */
    private String bizImgType;

    /**
     * 是否查询最新照片（默认：是）
     */
    private boolean queryLatestPhoto = true;

    /**
     * 是否需要返回base64（默认：否）
     */
    private boolean queryBase64 = false;

    /**
     * 返回的图片数据最大大小，单位kb
     */
    private long maxLength;
}
