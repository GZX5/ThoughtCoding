package com.thoughtcoding.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.thoughtcoding.mcp.model.MCPTool;
import com.thoughtcoding.model.ToolResult;
import com.thoughtcoding.tools.BaseTool;
import com.thoughtcoding.tools.ToolRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MCPService {
    private static final Logger log = LoggerFactory.getLogger(MCPService.class);
    
    // ✅ 只保留一个 Map
    private final Map<String, MCPClient> clients = new ConcurrentHashMap<>();
    private final Map<String, BaseTool> mcpTools = new ConcurrentHashMap<>();
    private final ToolRegistry toolRegistry;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public MCPService(ToolRegistry toolRegistry) {
        this.toolRegistry = toolRegistry;
    }

    public List<BaseTool> connectToServer(String serverName, String command, List<String> args) {
        try {
            log.info("启动MCP服务器: {} - {}", serverName, command);
            log.info("参数: {}", args);

            // 清理旧连接
            disconnectServer(serverName);

            // 创建新连接
            MCPClient client = new MCPClient(serverName);
            boolean connected = client.connect(command, args);

            if (connected) {
                clients.put(serverName, client);
                
                List<MCPTool> tools = client.getAvailableTools();
                List<BaseTool> baseTools = convertToBaseTools(tools, serverName);
                
                // 注册工具
                for (BaseTool tool : baseTools) {
                    String toolKey = "mcp:" + serverName + "/" + tool.getName();
                    mcpTools.put(toolKey, tool);
                }
                
                log.info("✅ 成功连接MCP服务器: {} ({} 个工具)", serverName, baseTools.size());
                return baseTools;
            } else {
                log.warn("⚠️ 连接MCP服务器失败: {}", serverName);
                return Collections.emptyList();
            }
            
        } catch (Exception e) {
            log.error("❌ 连接MCP服务器异常: {}", serverName, e);
            return Collections.emptyList();
        }
    }

    private List<BaseTool> convertToBaseTools(List<MCPTool> mcpTools, String serverName) {
        List<BaseTool> baseTools = new ArrayList<>();
        
        for (MCPTool mcpTool : mcpTools) {
            BaseTool baseTool = new BaseTool(mcpTool.getName(), mcpTool.getDescription()) {
                @Override
                public ToolResult execute(String input) {
                    try {
                        Map<String, Object> parameters = parseInputToParameters(input, mcpTool);
                        Object result = callTool(serverName, mcpTool.getName(), parameters);
                        return success(formatResult(result));
                    } catch (Exception e) {
                        return error("工具执行失败: " + e.getMessage());
                    }
                }

                @Override
                public String getCategory() {
                    return "MCP-" + serverName;
                }

                @Override
                public boolean isEnabled() {
                    MCPClient client = clients.get(serverName);
                    return client != null && client.isConnected();
                }
            };
            
            baseTools.add(baseTool);
        }
        
        return baseTools;
    }

    private Map<String, Object> parseInputToParameters(String input, MCPTool tool) {
        if (input == null || input.trim().isEmpty()) {
            return new HashMap<>();
        }

        // 尝试解析 JSON
        if (input.trim().startsWith("{")) {
            try {
                return objectMapper.readValue(input, Map.class);
            } catch (Exception e) {
                log.debug("输入不是JSON");
            }
        }

        // 默认处理
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("input", input);
        return parameters;
    }

    private String formatResult(Object result) {
        if (result == null) return "执行成功";
        if (result instanceof String) return (String) result;
        
        try {
            return objectMapper.writerWithDefaultPrettyPrinter()
                              .writeValueAsString(result);
        } catch (Exception e) {
            return result.toString();
        }
    }

    public Object callTool(String serverName, String toolName, Map<String, Object> arguments) {
        MCPClient client = clients.get(serverName);
        if (client == null) {
            throw new IllegalStateException("MCP服务器未连接: " + serverName);
        }
        
        try {
            return client.callTool(toolName, arguments);
        } catch (Exception e) {
            log.error("调用工具失败: {}.{}", serverName, toolName, e);
            throw new RuntimeException("工具调用失败: " + e.getMessage(), e);
        }
    }

    public void disconnectServer(String serverName) {
        MCPClient client = clients.remove(serverName);  // ✅ 修复
        
        if (client != null) {
            // 移除工具
            mcpTools.keySet().removeIf(key -> key.startsWith("mcp:" + serverName + "/"));
            client.disconnect();
            log.info("✅ 已断开MCP服务器: {}", serverName);
        }
    }

    public List<String> getConnectedServers() {
        return new ArrayList<>(clients.keySet());  // ✅ 修复
    }

    public void shutdown() {
        log.info("关闭所有MCP连接...");
        new ArrayList<>(clients.keySet()).forEach(this::disconnectServer);
    }

    // 其他方法保持不变...
    public Map<String, BaseTool> getMCPTools() {
        return new HashMap<>(mcpTools);
    }

    public List<String> getAvailableToolNames() {
        return new ArrayList<>(mcpTools.keySet());
    }
}