# ThoughtCoding 项目介绍

## 📋 项目概述

**ThoughtCoding** 是一个基于 Java 开发的智能代码助手命令行工具，集成了 LangChain4j AI 框架和 Model Context Protocol (MCP) 协议支持。该项目旨在为开发者提供一个功能强大、易于扩展的 AI 编程助手，支持多种 AI 模型、丰富的工具生态和流畅的交互体验。

### 核心定位

- **智能对话**：基于多种 AI 模型的自然语言交互
- **工具扩展**：通过 MCP 协议连接 50+ 种外部工具
- **代码生成**：支持代码生成、文件操作、命令执行等功能
- **会话管理**：完整的会话保存、加载和继续功能
- **流式输出**：实时响应，提供更好的用户体验

## 🎯 项目目标

1. **提供高效的 AI 编程助手**：帮助开发者快速完成代码编写、调试和优化任务
2. **构建可扩展的工具生态**：通过 MCP 协议支持丰富的第三方工具集成
3. **优化开发体验**：提供流畅的终端交互界面和智能的上下文管理
4. **支持多模型切换**：兼容多种 AI 模型，满足不同场景需求

## 🏗️ 技术架构

### 技术栈

- **开发语言**：Java 17+
- **构建工具**：Maven 3.6+
- **AI 框架**：LangChain4j 0.29.1
- **命令行框架**：Picocli 4.7.5
- **终端 UI**：JLine 3.23.0 + ANSI 颜色支持
- **配置管理**：YAML + Jackson
- **协议支持**：Model Context Protocol (MCP)
- **HTTP 客户端**：OkHttp 4.12.0
- **日志框架**：SLF4J 2.0.9

### 架构设计

项目采用分层架构设计，主要包含以下层次：

```
┌─────────────────────────────────────┐
│         CLI 命令层                  │
│  (ThoughtCodingCommand, etc.)       │
├─────────────────────────────────────┤
│         UI 展示层                   │
│  (ThoughtCodingUI, TerminalManager) │
├─────────────────────────────────────┤
│         核心业务层                  │
│  (AgentLoop, MessageHandler)        │
├─────────────────────────────────────┤
│         服务层                      │
│  (AIService, SessionService, etc.)  │
├─────────────────────────────────────┤
│         工具层                      │
│  (ToolRegistry, MCP Integration)    │
├─────────────────────────────────────┤
│         配置层                      │
│  (ConfigManager, AppConfig)         │
└─────────────────────────────────────┘
```

### 核心组件

#### 1. 应用上下文 (ThoughtCodingContext)

作为整个应用的容器，负责：
- 组件初始化和依赖注入
- 生命周期管理
- 资源配置和协调

#### 2. Agent 循环引擎 (AgentLoop)

核心对话引擎，实现：
- AI 对话流程管理
- 工具调用协调
- 消息历史维护
- 流式输出处理

#### 3. MCP 服务集成 (MCPService)

Model Context Protocol 客户端实现：
- 多服务器连接管理
- 工具自动发现和注册
- 动态连接/断开支持
- 协议通信处理

#### 4. 工具注册中心 (ToolRegistry)

统一工具管理：
- 内置工具注册（文件、命令、代码执行、搜索）
- MCP 工具适配和集成
- 工具调用路由

#### 5. AI 服务 (LangChainService)

基于 LangChain4j 的 AI 服务实现：
- 多模型支持（DeepSeek、通义千问等）
- 流式响应处理
- 工具调用集成
- Token 使用统计

## 🚀 核心功能

### 1. 智能对话

- 支持多种 AI 模型（DeepSeek、通义千问等）
- 流式输出，实时显示 AI 响应
- 上下文记忆，支持多轮对话
- 会话保存和恢复

### 2. 工具系统

#### 内置工具

- **文件管理工具**：文件读写、目录操作、文件信息查询
- **命令执行工具**：系统命令执行（带安全限制）
- **代码执行工具**：支持 Java、Python、JavaScript 等代码执行
- **搜索工具**：文件内容搜索（Grep 功能）

#### MCP 工具扩展

通过 Model Context Protocol 支持：
- **文件系统工具**：本地文件操作
- **数据库工具**：SQLite、PostgreSQL、MySQL 查询
- **GitHub 工具**：仓库管理、Issue 操作
- **天气工具**：天气信息查询
- **更多工具**：50+ 种社区工具可用

### 3. 会话管理

- 自动保存会话历史
- 会话列表查看和管理
- 指定会话继续对话
- 会话删除功能

### 4. 配置管理

- YAML 格式配置文件
- 模型配置（API Key、URL、参数等）
- 工具开关和参数配置
- MCP 服务器配置
- 运行时配置查看和修改

