# ReportGenerate 代码阅读指南（Java 初学者版）

这份文档帮你按“一个功能一条线”的方式阅读本项目代码。项目根包是 `com.company.dgp`，当前最值得读的模块是 `common`、`file`、`template`、`report`。

## 1. 项目整体做什么

ReportGenerate 是一个 Spring Boot 后端项目，用来支撑报告生成平台。当前代码已经实现了：

- 文件管理：上传文件、保存文件元数据、生成临时访问 URL、逻辑删除。
- 模板管理：上传 Word 模板、解析模板变量、启用/禁用/删除模板。
- 报告查询：分页查询报告、查看报告详情/版本、生成预览和下载 URL。
- 通用能力：统一响应、统一异常、请求 ID、Redis 缓存/锁/队列、MyBatis 配置。

README 中提到的 `agent`、`knowledge`、`orchestrator`、`project`、`render`、`audit`、`auth` 当前大多还是包占位，还没有主要业务实现。

## 2. 推荐阅读顺序

先读配置，再读入口，再沿着接口调用链往下追。

| 顺序 | 文件 | 作用 |
| --- | --- | --- |
| 1 | `README.md` | 了解业务架构、模块边界、设计目标 |
| 2 | `pom.xml` | 看项目依赖：Spring Boot、MyBatis、Redis、MinIO、Flyway、MySQL |
| 3 | `src/main/resources/application.yml` | 看端口、数据库、Redis、MinIO、MyBatis XML 路径 |
| 4 | `src/main/java/com/company/dgp/DgpApplication.java` | Spring Boot 启动入口 |
| 5 | `src/main/java/com/company/dgp/common` | 通用响应、异常、请求 ID、Redis、MyBatis 配置 |
| 6 | `src/main/java/com/company/dgp/file` | 文件模块 |
| 7 | `src/main/java/com/company/dgp/template` | 模板模块 |
| 8 | `src/main/java/com/company/dgp/report` | 报告模块 |

## 3. 项目的典型分层

这个项目是模块化单体。一个模块内部通常这样分层：

```text
controller -> application -> repository -> mapper -> mapper XML -> MySQL
```

如果涉及文件存储，会额外经过：

```text
application -> infra/StorageAdapter -> MinIO
```

各目录含义：

| 目录 | 含义 | 初学者重点 |
| --- | --- | --- |
| `controller` | HTTP 接口入口 | 看接口路径、参数、返回值 |
| `application` | 业务用例编排 | 最重要，看业务流程 |
| `domain` | 领域对象/状态常量 | 看业务字段和状态 |
| `dto` | 请求/响应对象 | 看前端传什么、后端返回什么 |
| `repository` | 面向业务的数据访问接口 | 隔离业务和 MyBatis |
| `mapper` | MyBatis Java 接口 | 和 XML SQL 对应 |
| `infra` | 外部技术适配 | 例如 MinIO |
| `parser` | 专门解析能力 | 当前用于解析 Word 模板变量 |

## 4. 启动入口

文件：`src/main/java/com/company/dgp/DgpApplication.java`

```java
@SpringBootApplication
public class DgpApplication {
    public static void main(String[] args) {
        SpringApplication.run(DgpApplication.class, args);
    }
}
```

它的作用是启动 Spring Boot 应用。`@SpringBootApplication` 会扫描 `com.company.dgp` 包下的 Controller、Service、Repository、Component 等组件。

## 5. common 通用模块

### 5.1 ApiResponse

文件：`src/main/java/com/company/dgp/common/result/ApiResponse.java`

作用：统一接口响应格式。

```json
{
  "code": 0,
  "message": "success",
  "data": {},
  "requestId": "..."
}
```

重点方法：

| 方法 | 作用 |
| --- | --- |
| `success(T data)` | 返回成功响应 |
| `success(T data, String requestId)` | 返回成功响应，并带请求 ID |
| `failure(int code, String message, String requestId)` | 返回失败响应 |

关联文件：各 Controller、`GlobalExceptionHandler.java`。

### 5.2 PageResult

文件：`src/main/java/com/company/dgp/common/result/PageResult.java`

作用：统一分页返回结果，包含 `records`、`total`、`pageNum`、`pageSize`。

关联文件：

- `TemplateApplicationService.pageTemplates(...)`
- `ReportApplicationService.pageReports(...)`

### 5.3 BusinessException

文件：`src/main/java/com/company/dgp/common/exception/BusinessException.java`

