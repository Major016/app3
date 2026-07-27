package cn.caijiajia.aresjob.service.auth;

import cn.caijiajia.aresjob.ares.mapper.PlcDepartmentExtMapper;
import cn.caijiajia.aresjob.configuration.Configs;
import cn.caijiajia.collectionbase.config.CollectionRedisKey;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.redis.client.IRedisClient;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.redis.connection.RedisStringCommands;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.types.Expiration;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

/**
 * Dept Auth
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class DeptAuthService {
    @Resource
    private PlcDepartmentExtMapper plcDepartmentExtMapper;
    @Resource(name = "aresJobObject")
    private IRedisClient<String, Object> redisClient;
    @Resource
    private Configs configs;

    /**
     * 初始化部门的路径信息
     *
     * @return int
     */
    public int tryInitDeptAuth() {
        try {
            List<DepartmentTreeVo> departmentList = plcDepartmentExtMapper.selectSimpleAll();
            if (CollectionUtils.isEmpty(departmentList)) {
                return 0;
            }
            // 转树
            List<DepartmentTreeVo> departmentTreeVoList = this.toDepartmentTree(departmentList);
            // dfs遍历树，组装机构名称路径
            List<List<String>> allPathList = new ArrayList<>();
            List<String> currentPathList = new ArrayList<>();
            for (DepartmentTreeVo root : departmentTreeVoList) {
                this.dfsDepartmentTreeForDeptNamePath(root, currentPathList, allPathList);
            }
            this.initAllDeptAuth(allPathList);
            log.info("dept auth done,size:{}", departmentList.size());
            return departmentList.size();
        } catch (Exception e) {
            log.error("dept auth error", e);
            return 0;
        }
    }

    /**
     * 初始化部门的路径信息
     *
     * @param allPathList 部门的路径信息
     */
    @SuppressWarnings("unchecked")
    public void initAllDeptAuth(List<List<String>> allPathList) {
        List<List<List<String>>> allDataPage = Lists.partition(allPathList, configs.getAresJobRedisPipelinedSize());
        allDataPage.forEach(item ->
                redisClient.getRedisOps().executePipelined((RedisCallback<String>) redisConnection -> {
                    RedisSerializer<String> keySerializer = (RedisSerializer<String>) redisClient.getRedisOps().getKeySerializer();
                    RedisSerializer<Object> valueSerializer = (RedisSerializer<Object>) redisClient.getRedisOps().getValueSerializer();
                    // 计算Redis到期时间：当日到期
                    DateTime dateTime = DateUtil.endOfDay(new Date());
                    long expiredTime = DateUtil.between(new Date(), dateTime, DateUnit.SECOND);
                    item.forEach(pathList -> {
                        String key = CollectionRedisKey.Auth.CACHE_DEPT_PREFIX + pathList.get(pathList.size() - 1);
                        String value = String.join("-", pathList);
                        // 保存数据进redis
                        redisConnection.set(Objects.requireNonNull(keySerializer.serialize(key)), Objects.requireNonNull(valueSerializer.serialize(value)),
                                Expiration.seconds(expiredTime), RedisStringCommands.SetOption.UPSERT);
                        log.info("dept-redis,key:{},value:{}", key, value);
                    });
                    return null;
                }));
    }

    /**
     * dfs遍历树，组装机构名称路径
     *
     * @param current         当前节点
     * @param currentPathList 当前路径
     * @param allPathList     全部树路径
     */
    private void dfsDepartmentTreeForDeptNamePath(DepartmentTreeVo current, List<String> currentPathList, List<List<String>> allPathList) {
        if (current == null) {
            return;
        }
        currentPathList.add(current.getId().toString());
        // current path to the list
        allPathList.add(new ArrayList<>(currentPathList));
        for (DepartmentTreeVo child : current.getChildren()) {
            this.dfsDepartmentTreeForDeptNamePath(child, new ArrayList<>(currentPathList), allPathList);
        }
    }

    /**
     * 构造部门机构树
     *
     * @param items 条目列表
     * @return 部门机构树
     */
    private List<DepartmentTreeVo> toDepartmentTree(List<DepartmentTreeVo> items) {
        if (CollectionUtils.isEmpty(items)) {
            return new ArrayList<>();
        }
        Map<Long, List<DepartmentTreeVo>> map = new HashMap<>();
        List<DepartmentTreeVo> topDeptVoList = new ArrayList<>();
        for (DepartmentTreeVo dept : items) {
            Long parentId = dept.getParentId();
            // 一般只有一个父级为null或0
            if (parentId == null || parentId.equals(0L)) {
                topDeptVoList.add(dept);
                continue;
            }
            if (map.containsKey(parentId)) {
                map.get(parentId).add(dept);
            } else {
                List<DepartmentTreeVo> mapVal = new ArrayList<>();
                mapVal.add(dept);
                map.put(parentId, mapVal);
            }
        }
        // 顶层部门
        this.findChildren(topDeptVoList, map);
        return topDeptVoList;
    }

    /**
     * 递归获取子机构
     *
     * @param curList     curList
     * @param deptTreeMap deptTreeMap
     */
    private void findChildren(List<DepartmentTreeVo> curList, Map<Long, List<DepartmentTreeVo>> deptTreeMap) {
        for (DepartmentTreeVo self : curList) {
            Long deptId = self.getId();
            if (deptTreeMap.containsKey(deptId)) {
                List<DepartmentTreeVo> children = deptTreeMap.get(deptId);
                self.setChildren(children);
                findChildren(children, deptTreeMap);
            }
        }
    }

}
