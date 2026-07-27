package cn.caijiajia.collection.configuration;/**
 * @Auther: changyong
 * @Date: 2018/10/12 11:19
 * @Description:
 */

import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 *
 * @author changyong
 * @date 2018/10/12 | 上午11:19
 *
 * @Description
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class XingYePackConf {

    private Integer threadNum = 20;
    private Integer pageSize = 500;

    private String sftpPath;

    private List<String> emails = Lists.newArrayList();

    private String downurl;

}