### 5. 用户界面

- 现代化的终端 UI
- ANSI 颜色支持
- 进度指示器
- 状态栏显示
- 工具调用可视化

### 6. 性能监控

- Token 使用统计
- 响应时间监控
- 性能指标记录
- 日志记录

## 📦 项目结构

```
ThoughtCoding/
├── src/main/java/com/thoughtcoding/
│   ├── cli/                    # 命令行接口层
│   │   ├── ThoughtCodingCommand.java
│   │   ├── SessionCommand.java
│   │   ├── ConfigCommand.java
│   │   └── MCPCommand.java
│   ├── core/                   # 核心业务逻辑
│   │   ├── ThoughtCodingContext.java
│   │   ├── AgentLoop.java
│   │   ├── MessageHandler.java
│   │   └── StreamingOutput.java
│   ├── service/                # 服务层
│   │   ├── LangChainService.java
│   │   ├── SessionService.java
│   │   ├── AIService.java
│   │   └── PerformanceMonitor.java
│   ├── tools/                  # 工具实现
│   │   ├── BaseTool.java
│   │   ├── ToolRegistry.java
│   │   ├── exec/
│   │   ├── file/
│   │   └── search/
│   ├── mcp/                    # MCP 协议支持
│   │   ├── MCPService.java
│   │   ├── MCPClient.java
│   │   ├── MCPToolManager.java
│   │   └── model/
│   ├── ui/                     # 用户界面
│   │   ├── ThoughtCodingUI.java
│   │   ├── TerminalManager.java
│   │   └── component/
│   ├── config/                 # 配置管理
│   │   ├── AppConfig.java
│   │   ├── ConfigLoader.java
│   │   └── ConfigManager.java
│   ├── model/                  # 数据模型
│   │   ├── ChatMessage.java
│   │   ├── SessionData.java
│   │   └── ToolCall.java
│   └── util/                   # 工具类
│       ├── JsonUtils.java
│       └── FileUtils.java
├── bin/                        # 启动脚本
│   ├── thought                 # Linux/macOS
│   └── thought.bat            # Windows
├── config.yaml                 # 配置文件
├── pom.xml                     # Maven 配置
└── README.md                   # 项目说明
```

## 🚀 如何运行项目

### 前置要求

在运行项目之前，请确保您的系统满足以下要求：

#### 必需环境

1. **Java 17 或更高版本**
   ```bash
   # 检查 Java 版本
   java -version
   # 应该显示 java version "17" 或更高
   ```

2. **Maven 3.6+**
   ```bash
   # 检查 Maven 版本
   mvn -version
   # 应该显示 Apache Maven 3.6.0 或更高
   ```

3. **至少 2GB 可用内存**

#### 可选环境（用于 MCP 功能）

4. **Node.js 16.0+**（如果使用 MCP 工具）
   ```bash
   # 检查 Node.js 版本
   node -version
   npm -version
   ```

5. **配置 npm 镜像**（推荐使用国内镜像加速）
   ```bash
   # 设置淘宝镜像
   npm config set registry https://registry.npmmirror.com
   ```

### 快速开始

#### 步骤 1：获取项目代码

```bash
# 如果从 Git 仓库克隆
git clone https://github.com/zengxinyueooo/ThoughtCoding.git
cd ThoughtCoding

# 或者直接使用当前项目目录
cd ThoughtCoding
```

#### 步骤 2：创建配置文件

项目需要 `config.yaml` 配置文件。如果不存在，需要创建：

**Windows:**
```cmd
copy config.yaml.example config.yaml
# 或者直接创建新文件
```

**Linux/macOS:**
```bash
cp config.yaml.example config.yaml
# 或者直接创建新文件
```

#### 步骤 3：配置 API 密钥

编辑 `config.yaml` 文件，填入您的 AI 模型 API 密钥：

```yaml
models:
  deepseek-v1:
    name: "deepseek-chat"
    baseURL: "https://api.deepseek.com/v1"
    apiKey: "your-api-key-here"  # 替换为您的实际 API Key
    streaming: true
    maxTokens: 4096
    temperature: 0.7

defaultModel: "deepseek-v1"
```

**获取 API Key：**
- DeepSeek: https://platform.deepseek.com/
- 通义千问: https://dashscope.aliyun.com/

#### 步骤 4：构建项目

在项目根目录执行 Maven 构建命令：

```bash
# 清理并打包项目
mvn clean package

# 构建成功后，会在 target 目录生成 thoughtcoding.jar
```

**构建输出：**
- 成功：`target/thoughtcoding.jar` 文件
- 如果构建失败，检查 Java 和 Maven 版本是否符合要求

