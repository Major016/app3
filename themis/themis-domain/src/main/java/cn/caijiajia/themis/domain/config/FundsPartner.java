package cn.caijiajia.themis.domain.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;

/**
 * 资金方信息
 *
 * @author GengZhuozhuo
 * @date 2019 -03-07
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FundsPartner {

    private String bankName;

    private String bankCode;

    private String assetName;


    private String assetId;


    private String funderAttribute;


    private String assetsAttribute;


    private boolean totalSwitch = false;


    private boolean publishStatus = false;

    private HashMap<String,Object> filterResults;

    /**
     * Check data.
     */
    public void checkData() {

        if (StringUtils.isBlank(bankCode)) {
            throw new IllegalArgumentException("资金方编号不能为空");
        }

        if (StringUtils.isBlank(assetId)) {
            throw new IllegalArgumentException("资方产品编号不能为空");
        }

        if (StringUtils.isBlank(funderAttribute)) {
            throw new IllegalArgumentException("资金方属性不能为空");
        }

        if (StringUtils.isBlank(assetsAttribute)) {
            throw new IllegalArgumentException("资产属性不能为空");
        }

    }
}
