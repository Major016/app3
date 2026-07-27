package cn.caijiajia.textengine.chat.graph.test.executor;

import cn.caijiajia.textengine.chat.graph.test.annotation.SqlTest;
import org.apache.commons.lang3.StringUtils;
import org.junit.runners.model.FrameworkMethod;
import org.junit.runners.model.InitializationError;
import org.junit.runners.model.Statement;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.TestContextManager;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * SQL 测试执行器。
 *
 * @author AI
 * @since 2026-05-21
 */
public class SqlTestExecutionListener extends SpringJUnit4ClassRunner {

    /**
     * 创建 SQL 测试执行器。
     *
     * @param testClass 测试类
     * @throws InitializationError 初始化异常
     */
    public SqlTestExecutionListener(Class<?> testClass) throws InitializationError {
        super(testClass);
    }

    /**
     * 包装测试方法执行逻辑，在测试前后执行 SQL。
     *
     * @param method 测试方法
     * @param test   测试实例
     * @return 包装后的执行语句
     */
    @Override
    protected Statement methodInvoker(FrameworkMethod method, Object test) {
        Statement baseStatement = super.methodInvoker(method, test);
        return new Statement() {
            @Override
            public void evaluate() throws Throwable {
                SqlTest sqlTest = method.getAnnotation(SqlTest.class);
                String resourcePrefix = getCurrentTestClassResourcePrefix();
                if (sqlTest != null && sqlTest.executeBefore()) {
                    executeSqlFiles(sqlTest.before(), getDataSource(sqlTest.dataSourceBeanName()), resourcePrefix);
                }
                try {
                    baseStatement.evaluate();
                } finally {
                    if (sqlTest != null && sqlTest.executeAfter()) {
                        executeSqlFiles(sqlTest.after(), getDataSource(sqlTest.dataSourceBeanName()), resourcePrefix);
                    }
                }
            }
        };
    }

    /**
     * 获取测试数据源。
     *
     * @param beanName 数据源 Bean 名称
     * @return 数据源
     */
    private DataSource getDataSource(String beanName) {
        TestContextManager manager = getTestContextManager();
        org.springframework.context.ApplicationContext context = manager.getTestContext().getApplicationContext();
        if (StringUtils.isNotBlank(beanName)) {
            return context.getBean(beanName, DataSource.class);
        }
        Map<String, DataSource> dataSources = context.getBeansOfType(DataSource.class);
        if (dataSources.isEmpty()) {
            throw new IllegalStateException("未找到 DataSource Bean");
        }
        if (dataSources.size() == 1) {
            return dataSources.values().iterator().next();
        }
        DataSource primary = dataSources.get("dataSource");
        if (primary != null) {
            return primary;
        }
        throw new IllegalStateException("存在多个 DataSource Bean，请指定 dataSourceBeanName");
    }

    /**
     * 执行 SQL 文件列表。
     *
     * @param sqlFiles       SQL 文件列表
     * @param dataSource     数据源
     * @param resourcePrefix 当前测试类资源前缀
     */
    private void executeSqlFiles(String[] sqlFiles, DataSource dataSource, String resourcePrefix) {
        if (sqlFiles == null || sqlFiles.length == 0) {
            return;
        }
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            for (String sqlFile : sqlFiles) {
                if (StringUtils.isNotBlank(sqlFile)) {
                    executeSqlFile(connection, resolveResourcePath(sqlFile, resourcePrefix));
                }
            }
            connection.commit();
        } catch (SQLException | IOException exception) {
            throw new IllegalStateException("SQL 执行失败", exception);
        }
    }

    /**
     * 执行单个 SQL 文件。
     *
     * @param connection 数据库连接
     * @param sqlFile    SQL 文件路径
     * @throws IOException 读取异常
     * @throws SQLException 执行异常
     */
    private void executeSqlFile(Connection connection, String sqlFile) throws IOException, SQLException {
        List<String> statements = parseSqlStatements(loadSqlFile(sqlFile));
        try (java.sql.Statement statement = connection.createStatement()) {
            for (String sql : statements) {
                if (StringUtils.isNotBlank(sql)) {
                    statement.execute(sql);
                }
            }
        }
    }

    /**
     * 加载 SQL 文件。
     *
     * @param sqlFile SQL 文件路径
     * @return SQL 内容
     * @throws IOException 读取异常
     */
    private String loadSqlFile(String sqlFile) throws IOException {
        ClassPathResource resource = new ClassPathResource(sqlFile);
        if (!resource.exists()) {
            throw new IllegalArgumentException("SQL 文件不存在：" + sqlFile);
        }
        try (InputStream inputStream = resource.getInputStream()) {
            byte[] bytes = inputStream.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    /**
     * 解析 SQL 语句。
     *
     * @param sqlContent SQL 内容
     * @return SQL 语句列表
     */
    private List<String> parseSqlStatements(String sqlContent) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;
        char delimiter = '\0';
        String[] lines = sqlContent.split("\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("--") || trimmed.startsWith("/*")) {
                continue;
            }
            for (int i = 0; i < line.length(); i++) {
                char ch = line.charAt(i);
                if (!inString && (ch == '\'' || ch == '"')) {
                    inString = true;
                    delimiter = ch;
                } else if (inString && ch == delimiter) {
                    inString = false;
                }
                if (!inString && ch == ';') {
                    addStatement(statements, current);
                } else {
                    current.append(ch);
                }
            }
            current.append('\n');
        }
        addStatement(statements, current);
        return statements;
    }

    /**
     * 添加非空 SQL 语句。
     *
     * @param statements SQL 语句列表
     * @param current    当前语句缓冲
     */
    private void addStatement(List<String> statements, StringBuilder current) {
        String sql = current.toString().trim();
        if (StringUtils.isNotBlank(sql)) {
            statements.add(sql);
        }
        current.setLength(0);
    }

    /**
     * 获取当前测试类资源前缀。
     *
     * @return 资源前缀
     */
    private String getCurrentTestClassResourcePrefix() {
        return getTestClass().getJavaClass().getName().replace('.', '/') + "/";
    }

    /**
     * 解析 SQL 资源路径。
     *
     * @param fileName       文件名
     * @param resourcePrefix 当前测试类资源前缀
     * @return 资源路径
     */
    private String resolveResourcePath(String fileName, String resourcePrefix) {
        if (fileName.contains("/")) {
            return fileName;
        }
        return resourcePrefix + "sql/" + fileName;
    }
}
