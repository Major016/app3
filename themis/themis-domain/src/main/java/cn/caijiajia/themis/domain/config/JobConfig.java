package cn.caijiajia.themis.domain.config;

import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.Set;

/**
 * JobConfig
 *
 * @author shijianpeng
 */
@Data
public class JobConfig implements Serializable {
    private static final long serialVersionUID = 9110798689825168511L;
    /**
     * Job拆分数据大小，可用于控制每次跟数据批量交互的数据条数
     */
    private Integer spiltSize;
    /**
     * 需要被中断的Job类型，此配置用于紧急停止正在运行的Job线程
     */
    private Set<String> interruptJobType;

    /**
     * defaultConfig
     *
     * @return JobConfigBO
     */
    public static JobConfig defaultConfig() {
        JobConfig jobConfig = new JobConfig();
        jobConfig.setSpiltSize(500);
        jobConfig.setInterruptJobType(Collections.emptySet());
        return jobConfig;
    }
}
