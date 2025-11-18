package com.thoughtcoding.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thoughtcoding.mcp.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class MCPClient {
    private static final Logger log = LoggerFactory.getLogger(MCPClient.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private Process process;
    private BufferedReader stdoutReader;  // ✅ 只读 stdout (JSON)
    private BufferedWriter stdinWriter;   // ✅ 只写 stdin
    private ExecutorService executor;
    private final Map<String, MCPTool> availableTools = new ConcurrentHashMap<>();
    private boolean initialized = false;
    private final String serverName;
    private int requestId = 0;

    public MCPClient(String serverName) {
        this.serverName = serverName;
        this.executor = Executors.newCachedThreadPool();
    }

    public boolean connect(String fullCommand, List<String> args) {
        try {
            // 构建命令列表
            List<String> commandList = buildCommandList(fullCommand, args);
            
            log.info("完整命令: {}", String.join(" ", commandList));
            log.info("工作目录: {}", System.getProperty("user.dir"));

            // 创建进程
            ProcessBuilder pb = new ProcessBuilder(commandList);
            pb.directory(new File(System.getProperty("user.dir")));
            pb.redirectErrorStream(false);  // ✅ 关键修复：分开处理 stderr 和 stdout

            process = pb.start();

            // ✅ 启动 stderr 监控（在独立线程，不干扰 stdout）
            startStderrMonitor();

            // ✅ 创建 stdin/stdout 流
            stdoutReader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8)
            );
            stdinWriter = new BufferedWriter(
                new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)
            );

            // 等待进程启动
            Thread.sleep(1000);

            if (!process.isAlive()) {
                log.error("MCP服务器进程退出，退出码: {}", process.exitValue());
                return false;
            }

            // 初始化协议
            if (initializeProtocol()) {
                listTools();
                initialized = true;
                log.info("✅ MCP客户端初始化成功: {} ({} 个工具)", 
                    serverName, availableTools.size());
                return true;
            }

        } catch (Exception e) {
            log.error("连接MCP服务器失败: {}", serverName, e);
        }
        return false;
    }

    /**
     * ✅ 构建命令列表
     */
    private List<String> buildCommandList(String fullCommand, List<String> args) {
        String[] parts = fullCommand.split("\\s+");
        List<String> commandList = new ArrayList<>();
        
        for (String part : parts) {
            commandList.add(part.replace("\"", ""));
        }
        
        if (args != null) {
            for (String arg : args) {
                commandList.add(arg.replace("\"", ""));
            }
        }
        
        return commandList;
    }

    /**
     * ✅ 异步监控 stderr（日志输出）
     */
    private void startStderrMonitor() {
        executor.submit(() -> {
            try (BufferedReader stderr = new BufferedReader(
                    new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
                
                String line;
                while ((line = stderr.readLine()) != null) {
                    // 过滤无用的 npm 日志
                    if (shouldFilterLog(line)) {
                        continue;
                    }
                    
                    // 记录有用的日志
                    if (line.contains("Secure MCP") || line.contains("running on stdio")) {
                        log.info("✅ MCP服务器已启动: {}", serverName);
                    } else if (line.contains("error") || line.contains("Error")) {
                        log.error("[MCP stderr] {}", line);
                    } else if (!line.trim().isEmpty()) {
                        log.info("[MCP stderr] {}", line);
                    }
                }
            } catch (IOException e) {
                if (process.isAlive()) {
                    log.debug("stderr 监控结束: {}", e.getMessage());
                }
            }
        });
    }

    /**
     * 过滤无用日志
     */
    private boolean shouldFilterLog(String line) {
        return line.contains("npm ERR!") || 
               line.contains("npm WARN") ||
               line.contains("node_cache") || 
               line.contains("_cacache") ||
               line.contains("EPERM");
    }

    /**
     * ✅ 初始化 MCP 协议
     */
    private boolean initializeProtocol() throws IOException {
        try {
            // ✅ 正确的 JSON-RPC 请求格式
            Map<String, Object> request = new LinkedHashMap<>();
            request.put("jsonrpc", "2.0");
            request.put("id", ++requestId);
            request.put("method", "initialize");
            request.put("params", Map.of(
                "protocolVersion", "2024-11-05",
                "capabilities", Map.of(),
                "clientInfo", Map.of(
                    "name", "ThoughtCoding",
                    "version", "1.0.0"
                )
            ));

            log.info("发送初始化请求...");
            sendRequest(request);

            log.info("等待MCP服务器响应...");
            MCPResponse response = readResponse(10000);

            if (response != null && response.getError() == null) {
                log.info("✅ MCP协议初始化成功");
                
                // ✅ 发送 initialized 通知
                Map<String, Object> notification = Map.of(
                    "jsonrpc", "2.0",
                    "method", "notifications/initialized"
                );
                sendRequest(notification);
                
                return true;
            } else if (response != null && response.getError() != null) {
                log.error("MCP初始化错误: {}", response.getError().getMessage());
            }

        } catch (Exception e) {
            log.error("协议初始化异常", e);
        }
        return false;
    }

    /**
     * ✅ 列出可用工具
     */
    private void listTools() throws IOException {
        Map<String, Object> request = Map.of(
            "jsonrpc", "2.0",
            "id", ++requestId,
            "method", "tools/list",
            "params", Map.of()
        );

        sendRequest(request);
        MCPResponse response = readResponse(5000);

        if (response != null && response.getResult() != null) {
            Map<String, Object> result = (Map<String, Object>) response.getResult();
            List<Map<String, Object>> toolsList = 
                (List<Map<String, Object>>) result.get("tools");

            if (toolsList != null) {
                for (Map<String, Object> toolData : toolsList) {
                    try {
                        MCPTool tool = objectMapper.convertValue(toolData, MCPTool.class);
                        availableTools.put(tool.getName(), tool);
                        log.info("📦 发现工具: {} - {}", tool.getName(), tool.getDescription());
                    } catch (Exception e) {
                        log.warn("解析工具失败: {}", toolData, e);
                    }
                }
            }
        }
    }

    /**
     * 调用工具
     */
    public Object callTool(String toolName, Map<String, Object> arguments) throws IOException {
        if (!initialized) {
            throw new IllegalStateException("MCP客户端未初始化");
        }

        Map<String, Object> request = Map.of(
            "jsonrpc", "2.0",
            "id", ++requestId,
            "method", "tools/call",
            "params", Map.of(
                "name", toolName,
                "arguments", arguments != null ? arguments : Map.of()
            )
        );

        sendRequest(request);
        MCPResponse response = readResponse(30000);

        if (response != null) {
            if (response.getError() != null) {
                throw new IOException("工具调用失败: " + response.getError().getMessage());
            }
            if (response.getResult() != null) {
                return response.getResult();
            }
        }

        throw new IOException("工具调用无响应");
    }

    /**
     * ✅ 发送请求（修复后）
     */
    private void sendRequest(Map<String, Object> request) throws IOException {
        String json = objectMapper.writeValueAsString(request);
        log.debug("📤 发送: {}", json);
        
        stdinWriter.write(json);
        stdinWriter.write("\n");  // ✅ 必须有换行符
        stdinWriter.flush();       // ✅ 必须立即刷新
    }

    /**
     * ✅ 读取响应（修复后）
     */
    private MCPResponse readResponse(long timeoutMs) throws IOException {
        long startTime = System.currentTimeMillis();
        
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            try {
                // ✅ 只从 stdout 读取 JSON 响应
                if (stdoutReader.ready()) {
                    String line = stdoutReader.readLine();
                    
                    if (line != null && !line.trim().isEmpty()) {
                        log.debug("📥 收到: {}", line);
                        
                        try {
                            MCPResponse response = objectMapper.readValue(line, MCPResponse.class);
                            log.info("✅ 解析响应成功");
                            return response;
                        } catch (Exception e) {
                            log.warn("⚠️ 解析响应失败: {}", line);
                        }
                    }
                }

                // 检查进程状态
                if (!process.isAlive()) {
                    throw new IOException("MCP进程已退出，退出码: " + process.exitValue());
                }

                Thread.sleep(50);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("读取响应被中断");
            }
        }

        throw new IOException("读取响应超时 (" + timeoutMs + "ms)");
    }

    public void disconnect() {
        try {
            if (stdinWriter != null) stdinWriter.close();
            if (stdoutReader != null) stdoutReader.close();
            
            if (process != null) {
                process.destroy();
                process.waitFor(5, TimeUnit.SECONDS);
                if (process.isAlive()) {
                    process.destroyForcibly();
                }
            }
            
            if (executor != null) {
                executor.shutdownNow();
            }
            
            initialized = false;
            availableTools.clear();
            log.info("✅ MCP客户端已断开: {}", serverName);
            
        } catch (Exception e) {
            log.error("断开MCP连接时出错: {}", serverName, e);
        }
    }

    public List<MCPTool> getAvailableTools() {
        return new ArrayList<>(availableTools.values());
    }

    public boolean isConnected() {
        return process != null && process.isAlive() && initialized;
    }

    public String getServerName() {
        return serverName;
    }
}