作用：业务异常。比如“文件不存在”“模板不存在”“报告格式不合法”。

它有一个 `code` 字段，表示业务错误码。

### 5.4 GlobalExceptionHandler

文件：`src/main/java/com/company/dgp/common/exception/GlobalExceptionHandler.java`

作用：统一处理 Controller 抛出的异常。

| 方法 | 作用 |
| --- | --- |
| `handleBusinessException(...)` | 处理业务异常，返回 400 |
| `handleValidationException(...)` | 处理参数校验异常，返回 400 |
| `handleException(...)` | 处理未知异常，返回 500 |

你可以理解为：Service 里抛出 `BusinessException`，最终会在这里变成统一 JSON 响应。

### 5.5 RequestIdFilter

文件：`src/main/java/com/company/dgp/common/config/RequestIdFilter.java`

作用：每个请求都保证有一个 `X-Request-Id`。

重点方法：

| 方法 | 作用 |
| --- | --- |
| `doFilterInternal(...)` | 如果请求头没有 `X-Request-Id`，就生成 UUID，并写入响应头 |

Controller 中常见的 `request.getRequestId()` 就和这个链路有关。

### 5.6 MyBatisConfig 和 DgpMapper

文件：

- `src/main/java/com/company/dgp/common/config/MyBatisConfig.java`
- `src/main/java/com/company/dgp/common/mapper/DgpMapper.java`

`DgpMapper` 是一个空接口，作用是“标记哪些接口是 MyBatis Mapper”。

`MyBatisConfig` 中：

```java
@MapperScan(basePackages = "com.company.dgp", markerInterface = DgpMapper.class)
```

意思是扫描 `com.company.dgp` 下所有继承 `DgpMapper` 的 Mapper 接口。

### 5.7 Redis 工具类

文件：

- `RedisKeys.java`
- `RedisCacheService.java`
- `RedisLockService.java`
- `RedisQueueService.java`

| 类 | 作用 |
| --- | --- |
| `RedisKeys` | 统一生成 Redis key |
| `RedisCacheService` | 封装字符串/JSON 缓存 |
| `RedisLockService` | 封装 Redis 分布式锁 |
| `RedisQueueService` | 封装 Redis List 队列 |

当前它们更多是基础设施，后续异步报告生成任务会用到队列和锁。

## 6. file 文件模块

文件模块负责：文件上传到 MinIO，文件元数据保存到 MySQL，下载时生成临时访问 URL。

### 6.1 文件上传调用链

```text
FileController.upload
  -> FileFacade.upload
  -> FileApplicationService.upload
  -> StorageAdapter.upload
  -> MinioStorageAdapter.upload
  -> FileObjectRepository.save
  -> MyBatisFileObjectRepository.save
  -> FileObjectMapper.insert
  -> mapper/file/FileObjectMapper.xml
  -> file_object 表
```

### 6.2 FileController

文件：`src/main/java/com/company/dgp/file/controller/FileController.java`

| 接口 | 方法 | 作用 |
| --- | --- | --- |
| `POST /api/files` | `upload(...)` | 上传文件 |
| `GET /api/files/{fileId}` | `getFile(...)` | 查询文件元数据 |
| `GET /api/files/{fileId}/access-url` | `accessUrl(...)` | 生成临时访问 URL |
| `DELETE /api/files/{fileId}` | `delete(...)` | 逻辑删除文件 |

Controller 只接收 HTTP 参数，然后调用 `FileFacade`，不直接写复杂业务逻辑。

### 6.3 FileFacade

文件：`src/main/java/com/company/dgp/file/application/FileFacade.java`

作用：文件模块对外暴露的接口。其他模块要用文件能力时，应该调用它，而不是直接调用文件 Mapper。

主要方法：

| 方法 | 作用 |
| --- | --- |
| `upload(...)` | 上传文件并保存元数据 |
| `getFile(...)` | 查询文件 |
| `generateDownloadUrl(...)` | 生成下载 URL |
| `delete(...)` | 逻辑删除文件 |
| `deleteObject(...)` | 删除 MinIO 对象并更新状态 |

实现类是 `FileApplicationService`。

### 6.4 FileApplicationService

文件：`src/main/java/com/company/dgp/file/application/FileApplicationService.java`

这是文件模块核心业务类。

