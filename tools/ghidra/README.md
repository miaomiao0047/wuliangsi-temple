# Ghidra 无头逆向工具链（本地备份）

2026-12-04 固化。全部本地运行，零在线依赖。

## 组件

| 组件 | 路径 |
|------|------|
| REA 服务 | `D:/Tools/REA/node_modules/rea-agents/scripts/rea.mjs`（mcp.json 已注册） |
| Ghidra 12.2 | `D:/Tools/Ghidra/ghidra_12.2_PUBLIC` |
| JDK 25 | `D:/Tools/Java/jdk-25.0.5+8` |
| Node 22.23.4 | `C:/Users/50592/.workbuddy/binaries/node/versions/22.23.4-6/node.exe` |

## 批量反编译用法

```bash
cd "D:/Tools/Ghidra/ghidra_12.2_PUBLIC/support"
JAVA_HOME="D:/Tools/Java/jdk-25.0.5+8" ./analyzeHeadless.bat \
  "D:/Tools/REA/_ghidra_out" "<项目名>" \
  -import "<目标.exe>" \
  -postScript "D:/Tools/REA/_ghidra_out/DecompileAll.java" \
  -scriptPath "D:/Tools/REA/_ghidra_out"
```

产出：同目录 `<名字>_decompiled.c`，全部函数的 C 伪代码。

## API 坑（重要）

Ghidra 12.2 的 `DecompileResults` **没有** `getDecompiledFunctionText()`（旧版本文档的写法会编译失败）。
正确写法：

```java
DecompileResults dr = di.decompileFunction(f, 120, monitor);
String res = (dr != null && dr.decompileCompleted() && dr.getDecompiledFunction() != null)
    ? dr.getDecompiledFunction().getC() : "/* decompile failed */";
```

## 验证效果

elevate.exe（105KB x86 控制台）→ 516 个函数全反编译，624KB C 伪代码，
直接读出核心逻辑：`ShellExecuteExW` + `lpVerb = L"runas"`（UAC 提权）+ `%COMSPEC%` 回退。

## REA 服务冒烟测试（MCP 未加载时确认服务可用）

```bash
printf '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2024-11-05","capabilities":{},"clientInfo":{"name":"smoke","version":"1.0"}}}\n' \
| GHIDRA_INSTALL_DIR="D:/Tools/Ghidra/ghidra_12.2_PUBLIC" JAVA_HOME="D:/Tools/Java/jdk-25.0.5+8" \
timeout 15 "<node22.23.4>" "D:/Tools/REA/node_modules/rea-agents/scripts/rea.mjs" mcp
```

返回 `serverInfo.version = 6.7.0` 即正常。

## 通道结论

- REA MCP 会话加载了 → 走 MCP 工具
- REA MCP 没加载 → 走 Ghidra 无头通道（本脚本）
- 两条路都验证通过，工具链零在线依赖。
