package cn.caijiajia.collectionengine.enums;

import cn.caijiajia.collectionengine.common.constant.RecommendCaseScene;
import cn.caijiajia.collectionengine.util.INameConvertEnumUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * 推荐案件使用场景映射推荐案件分案状态
 *
 * @author shijianpeng
 */
public enum RecommendCaseScene2AllocatedStatus {
    /**
     * 催记下P
     */
    ADD_FOLLOW_UP_WHEN_PTP(RecommendCaseScene.ADD_FOLLOW_UP_WHEN_PTP, AllocatedStatus.ALLOCATED),
    /**
     * 收藏
     */
    COLLECTION(RecommendCaseScene.COLLECTION, AllocatedStatus.ALLOCATED),
    /**
     * 已还清
     */
    PAID_OFF(RecommendCaseScene.PAID_OFF, AllocatedStatus.ALLOCATED),
    ;

    private final RecommendCaseScene scene;
    private final AllocatedStatus allocatedStatus;

    RecommendCaseScene2AllocatedStatus(RecommendCaseScene scene, AllocatedStatus allocatedStatus) {
        this.scene = scene;
        this.allocatedStatus = allocatedStatus;
    }

    public RecommendCaseScene getScene() {
        return scene;
    }

    public AllocatedStatus getAllocatedStatus() {
        return allocatedStatus;
    }

    /**
     * 根据推荐案件使用场景映射推荐案件分案状态
     *
     * @param scene 推荐案件使用场景
     * @return String
     */
    public static String getAllocatedStatus(String scene) {
        if (StringUtils.isBlank(scene)) {
            return null;
        }
        RecommendCaseScene recommendCaseScene = INameConvertEnumUtils.convertToEnum(RecommendCaseScene.class, scene);
        if (recommendCaseScene == null) {
            return null;
        }
        AllocatedStatus allocatedStatus = getAllocatedStatusByScene(recommendCaseScene);
        if (allocatedStatus == null) {
            return null;
        }
        return allocatedStatus.name();
    }

    /**
     * 根据推荐案件使用场景映射推荐案件分案状态
     *
     * @param scene 推荐案件使用场景
     * @return AllocatedStatus
     */
    public static AllocatedStatus getAllocatedStatusByScene(RecommendCaseScene scene) {
        for (RecommendCaseScene2AllocatedStatus item : RecommendCaseScene2AllocatedStatus.values()) {
            if (item.scene.equals(scene)) {
                return item.allocatedStatus;
            }
        }
        return null;
    }

}