| 方法 | 作用 |
| --- | --- |
| `upload(...)` | 校验参数，读取文件，生成文件编码，计算 hash，上传 MinIO，保存元数据 |
| `saveMetadata(...)` | 保存 `file_object` 表记录 |
| `getFile(...)` | 根据 ID 查询文件，不存在抛异常 |
| `generateDownloadUrl(...)` | 校验文件状态，然后生成 MinIO 预签名 URL |
| `delete(...)` | 只把数据库状态改为 `DELETED` |
| `deleteObject(...)` | 删除 MinIO 对象，并把数据库状态改为 `DELETED` |
| `validateUploadCommand(...)` | 校验业务类型、文件名、文件大小、扩展名 |
| `buildDefaultObjectName(...)` | 生成 MinIO 对象路径 |
| `sha256(...)` | 计算文件 hash |
| `nextFileCode()` | 生成文件编码 |

注意 `upload(...)` 上有 `@Transactional`，说明这里是一个事务边界。如果 MinIO 上传成功，但保存数据库失败，会调用 `storageAdapter.delete(objectName)` 清理对象。

### 6.5 file 的 domain/dto/repository/infra

| 文件 | 作用 |
| --- | --- |
| `FileObject.java` | 文件元数据对象，对应 `file_object` 表 |
| `FileBizType.java` | 文件业务类型：`TEMPLATE`、`REFERENCE`、`REPORT`、`PREVIEW`、`OTHER` |
| `FileObjectStatus.java` | 文件状态常量 |
| `FileUploadCommand.java` | 上传文件时 Service 接收的命令对象 |
| `FileObjectResponse.java` | 文件信息响应对象 |
| `FileAccessUrlResponse.java` | 文件访问 URL 响应对象 |
| `FileObjectRepository.java` | 文件数据访问接口 |
| `MyBatisFileObjectRepository.java` | Repository 的 MyBatis 实现 |
| `FileObjectMapper.java` | MyBatis Mapper 接口 |
| `FileObjectMapper.xml` | SQL 实现 |
| `StorageAdapter.java` | 存储适配接口 |
| `MinioStorageAdapter.java` | MinIO 实现 |
| `MinioStorageProperties.java` | MinIO 配置映射 |

## 7. template 模板模块

模板模块负责上传 Word 模板、保存模板记录、解析模板变量、管理模板状态。

### 7.1 上传模板调用链

```text
TemplateController.createTemplate
  -> TemplateFacade.createTemplate
  -> TemplateApplicationService.createTemplate
  -> TemplateRepository.save
  -> FileFacade.upload
  -> FileApplicationService.upload
  -> TemplateVariableParser.parse
  -> WordTemplateVariableParser.parse
  -> TemplateRepository.replaceVariables
  -> TemplateVariableMapper.batchInsert
```

### 7.2 TemplateController

文件：`src/main/java/com/company/dgp/template/controller/TemplateController.java`

| 接口 | 方法 | 作用 |
| --- | --- | --- |
| `POST /api/templates` | `createTemplate(...)` | 上传并创建模板 |
| `GET /api/templates` | `listTemplates(...)` | 分页查询模板 |
| `GET /api/templates/{templateId}` | `getTemplate(...)` | 查询模板详情 |
| `GET /api/templates/{templateId}/variables` | `listVariables(...)` | 查询模板变量 |
| `PUT /api/templates/{templateId}/variables` | `updateVariables(...)` | 手动更新模板变量 |
| `GET /api/templates/{templateId}/download-url` | `downloadUrl(...)` | 生成模板下载 URL |
| `POST /api/templates/{templateId}/enable` | `enable(...)` | 启用模板 |
| `POST /api/templates/{templateId}/disable` | `disable(...)` | 禁用模板 |
| `DELETE /api/templates/{templateId}` | `delete(...)` | 删除模板 |

### 7.3 TemplateApplicationService

文件：`src/main/java/com/company/dgp/template/application/TemplateApplicationService.java`

这是模板模块核心业务类。最重要的方法是 `createTemplate(...)`。

| 方法 | 作用 |
| --- | --- |
| `createTemplate(...)` | 创建模板完整流程：校验、保存模板、上传文件、解析变量、保存变量 |
| `getTemplate(...)` | 查询模板详情和变量 |
| `listTemplates(...)` | 查询模板列表 |
| `pageTemplates(...)` | 分页查询模板 |
| `listVariables(...)` | 查询模板变量 |
| `updateVariables(...)` | 替换模板变量 |
| `generateDownloadUrl(...)` | 调用文件模块生成模板文件下载 URL |
| `enable(...)` | 状态改为 `ENABLED` |
| `disable(...)` | 状态改为 `DISABLED` |
| `delete(...)` | 删除模板、变量，并逻辑删除模板文件 |
| `validateCreateCommand(...)` | 校验模板创建参数 |
| `toVariables(...)` | 把解析出的变量名转成 `TemplateVariable` |
| `buildTemplateObjectName(...)` | 生成模板文件对象路径 |

