package cn.fintecher.fplms.common.config;

import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.Parameter;

import java.util.ArrayList;
import java.util.List;

/**
 * BaseConfig
 *
 * @author qijigui
 */
@Configuration
public class BaseConfig {

    // 将参数名定义为常量，以提高代码的可读性和可维护性
    private static final String USER_TOKEN_HEADER = "X-UserToken";
    private static final String TOKEN_DESCRIPTION = "token";
    private static final String STRING_MODEL_REF = "string";
    private static final boolean TOKEN_REQUIRED = false;

    /**
     * 设置请求头中的用户令牌参数。
     * 返回不可修改的参数列表，以防止外部修改。
     *
     * @return 不可修改的参数列表。
     */
    public List<Parameter> setHeaderToken() {
        // 使用ParameterBuilder构建参数
        ParameterBuilder tokenPar = new ParameterBuilder()
                .name(USER_TOKEN_HEADER)
                .description(TOKEN_DESCRIPTION)
                .modelRef(new ModelRef(STRING_MODEL_REF))
                .parameterType("header")
                .required(TOKEN_REQUIRED);

        // 创建一个新的列表来容纳参数，以避免返回内部状态
        List<Parameter> pars = new ArrayList<>();
        pars.add(tokenPar.build());
        return java.util.Collections.unmodifiableList(pars);
    }

}
