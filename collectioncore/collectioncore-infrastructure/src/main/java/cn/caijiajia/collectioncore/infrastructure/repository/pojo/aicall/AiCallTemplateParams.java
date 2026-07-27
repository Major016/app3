package cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * @author xiongzixuan
 * @date 2021/7/12 5:54 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name="ai_call_template_params")
public class AiCallTemplateParams {

    /**
     * 主键id
     */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * 参数key
     */
    private String paramKey;

    /**
     * 参数名字
     */
    private String paramName;

    /**
     * 标签key
     */
    private String featureKey;

    /**
     * 取数来源
     */
    private String fetchValueSource;

    /**
     * 可见性,0不可见，1可见
     */
    private String visible;

    /**
     * 删除标记
     */
    private Boolean delFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;


    /**
     * 更新时间
     */
    private Date updatedAt;

    /**
     * 更新人
     *
     */
    private String updatedBy;

    /**
     * 是否强校验
     */
    private Boolean required;
    /**
     * 非强校验时兜底默认值
     */
    private String defaultValue;




}
