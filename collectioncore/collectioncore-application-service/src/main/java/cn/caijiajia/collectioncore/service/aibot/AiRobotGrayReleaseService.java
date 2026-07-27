package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import com.google.common.hash.Hashing;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 灰度发布版本控制服务
 * @Author: pf
 * @Date: 2026/3/31 17:26
 */
@Service
@Slf4j
public class AiRobotGrayReleaseService {

    @Autowired
    private AiRobotVersionInfoMapper robotVersionInfoMapper;

    /**
     * 根据用户uid选择机器人版本
     *
     * 算法说明：
     * 1. 使用 MurmurHash3 计算 taskRecordId 的哈希值
     * 2. 对 10000 取模得到 0-9999 的整数
     * 3. 按版本灰度比例累加边界值（5% -> 500, 10% -> 1000）
     * 4. 使用左闭右开区间判断：hashValue < accumulatedBoundary
     * 5. 确保同一 uid 始终选择相同版本
     *
     * @param uid 任务明细数据主键ID
     * @param robotId 机器人ID
     * @return 机器人版本ID
     */
    public AiRobotVersionInfo selectRobotVersion(String uid, String robotId) {
        // 1. 获取该机器人的所有灰度版本和生效版本
        List<AiRobotVersionInfo> versions = getActiveVersions(robotId);

        if (CollectionUtils.isEmpty(versions)) {
            log.error("机器人[{}]没有可用版本", robotId);
            throw new RuntimeException("机器人没有可用版本");
        }

        // 2. 校验版本比例之和是否为100%（运行时校验）
        //validateVersionRatioSum(versions, robotId);

        // 3. 计算哈希值（0-9999）
        int hashValue = calculateHash(uid);

        log.debug("客户uid：[{}]哈希值：{}", uid, hashValue);

        // 4. 按灰度比例累加，使用整数比较
        int accumulatedBoundary = 0;  // 累加边界值（整数）

        for (AiRobotVersionInfo version : versions) {
            // 将灰度比例转换为整数边界值
            // 例如：5.00% -> 500，10.00% -> 1000
            int versionBoundary = version.getGrayRatioBefore()
                    .multiply(new BigDecimal("100"))
                    .intValue();

            accumulatedBoundary += versionBoundary;

            // 左闭右开区间判断：[start, accumulatedBoundary)
            if (hashValue < accumulatedBoundary) {
                log.info("客户uid：[{}]选择版本[{}]（版本ID:{}），灰度比例：{}%，哈希值：{}，边界值：{}",
                        uid, version.getVersion(), version.getId(),
                        version.getGrayRatioBefore(), hashValue, accumulatedBoundary);
                // 返回选中的版本id
                return version;
            }
        }

        // 理论上不会走到这里（如果比例之和为100%且校验通过）
        log.error("客户uid：[{}]未选择到版本，哈希值：{}，累加边界：{}",
                uid, hashValue, accumulatedBoundary);
        throw new RuntimeException("版本选择失败，请联系管理员");
    }

    /**
     * 计算客户uid的哈希值
     * 使用 MurmurHash3 确保分布均匀
     *
     * @param uid 客户uid
     * @return 0-9999 的整数
     */
    private int calculateHash(String uid) {
        // 使用 Google Guava 的 MurmurHash3
        int hash = Hashing.murmur3_32_fixed()
                .hashString(uid,
                        StandardCharsets.UTF_8).asInt();
        // 取绝对值并对 10000 取模，得到 0-9999 的整数
        return Math.abs(hash) % 10000;
    }

    /**
     * 校验版本比例之和是否为100%
     */
    private void validateVersionRatioSum(List<AiRobotVersionInfo> versions, String robotId) {
        BigDecimal totalRatio = versions.stream()
                .map(AiRobotVersionInfo::getGrayRatioBefore)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 使用 compareTo 比较，避免浮点数精度问题
        if (totalRatio.compareTo(new BigDecimal("100.00")) != 0) {
            log.error("机器人[{}]版本比例之和不为100%，当前为：{}，版本列表：{}",
                    robotId, totalRatio, versions);
            throw new RuntimeException("机器人版本配置异常，比例之和不为100%");
        }
    }

    /**
     * 查询机器人的所有生效中和灰度中的版本
     * 按灰度比例升序，版本号降序排序
     */
    private List<AiRobotVersionInfo> getActiveVersions(String robotId) {
        return robotVersionInfoMapper.selectActiveVersions(robotId);
    }


}
