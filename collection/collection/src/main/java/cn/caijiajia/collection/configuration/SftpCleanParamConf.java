package cn.caijiajia.collection.configuration;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.base.Preconditions;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

/**
 * sftp定期清理对象
 *
 * @author fanisty
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class SftpCleanParamConf {

    /** 用户名 */
    private String username;

    /** 地址 */
    private String host;

    /** 密码 */
    private String password;

    /** 端口 */
    private Integer port;

    /** 路径 */
    private String path;

    /** 文件名(包含文件夹) */
    private String fileName;

    /** 清理时间-距今 */
    private Integer days;

    public void validityCheck() {
        try {
            Preconditions.checkArgument(StringUtils.isNotBlank(this.username), "sftp用户名为空");
            Preconditions.checkArgument(StringUtils.isNotBlank(this.host), "sftp地址为空");
            Preconditions.checkArgument(StringUtils.isNotBlank(this.password), "sftp登录密码为空");
            Preconditions.checkArgument(StringUtils.isNotBlank(this.path), "sftp路径为空");
            Preconditions.checkArgument(this.port != null, "sftp端口为空");
        } catch (Exception e) {
            throw new CjjClientException(500, e.getMessage());
        }
    }
}
