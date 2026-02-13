package com.supermarketmaster.generator;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.fill.Column;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 代码生成器类
 **/

public class CodeGenerator {

    // 数据库配置
    private static final String URL = "jdbc:mysql://localhost:3306/supermarket_db?useSSL=false&serverTimezone=Asia/Shanghai";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "12345";

    // 项目配置
    private static final String PROJECT_PATH = System.getProperty("user.dir");
    private static final String AUTHOR = "超市管理系统";

    // 包名配置
    private static final String PARENT_PACKAGE = "com.supermarketmaster";

    // 需要生成的表名
    private static final List<String> TABLES = Arrays.asList(
            "user",
            "goods",
            "category",
            "order",
            "order_item",
            "inventory_operation"
    );

    public static void main(String[] args) {
        generateCode();
    }

    private static void generateCode() {
        DataSourceConfig.Builder dataSourceConfig = new DataSourceConfig.Builder(URL, USERNAME, PASSWORD);

        FastAutoGenerator.create(dataSourceConfig)
                // 全局配置
                .globalConfig((scanner, builder) -> {
                    builder .outputDir(PROJECT_PATH + "/src/main/java") // 输出路径
                            .dateType(DateType.TIME_PACK) // 使用Java8的时间类型
                            .commentDate("yyyy-MM-dd") // 注释日期格式
                            .disableOpenDir() // 生成后不打开目录
                            .fileOverride() // 覆盖已生成文件
                            .enableSwagger(); // 开启swagger
                })
                // 包配置
                .packageConfig((scanner, builder) -> {
                    builder.parent(PARENT_PACKAGE) // 父包名
                            .moduleName("") // 模块名
                            .entity("entity") // 实体包名
                            .service("service") // 服务包名
                            .serviceImpl("service.impl") // 服务实现包名
                            .mapper("mapper") // mapper包名
                            .controller("controller") // 控制器包名
                            .xml("mapper.xml") // xml包名
                            .pathInfo(Collections.singletonMap(OutputFile.xml,
                                    PROJECT_PATH + "/src/main/resources/mapper")); // xml文件路径
                })
                // 策略配置
                .strategyConfig((scanner, builder) -> {
                    builder.addInclude(TABLES) // 设置需要生成的表名
                            .addTablePrefix("t_", "sys_") // 设置过滤表前缀

                            // Entity策略配置
                            .entityBuilder()
                            .enableLombok() // 启用Lombok
                            .enableTableFieldAnnotation() // 生成字段注解
                            .idType(IdType.AUTO) // 主键策略
                            .addTableFills(
                                    new Column("create_time", FieldFill.INSERT), // 创建时间自动填充
                                    new Column("update_time", FieldFill.INSERT_UPDATE) // 更新时间自动填充
                            )
                            .enableChainModel() // 开启链式模型
                            .logicDeleteColumnName("deleted") // 逻辑删除字段
                            .versionColumnName("version") // 乐观锁字段

                            // Controller策略配置
                            .controllerBuilder()
                            .enableRestStyle() // 开启生成@RestController控制器
                            .enableHyphenStyle() // 开启驼峰转连字符
                            .formatFileName("%sController") // 控制器命名格式

                            // Service策略配置
                            .serviceBuilder()
                            .formatServiceFileName("%sService") // 服务接口命名格式
                            .formatServiceImplFileName("%sServiceImpl") // 服务实现命名格式

                            // Mapper策略配置
                            .mapperBuilder()
                            .enableMapperAnnotation() // 开启@Mapper注解
                            .enableBaseResultMap() // 启用BaseResultMap生成
                            .enableBaseColumnList() // 启用BaseColumnList生成
                            .formatMapperFileName("%sMapper") // mapper命名格式
                            .formatXmlFileName("%sMapper"); // xml命名格式
                })
                // 模板配置（使用Freemarker）
                .templateEngine(new FreemarkerTemplateEngine())
                .execute();
    }
}