`createTemplate(...)` 体现了跨模块协作：模板模块不直接碰 MinIO，而是调用 `FileFacade.upload(...)`。

### 7.4 WordTemplateVariableParser

文件：`src/main/java/com/company/dgp/template/parser/WordTemplateVariableParser.java`

作用：从 docx 文件中解析模板变量。

支持两种变量格式：

```text
${projectName}
{{projectName}}
```

重点方法：

| 方法 | 作用 |
| --- | --- |
| `parse(...)` | 入口方法，从 docx 中解析变量列表 |
| `isWordXml(...)` | 判断 zip entry 是否是 Word XML |
| `extractXml(...)` | 读取 XML 内容 |
| `collectVariables(...)` | 收集变量 |
| `joinTextNodes(...)` | 合并 Word 文本节点 |
| `collectFromText(...)` | 用正则提取变量名 |
| `unescapeXml(...)` | 处理 XML 转义字符 |

### 7.5 template 的 domain/dto/repository

| 文件 | 作用 |
| --- | --- |
| `Template.java` | 模板主对象，对应 `template` 表 |
| `TemplateVariable.java` | 模板变量对象，对应 `template_variable` 表 |
| `TemplateStatus.java` | 模板状态：`DRAFT`、`ENABLED`、`DISABLED` |
| `TemplateCreateCommand.java` | 创建模板命令对象 |
| `TemplateResponse.java` | 模板详情响应 |
| `TemplateVariableResponse.java` | 模板变量响应 |
| `TemplateVariableUpdateRequest.java` | 更新模板变量请求体 |
| `TemplateRepository.java` | 模板数据访问接口 |
| `MyBatisTemplateRepository.java` | Repository 实现 |
| `TemplateMapper.java` | 模板 Mapper 接口 |
| `TemplateVariableMapper.java` | 模板变量 Mapper 接口 |
| `TemplateMapper.xml` | 模板 SQL |
| `TemplateVariableMapper.xml` | 模板变量 SQL |

## 8. report 报告模块

报告模块当前主要做“查询已有报告”和“生成报告文件访问 URL”，还没有实现完整报告生成流程。

### 8.1 查询报告列表调用链

```text
ReportController.listReports
  -> ReportFacade.pageReports
  -> ReportApplicationService.pageReports
  -> ReportRepository.findByCondition
  -> MyBatisReportRepository.findByCondition
  -> ReportMapper.selectByCondition
  -> mapper/report/ReportMapper.xml
  -> report 表
```

### 8.2 生成报告下载 URL 调用链

```text
ReportController.downloadUrl
  -> ReportFacade.generateDownloadUrl
  -> ReportApplicationService.generateDownloadUrl
  -> ReportRepository.findById
  -> ReportRepository.findVersionById
  -> FileFacade.generateDownloadUrl
  -> FileApplicationService.generateDownloadUrl
  -> MinioStorageAdapter.generatePresignedGetUrl
```

### 8.3 ReportController

文件：`src/main/java/com/company/dgp/report/controller/ReportController.java`

| 接口 | 方法 | 作用 |
| --- | --- | --- |
| `GET /api/reports` | `listReports(...)` | 分页查询报告 |
| `GET /api/reports/{reportId}` | `getReport(...)` | 查询报告详情和当前版本 |
| `GET /api/reports/{reportId}/versions` | `listVersions(...)` | 查询报告版本列表 |
| `GET /api/reports/{reportId}/preview-url` | `previewUrl(...)` | 生成报告预览 URL |
| `GET /api/reports/{reportId}/download-url` | `downloadUrl(...)` | 生成报告下载 URL |
| `DELETE /api/reports/{reportId}` | `delete(...)` | 逻辑删除报告 |

### 8.4 ReportApplicationService

文件：`src/main/java/com/company/dgp/report/application/ReportApplicationService.java`

