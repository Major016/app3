package cn.caijiajia.themis.infrastructure.themis.pojo;

import lombok.Data;

import java.io.Serializable;

/**
 * LawCase
 *
 * @author shijianpeng
 */
@Data
public class AssetCase implements Serializable {
    private static final long serialVersionUID = -1768878237323070461L;
    /**
     * lawCaseInfo
     */
    private AssetCaseInfo assetCaseInfo;
    /**
     * lawCaseExtraInfo
     */
    private AssetCaseExtraInfo assetCaseExtraInfo;
}
