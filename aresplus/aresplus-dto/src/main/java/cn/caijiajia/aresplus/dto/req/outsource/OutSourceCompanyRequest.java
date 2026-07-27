package cn.caijiajia.aresplus.dto.req.outsource;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * OutSourceCompanyRequest
 *
 * @author shijianpeng
 */
@Data
public class OutSourceCompanyRequest implements Serializable {
    private static final long serialVersionUID = 6597506870940837495L;
    /**
     * companyIdList
     */
    private List<Long> companyIdList;
    /**
     * 公司Id
     */
    private Long id;
    /**
     * 公司Code
     */
    private String companyCode;
}
