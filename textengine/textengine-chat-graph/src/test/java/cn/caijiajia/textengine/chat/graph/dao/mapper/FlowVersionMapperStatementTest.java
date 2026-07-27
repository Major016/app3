package cn.caijiajia.textengine.chat.graph.dao.mapper;

import cn.caijiajia.textengine.chat.graph.dao.pojo.FlowVersion;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.Configuration;
import org.junit.Test;

import java.io.InputStream;

import static org.junit.Assert.assertTrue;

/**
 * 流程版本 Mapper 语句注册测试。
 *
 * @author AI
 * @since 2026-05-11
 */
public class FlowVersionMapperStatementTest {

    /**
     * 验证查询生效版本与采样配置的自定义 SQL 已注册。
     *
     * @throws Exception XML 资源读取或解析失败时抛出
     */
    @Test
    public void selectEffectiveVersionsWithSamplingShouldBeRegistered() throws Exception {
        Configuration configuration = new Configuration();
        configuration.getTypeAliasRegistry().registerAlias(FlowVersion.class);

        try (InputStream inputStream = Resources.getResourceAsStream(FlowVersionMapper.class.getName().replace('.', '/')
                + ".xml")) {
            XMLMapperBuilder xmlMapperBuilder = new XMLMapperBuilder(inputStream, configuration,
                    FlowVersionMapper.class.getName().replace('.', '/') + ".xml", configuration.getSqlFragments());
            xmlMapperBuilder.parse();
        }

        assertTrue(configuration.hasStatement(FlowVersionMapper.class.getName()
                + ".selectEffectiveVersionsWithSampling"));
    }
}