| 方法 | 作用 |
| --- | --- |
| `pageReports(...)` | 分页查询报告 |
| `getReport(...)` | 查询报告和当前版本 |
| `listVersions(...)` | 查询报告版本列表 |
| `generatePreviewUrl(...)` | 找 preview 文件或 PDF 文件，生成预览 URL |
| `generateDownloadUrl(...)` | 根据 PDF/DOCX/MARKDOWN 选择文件，生成下载 URL |
| `delete(...)` | 逻辑删除报告和版本 |
| `findReport(...)` | 查询报告，不存在抛异常 |
| `findCurrentVersion(...)` | 查询并校验当前版本 |
| `normalizeFormat(...)` | 校验下载格式 |
| `fileIdForFormat(...)` | 根据格式选择文件 ID |

### 8.5 report 的 domain/dto/repository

| 文件 | 作用 |
| --- | --- |
| `Report.java` | 报告主对象，对应 `report` 表 |
| `ReportVersion.java` | 报告版本对象，对应 `report_version` 表 |
| `ReportStatus.java` | 报告状态常量 |
| `ReportExportFormat.java` | 导出格式：`PDF`、`DOCX`、`MARKDOWN` |
| `ReportQueryRequest.java` | 报告查询条件 |
| `ReportResponse.java` | 报告基础响应 |
| `ReportDetailResponse.java` | 报告详情响应 |
| `ReportVersionResponse.java` | 报告版本响应 |
| `ReportAccessUrlResponse.java` | 预览/下载 URL 响应 |
| `ReportRepository.java` | 报告数据访问接口 |
| `MyBatisReportRepository.java` | Repository 实现 |
| `ReportMapper.java` | 报告 Mapper 接口 |
| `ReportVersionMapper.java` | 报告版本 Mapper 接口 |
| `ReportMapper.xml` | 报告 SQL |
| `ReportVersionMapper.xml` | 报告版本 SQL |

## 9. Java Mapper 和 XML 怎么对应

这个项目使用 MyBatis。读数据库相关代码时，要同时看 Java 接口和 XML。

例子：文件模块。

```text
FileObjectMapper.java
  -> FileObjectMapper.xml
  -> file_object 表
  -> FileObject.java
```

对应关系通常是：

| Java 方法 | XML SQL |
| --- | --- |
| `insert(...)` | `<insert id="insert">` |
| `selectById(...)` | `<select id="selectById">` |
| `selectByCondition(...)` | `<select id="selectByCondition">` |
| `logicalDelete(...)` | `<update id="logicalDelete">` |

`application.yml` 中配置了：

```yaml
mybatis:
  mapper-locations: classpath*:mapper/**/*.xml
  configuration:
    map-underscore-to-camel-case: true
```

`map-underscore-to-camel-case` 表示数据库字段 `file_code` 可以映射到 Java 字段 `fileCode`。

## 10. 推荐练习：读“上传模板”完整流程

这是最适合初学者练习的业务链路，因为它关联了 Controller、Service、Repository、Mapper、文件模块、模板变量解析。

入口：`TemplateController.createTemplate(...)`

流程：

1. Controller 接收 `MultipartFile` 和模板参数。
2. 组装 `TemplateCreateCommand`。
3. 调用 `templateFacade.createTemplate(...)`。
4. 实现类 `TemplateApplicationService.createTemplate(...)` 开始业务处理。
5. `validateCreateCommand(...)` 校验模板名、报告类型、文件流、是否 docx。
6. `readAllBytes(...)` 读取模板文件内容。
7. 生成 `templateCode` 和 `versionNo`。
8. `templateRepository.clearLatestByTemplateCode(...)` 清理旧最新版标记。
9. 创建 `Template` 对象，状态为 `DRAFT`，`latest=true`。
10. `templateRepository.save(template)` 插入 `template` 表。
11. `fileFacade.upload(...)` 调用文件模块上传模板文件。
12. `templateRepository.updateFileId(...)` 把文件 ID 回写到模板表。
13. `templateVariableParser.parse(...)` 解析 Word 模板变量。
14. `toVariables(...)` 把变量名转成 `TemplateVariable` 对象。
15. `templateRepository.replaceVariables(...)` 删除旧变量并插入新变量。
16. `toResponse(...)` 返回模板详情。
17. 如果中间失败，调用 `fileFacade.deleteObject(...)` 清理已上传文件。

## 11. 推荐练习：读“报告下载 URL”完整流程

入口：`ReportController.downloadUrl(...)`

流程：

