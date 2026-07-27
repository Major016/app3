package cn.caijiajia.collectioncore.service.cycle;

/**
 * @author liuxiang2640
 * @date 2022/4/16
 * description: 补偿业务实现规范接口
 */
public interface CompensateService {

    /**
     * 添加补偿任务
     * @param methodParam 参数
     */
    void addCompensateTask(String methodParam);

    /**
     * InvokeExceptionUniversalCompensationJob 处反射调用
     * 补偿方法
     * @param param
     * @return
     */
    boolean compensate(String param);
}