#### 步骤 5：运行项目

##### Windows 系统

```cmd
# 进入项目目录
cd ThoughtCoding

# 交互模式（推荐）
.\bin\thought.bat

# 或者直接使用 Java 运行
java -jar target\thoughtcoding.jar
```

##### Linux/macOS 系统

```bash
# 进入项目目录
cd ThoughtCoding

# 给脚本添加执行权限（首次运行）
chmod +x bin/thought

# 交互模式（推荐）
./bin/thought

# 或者直接使用 Java 运行
java -jar target/thoughtcoding.jar
```

### 运行模式

#### 1. 交互模式（默认）

启动交互式对话界面：

```bash
# Windows
.\bin\thought.bat

# Linux/macOS
./bin/thought
```

进入交互模式后，您可以：
- 直接输入问题与 AI 对话
- 使用 `/help` 查看命令帮助
- 使用 `/mcp list` 查看 MCP 工具
- 使用 `Ctrl+C` 退出

#### 2. 单次提问模式

直接通过命令行提问，获取答案后退出：

```bash
# Windows
.\bin\thought.bat -p "帮我写一个Java类"

# Linux/macOS
./bin/thought -p "帮我写一个Java类"
```

#### 3. 继续上次会话

从上次的对话继续：

```bash
# Windows
.\bin\thought.bat -c

# Linux/macOS
./bin/thought -c
```

#### 4. 指定会话

加载指定的会话：

```bash
# Windows
.\bin\thought.bat -S <session-id>

# Linux/macOS
./bin/thought -S <session-id>
```

#### 5. 指定模型

使用指定的 AI 模型：

```bash
# Windows
.\bin\thought.bat -m deepseek-v1

# Linux/macOS
./bin/thought -m deepseek-v1
```

#### 6. 查看帮助

查看所有可用命令和选项：

```bash
# Windows
.\bin\thought.bat help
.\bin\thought.bat --help

# Linux/macOS
./bin/thought help
./bin/thought --help
```

### 会话管理命令

在交互模式中，可以使用以下命令：

```bash
# 列出所有会话
/session list

# 删除指定会话
/session delete <session-id>

# 查看当前会话信息
/session info
```

### MCP 工具使用

#### 方式 1：配置文件方式（推荐）

编辑 `config.yaml` 中的 `mcp` 部分：

```yaml
mcp:
  enabled: true
  autoDiscover: true
  servers:
    - name: "filesystem"
      command: "npx"
      enabled: true
      args:
        - "@modelcontextprotocol/server-filesystem"
        - "."
```

重启应用后，工具会自动加载。

#### 方式 2：命令行方式

在交互模式中动态连接：

```bash
# 查看已连接的 MCP 工具
/mcp list

# 连接文件系统工具
/mcp connect filesystem npx @modelcontextprotocol/server-filesystem .

# 查看预定义工具
/mcp predefined

# 快捷连接多个工具
/mcp tools filesystem,sqlite
```

### 常见问题排查

#### 问题 1：找不到 JAR 文件

**错误信息：**
```
❌ JAR file not found: target/thoughtcoding.jar
```

**解决方法：**
```bash
# 重新构建项目
mvn clean package
```

#### 问题 2：Java 版本不兼容

**错误信息：**
```
❌ Java 17 or higher is required
```

**解决方法：**
- 安装 Java 17 或更高版本
- 确保 `JAVA_HOME` 环境变量正确设置
- 检查 `java -version` 输出

#### 问题 3：配置文件不存在

**错误信息：**
```
配置文件 config.yaml 不存在
```

**解决方法：**
- 在项目根目录创建 `config.yaml` 文件
- 参考 README.md 中的配置示例
- 确保配置文件格式正确（YAML 语法）

#### 问题 4：API Key 无效

**错误信息：**
```
API 调用失败：401 Unauthorized
```

**解决方法：**
- 检查 `config.yaml` 中的 `apiKey` 是否正确
- 确认 API Key 是否有效且未过期
- 检查 API 服务是否可访问

#### 问题 5：MCP 工具连接失败

**错误信息：**
```
✗ MCP 服务器初始化异常
```

**解决方法：**
- 确保 Node.js 已安装且版本 >= 16.0
- 检查 `npx` 命令是否可用
- 确认 MCP 服务器包名正确
- 检查网络连接（首次下载 MCP 包需要网络）

### 开发模式运行

如果您想进行开发或调试：

```bash
# 1. 使用 Maven 运行（不打包）
mvn exec:java -Dexec.mainClass="com.thoughtcoding.ThoughtCodingCLI" -Dexec.args="-i"

# 2. 在 IDE 中运行
# 直接运行 ThoughtCodingCLI.main() 方法
# 参数：-i（交互模式）或其他参数
```