1. 前端请求 `GET /api/reports/{reportId}/download-url?format=PDF`。
2. Controller 接收 `reportId`、`format`、`expireSeconds`。
3. 调用 `reportFacade.generateDownloadUrl(...)`。
4. 实现类 `ReportApplicationService.generateDownloadUrl(...)` 执行业务。
5. `normalizeFormat(...)` 校验格式，只允许 `PDF`、`DOCX`、`MARKDOWN`。
6. `findReport(...)` 查询报告是否存在。
7. `findCurrentVersion(...)` 查询当前版本，并校验属于该报告。
8. `fileIdForFormat(...)` 根据格式选择对应文件 ID。
9. 调用 `fileFacade.generateDownloadUrl(...)`。
10. 文件模块查询 `file_object` 并检查状态。
11. `MinioStorageAdapter.generatePresignedGetUrl(...)` 生成临时 URL。
12. 返回 `ReportAccessUrlResponse`。

## 12. 常见注解速查

| 注解 | 作用 |
| --- | --- |
| `@SpringBootApplication` | Spring Boot 启动入口 |
| `@RestController` | 声明 HTTP API 控制器 |
| `@RequestMapping` | 定义接口路径前缀 |
| `@GetMapping` | GET 接口 |
| `@PostMapping` | POST 接口 |
| `@PutMapping` | PUT 接口 |
| `@DeleteMapping` | DELETE 接口 |
| `@Service` | 业务服务组件 |
| `@Repository` | 数据访问组件 |
| `@Component` | 普通 Spring 组件 |
| `@Transactional` | 事务边界 |
| `@Validated` | 开启参数校验 |
| `@Valid` | 校验请求对象内部字段 |
| `@NotBlank` | 字符串不能为空 |
| `@NotNull` | 不能为 null |
| `@Min` / `@Max` | 数值范围校验 |
| `@ConfigurationProperties` | 把 yml 配置绑定到 Java 类 |
| `@MapperScan` | 扫描 MyBatis Mapper |

## 13. 测试代码也要读

测试在 `src/test/java`。对初学者来说，测试就是最好的使用示例。

| 测试文件 | 能帮助理解什么 |
| --- | --- |
| `FileApplicationServiceTest.java` | 文件上传、元数据、下载 URL、删除 |
| `FileControllerTest.java` | 文件接口怎么调用 |
| `TemplateApplicationServiceTest.java` | 模板创建、变量解析、状态更新 |
| `TemplateControllerTest.java` | 模板接口参数和响应 |
| `WordTemplateVariableParserTest.java` | docx 变量解析规则 |
| `ReportApplicationServiceTest.java` | 报告查询和下载 URL |
| `ReportControllerTest.java` | 报告接口参数和响应 |
| `ReportMapperXmlTest.java` | MyBatis XML 映射 |
| `RedisCacheServiceTest.java` | Redis 缓存用法 |
| `RedisLockServiceTest.java` | Redis 锁用法 |
| `RedisQueueServiceTest.java` | Redis 队列用法 |

读测试时看三件事：准备了什么数据、调用了哪个方法、断言了什么结果。

## 14. 初学者读代码的固定方法

每打开一个类，问自己 6 个问题：

1. 它属于哪个模块？例如 `file`、`template`、`report`。
2. 它属于哪一层？例如 `controller`、`application`、`domain`、`repository`。
3. 它被谁调用？用 IDE 的 Find Usages。
4. 它调用了谁？看构造函数注入的字段。
5. 它处理的是 HTTP、业务逻辑、数据库，还是外部系统？
6. 如果它抛异常，最后是否会被 `GlobalExceptionHandler` 统一处理？

## 15. 常用命令

在项目根目录执行：

```bash
mvn test
mvn spring-boot:run
mvn clean package
```

本地接口：

```text
GET http://localhost:8080/api/system/ping
GET http://localhost:8080/actuator/health
```

如果要完整跑起来，需要 MySQL、Redis、MinIO 正常启动，并和 `application.yml` 中配置一致。

## 16. 最后建议

- 不要从 getter/setter 开始硬读，先读 Controller 和 Application Service。
- 每次只追一个功能，比如“上传文件”“上传模板”“报告下载 URL”。
- 看到 `Facade`，说明这是模块对外接口。
- 看到 `Repository`，说明业务层不直接关心 SQL。
- 看到 `Mapper`，要去 `src/main/resources/mapper` 找对应 XML。
- 看到 `BusinessException`，要想到它会被统一转成失败响应。
- 看到 `@Transactional`，说明这是一个完整业务用例的事务边界，值得重点读。
