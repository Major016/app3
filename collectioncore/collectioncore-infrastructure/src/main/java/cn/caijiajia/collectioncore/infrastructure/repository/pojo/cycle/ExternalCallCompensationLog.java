package cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle;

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
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/02
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "exception_compensation")
public class ExternalCallCompensationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String beanName;

    private String channel;

    private String interfaceKey;

    private String param;

    private String bizId;

    private Integer compensationNum;

    private int status;

    private Date createdAt;

    private Date updatedAt;
}