### 验证安装

运行以下命令验证项目是否正确安装：

```bash
# 1. 检查 Java 版本
java -version

# 2. 检查 Maven 版本
mvn -version

# 3. 构建项目
mvn clean package

# 4. 运行帮助命令
java -jar target/thoughtcoding.jar --help

# 5. 测试单次提问
java -jar target/thoughtcoding.jar -p "你好"
```

如果以上步骤都成功，说明项目已正确安装并可以运行！

## 🔧 使用场景

### 1. 代码生成和编写

```bash
# 生成 Java 类
./bin/thought -p "帮我写一个用户管理类，包含增删改查功能"

# 创建配置文件
./bin/thought -p "创建一个 Spring Boot 的 application.yml 配置文件"
```

### 2. 代码分析和调试

```bash
# 分析代码问题
./bin/thought -p "分析这段代码的性能问题：[粘贴代码]"

# 代码重构建议
./bin/thought -p "如何优化这个函数的可读性？"
```

### 3. 文件操作

```bash
# 读取和分析文件
./bin/thought -p "读取 config.yaml 并分析配置结构"

# 批量文件操作
./bin/thought -p "列出所有 Java 文件并统计代码行数"
```

### 4. 数据库操作（通过 MCP）

```bash
# 查询数据库
./bin/thought -p "连接 SQLite 数据库并查询所有用户表"

# 数据分析
./bin/thought -p "分析数据库中的用户增长趋势"
```

### 5. 项目管理和协作

```bash
# GitHub 操作
./bin/thought -p "通过 GitHub 工具获取我的开源项目列表"

# 代码搜索
./bin/thought -p "在项目中搜索所有使用 @Autowired 的地方"
```

## 🌟 项目特色

### 1. MCP 协议集成

- **标准化协议**：遵循 Model Context Protocol 标准
- **动态连接**：运行时按需连接/断开 MCP 服务器
- **工具发现**：自动发现和注册可用工具
- **预定义工具**：内置常用工具的快捷连接方式

### 2. 类型安全设计

- 完整的 Java 类型定义
- 强类型约束，减少运行时错误
- 清晰的接口定义和实现分离

### 3. 可扩展架构

- 基于接口的设计，易于扩展
- 工具系统支持插件式开发
- 配置驱动的功能开关

### 4. 用户体验优化

- 流式输出，实时反馈
- 彩色终端界面
- 清晰的错误提示
- 完善的帮助文档

### 5. 跨平台支持

- Windows、Linux、macOS 全平台支持
- 统一的命令行接口
- 平台特定的启动脚本

## 📊 技术亮点

1. **LangChain4j 集成**：充分利用 LangChain4j 的 AI 能力
2. **MCP 协议实现**：完整的 MCP 客户端实现，支持 STDIO 通信
3. **流式处理**：高效的流式输出处理机制
4. **会话持久化**：JSON 格式的会话数据存储
5. **工具适配器模式**：统一的工具接口，支持多种工具类型
6. **Builder 模式**：清晰的上下文构建流程
7. **异常处理**：完善的错误处理和恢复机制

## 🔮 未来规划

1. **更多 AI 模型支持**：集成更多主流 AI 模型
2. **工具生态扩展**：支持更多 MCP 工具和自定义工具
3. **性能优化**：响应速度优化和资源使用优化
4. **插件系统**：支持第三方插件开发
5. **Web 界面**：提供 Web 版本的交互界面
6. **协作功能**：支持多人协作和会话共享

## 📝 开发规范

- **代码风格**：遵循 Java 编码规范
- **类型安全**：充分利用 Java 类型系统
- **异常处理**：明确的异常处理机制
- **日志记录**：使用 SLF4J 进行日志记录
- **文档注释**：重要方法和类使用 JavaDoc
- **单元测试**：为核心功能编写测试用例

## 🤝 贡献指南

欢迎贡献代码！请参考以下步骤：

1. Fork 项目
2. 创建功能分支
3. 实现功能并添加测试
4. 提交 Pull Request

详细的贡献指南请参考 [CONTRIBUTING.md](CONTRIBUTING.md)

## 📄 许可证

本项目采用 MIT 许可证 - 查看 [LICENSE](LICENSE) 文件了解详情。

## 📞 联系方式

- **GitHub Issues**：提交问题和建议
- **项目演示**：[Bilibili 视频](https://www.bilibili.com/video/BV14D4uzWEhC)

---

**ThoughtCoding** - 让 AI 编程助手更智能、更易用！🚀

