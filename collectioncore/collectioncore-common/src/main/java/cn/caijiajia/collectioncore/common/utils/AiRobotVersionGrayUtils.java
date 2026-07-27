package cn.caijiajia.collectioncore.common.utils;

import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotBasicInfoResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotVersionBasicResp;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI机器人版本灰度路由工具。
 *
 * <p>适用于 /airobot/manage/basicInfo/list 查询到的版本详情列表。</p>
 */
public final class AiRobotVersionGrayUtils {

    private static final int EFFECTIVE_STATUS = 5;
    private static final int GRAY_RELEASE_STATUS = 7;
    private static final int MAX_GRAY_RATIO = 100;

    private AiRobotVersionGrayUtils() {
    }

    /**
     * 根据 uid 从机器人版本详情中选择应使用的版本。
     *
     * @param robot 机器人基础信息，versions 需来自 queryAllVersions=true 的接口结果
     * @param uid   用户标识
     * @return 命中的机器人版本；无可用版本时返回 null
     */
    public static AiRobotVersionBasicResp selectVersionByUid(AiRobotBasicInfoResp robot, String uid) {
        if (robot == null) {
            return null;
        }
        return selectVersionByUid(robot.getVersions(), uid);
    }

    /**
     * 根据 uid 从机器人版本详情列表中选择应使用的版本。
     *
     * <p>只路由状态为 5(生效中) 和 7(灰度中) 的版本。灰度版本按版本号升序累加灰度比例，
     * 使用 uid.hashCode() 映射到 [0, 100) 桶；未命中灰度区间时优先回落到最高版本号的生效版本，
     * 没有生效版本时回落到最高版本号的可用版本。</p>
     *
     * @param versions 机器人版本详情列表
     * @param uid      用户标识
     * @return 命中的机器人版本；无可用版本时返回 null
     */
    public static AiRobotVersionBasicResp selectVersionByUid(List<AiRobotVersionBasicResp> versions, String uid) {
        if (versions == null || versions.isEmpty()) {
            return null;
        }

        List<AiRobotVersionBasicResp> availableVersions = versions.stream()
                .filter(AiRobotVersionGrayUtils::isAvailableVersion)
                .sorted(AiRobotVersionGrayUtils::compareVersionAsc)
                .collect(Collectors.toList());
        if (availableVersions.isEmpty()) {
            return null;
        }
        if (availableVersions.size() == 1) {
            return availableVersions.get(0);
        }

        int bucket = resolveGrayBucket(uid);
        int lowerBound = 0;
        for (AiRobotVersionBasicResp grayVersion : availableVersions) {
            int grayRatio = normalizeGrayRatio(grayVersion.getGrayRatioBefore());
            if (grayRatio <= 0) {
                continue;
            }
            int upperBound = Math.min(MAX_GRAY_RATIO, lowerBound + grayRatio);
            if (bucket >= lowerBound && bucket < upperBound) {
                return grayVersion;
            }
            lowerBound = upperBound;
            if (lowerBound >= MAX_GRAY_RATIO) {
                break;
            }
        }

        return resolveFallbackVersion(availableVersions);
    }

    /**
     * 解析 uid 对应灰度桶。
     */
    private static int resolveGrayBucket(String uid) {
        if (uid == null || uid.trim().isEmpty()) {
            return 0;
        }
        return Math.floorMod(uid.hashCode(), MAX_GRAY_RATIO);
    }

    /**
     * 灰度比例兼容 BigDecimal 配置，按整数百分比处理并限制在 [0, 100]。
     */
    private static int normalizeGrayRatio(BigDecimal grayRatio) {
        if (grayRatio == null || grayRatio.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        return Math.min(MAX_GRAY_RATIO, grayRatio.intValue());
    }

    private static AiRobotVersionBasicResp resolveFallbackVersion(List<AiRobotVersionBasicResp> availableVersions) {
        List<AiRobotVersionBasicResp> effectiveVersions = availableVersions.stream()
                .filter(AiRobotVersionGrayUtils::isEffectiveVersion)
                .collect(Collectors.toList());
        if (!effectiveVersions.isEmpty()) {
            return Collections.max(effectiveVersions, VERSION_COMPARATOR);
        }
        return Collections.max(new ArrayList<>(availableVersions), VERSION_COMPARATOR);
    }

    private static boolean isAvailableVersion(AiRobotVersionBasicResp version) {
        return isEffectiveVersion(version) || isGrayVersion(version);
    }

    private static boolean isEffectiveVersion(AiRobotVersionBasicResp version) {
        return version != null && Integer.valueOf(EFFECTIVE_STATUS).equals(version.getStatus());
    }

    private static boolean isGrayVersion(AiRobotVersionBasicResp version) {
        return version != null && Integer.valueOf(GRAY_RELEASE_STATUS).equals(version.getStatus());
    }

    private static int compareVersionAsc(AiRobotVersionBasicResp left, AiRobotVersionBasicResp right) {
        return VERSION_COMPARATOR.compare(left, right);
    }

    private static final Comparator<AiRobotVersionBasicResp> VERSION_COMPARATOR =
            (left, right) -> {
                Integer leftVersion = left == null ? null : left.getVersion();
                Integer rightVersion = right == null ? null : right.getVersion();
                if (leftVersion == null && rightVersion == null) {
                    return 0;
                }
                if (leftVersion == null) {
                    return -1;
                }
                if (rightVersion == null) {
                    return 1;
                }
                return leftVersion.compareTo(rightVersion);
            };
}
