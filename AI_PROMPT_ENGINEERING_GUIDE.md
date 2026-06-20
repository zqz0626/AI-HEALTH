# AI 提示词构筑方法与交互机制分析——基于 AI-HEALTH 项目

## 概述

AI-HEALTH 是一个健康数据管理系统，通过 OpenAI-compatible API 调用 DeepSeek-V4-Pro 和 Kimi-K2.6 两个大语言模型，实现四个 AI 功能：食物图片识别、健康截图数据提取、综合健康报告生成和多人格 AI 助手对话。本文以该项目 5 个 AI 服务实现类（`AiHealthAnalysisServiceImpl`、`FoodImageRecognitionServiceImpl`、`ScreenshotAnalysisServiceImpl`、`AiAssistantServiceImpl`、`NutritionEstimationServiceImpl`）的源代码为分析对象，对其中提示词的构造方法、参数控制策略和异常处理模式进行技术分析。

---

## 一、System Prompt 与 User Prompt 的分层

### 1.1 实际代码模式

项目所有 AI 调用均采用 `system` + `user` 双层消息结构：

**食物识别模块**（`FoodImageRecognitionServiceImpl.java` 第 74-80 行）：

```java
Map<String, Object> systemMsg = new HashMap<>();
systemMsg.put("role", "system");
systemMsg.put("content", "你是一个食物营养分析器。只返回JSON，不要任何解释。");
messages.add(systemMsg);

Map<String, Object> userMsg = new HashMap<>();
userMsg.put("role", "user");
// content 包含文本指令和多模态图片
```

**截图分析模块**（`ScreenshotAnalysisServiceImpl.java` 第 57-60 行）：

```java
Map<String, Object> systemMsg = new HashMap<>();
systemMsg.put("role", "system");
systemMsg.put("content", "你是一个数据提取器。只返回JSON，不要任何解释或额外文字。");
messages.add(systemMsg);
```

**营养估算模块**（`NutritionEstimationServiceImpl.java` 第 76-79 行）：

```java
Map<String, Object> systemMsg = new HashMap<>();
systemMsg.put("role", "system");
systemMsg.put("content", "你是一个专业的营养分析师。根据食物名称和分量，估算碳水化合物、蛋白质和脂肪的克数。"
    + "只返回JSON，不要任何解释。");
```

### 1.2 分析

三个模块的 System Prompt 遵循相同的模式：「角色定义 + 行为约束（仅返回 JSON）」。这种一致性不是偶然的——每个 System Prompt 中的角色定义（"食物营养分析器"、"数据提取器"、"营养分析师"）与各自 User Prompt 中的具体任务域形成正交关系。角色定义控制输出风格和知识域，User Prompt 控制具体输入和任务细节。

健康报告模块（`AiHealthAnalysisServiceImpl.java`）则不同：它不使用 System Prompt，而是将所有内容放在单条 `user` role 的 message 中（第 122-127 行）：

```java
Map<String, String> message = new HashMap<>();
message.put("role", "user");
message.put("content", prompt);
messages.add(message);
```

这一差异的原因在于健康报告模块的 prompt 长度远大于其他模块——它将角色设定、数据注入、格式模板等所有内容合并到一个字符串中，system/user 分离带来的收益不足以抵消单一长字符串的简单性。这种做法在 prompt 极长时是合理的权衡。

---

## 二、结构化输出约束的技术实现

### 2.1 字段级类型标注

食物识别的 User Prompt（`FoodImageRecognitionServiceImpl.java` 第 51-64 行）为每个字段标注了类型：

```java
String instruction = "请识别这张食物照片中的所有食物，以JSON格式返回。\n"
    + "对每种食物给出：\n"
    + "- name: 食物名称（中文）\n"
    + "- amount: 估算分量（如'约200g'、'一碗'、'半盘'）\n"
    + "- calories: 估算卡路里（数字，必须提供）\n"
    + "- carbs: 估算碳水化合物克数（数字）\n"
    + "- protein: 估算蛋白质克数（数字）\n"
    + "- fat: 估算脂肪克数（数字）\n"
    + "返回格式：{\"foodItems\": [...], \"totalCalories\": 数字, ...}\n"
    + "只返回JSON，不要解释。";
```

这里有三个层次的信息：
- **字段名**: `name`, `amount`, `calories` 等 — AI 需要知道输出键名。
- **值类型**: `（中文）`、`（数字）`、`（如'约200g'）` — 类型提示减少模型生成字符串 "null" 或错误数据类型。
- **否定约束**: `只返回JSON，不要解释` — 针对模型在结构化输出外追加自然语言注释的常见行为。

截图分析模块同样为每个字段标注了类型（`ScreenshotAnalysisServiceImpl.java` 第 243-265 行）：

```java
"- duration: 运动时长（分钟，数字）\n"
"- distance: 运动距离（公里，数字）\n"
"- exerciseType: 运动类型（中文字符串，如\"跑步\"/\"骑行\"/\"游泳\"）\n"
```

值得注意的模式是**枚举引导**：`如\"跑步\"/\"骑行\"/\"游泳\"` 不是约束，而是暗示 AI 在训练分布中最可能对截图产生的分类，避免了 AI 输出超长或模糊的分类文字。

### 2.2 格式模板作为结构约束

健康报告模块的 prompt 包含一个 Markdown 格式模板（`AiHealthAnalysisServiceImpl.java` 第 547-602 行），约 55 行，完整定义了报告的输出结构：章节标题、段落标题、评价格式（【评价等级】）和免责声明。模板本身以代码块形式放入 prompt：

```java
prompt.append("```\n");
prompt.append("# 健康分析报告\n\n");
prompt.append("## 健康分析\n");
prompt.append("### 饮食\n");
prompt.append("[详细描述饮食状况]\n\n");
// ... 共约 50 个格式化行
prompt.append("```\n\n");
```

这种方法的核心原理是**利用模型生成分布对模板外格式的抑制效应**：当 prompt 中定义了精确的输出结构，模型会倾向于遵循该结构，从而减少自由格式输出的概率。格式模板与第 501 行的文本约束"**严格按照指定格式返回**，不得修改标题或格式"形成双重约束。

---

## 三、Temperature 参数的差异化使用

### 3.1 实际配置值

项目对 4 个场景使用了 3 种 Temperature 配置：

| 模块 | Temperature | 模型 | 量化依据（可从 max_tokens 推断） |
|------|-------------|------|------|
| 食物图片识别 | 0.1 | Kimi-K2.6 | max_tokens=800（单图）/ 1200（批量） |
| 截图数据提取 | 0.1 | Kimi-K2.6 | max_tokens=800 |
| 营养估算 | 0.1 | Kimi-K2.6 | max_tokens=300 |
| 健康报告生成 | 0.5 | DeepSeek-V4-Pro | max_tokens=4000 |
| AI 助手对话 | 0.7 | Kimi-K2.6 | 未设置（使用 API 默认值） |

Temperature 参数直接作用于 softmax 层的温度缩放：

$$P(x_i) = \frac{\exp(z_i / T)}{\sum_j \exp(z_j / T)}$$

- T=0.1：使 softmax 输出近似 argmax，实际效果近似贪婪解码。适用于数据提取场景需要确定性输出的要求。
- T=0.5：在确定性与多样性之间取折中。健康报告需要在结构化框架内提供分析变化，但不希望不同调用之间差异过大。
- T=0.7：允许显著的输出多样性。聊天场景需要不同的措辞和表达，确定性输出会导致机械感。

### 3.2 模型差异的影响

注意健康报告使用 DeepSeek-V4-Pro（T=0.5），而其他模块使用 Kimi-K2.6。提示词在两个模型上都定义相同的结构化约束，但由于模型在训练阶段的差异，同一 prompt 在不同模型上的行为可能不同。项目通过保守的 Temperature 设置（低于 1.0）来压缩这一差异，降低模型间不一致的风险。

---

## 四、动态 Prompt 构造中的数据注入与偏差修正

### 4.1 数据聚合架构

健康报告模块的 prompt 构建是项目中最为复杂的。数据流为：

`AiHealthAnalysisServiceImpl.java` 第 87-97 行调用 5 个 Summary Service 聚合数据：

```java
healthData.put("food", foodRecordSummaryService.getFoodRecordSummary(...));
healthData.put("mood", moodRecordSummaryService.getMoodRecordSummary(...));
healthData.put("sleep", sleepRecordSummaryService.getSleepRecordSummary(...));
healthData.put("weight", weightRecordSummaryService.getWeightRecordSummary(...));
healthData.put("workout", workoutSummaryService.getWorkoutSummary(...));
```

然后通过 `buildPrompt()` 方法（第 225-605 行）将聚合数据逐维度拼入 prompt。**关键设计不是数据注入本身，而是注入过程中同时植入的数据解读规则**。

### 4.2 数据缺失偏差修正

第 253-257 行：

```java
prompt.append("**重要说明**：\n");
prompt.append("1. 没有记录的数据并不是不存在，而是用户没有记录，**不要因为缺少记录而扣分**\n");
prompt.append("2. 基于现有数据进行分析，对于缺少数据的维度，给出合理的建议即可\n");
prompt.append("3. 保持客观中立的分析态度，不要因为数据不完整而给出负面评价\n");
```

这些指令的作用是修正 LLM 训练数据中的「缺失 = 负面」统计关联。在大规模预训练语料中，信息的缺失常与负面情境相关（如缺失的医疗记录、缺失的财务数据等）。如果不在 prompt 中显式纠正，模型会在分析缺失数据的维度时输出偏负面的评价。

### 4.3 异常值拦截

第 258 行：

```java
prompt.append("5. **异常数据过滤**：如果某条记录存在明显不合理的数据"
    + "（如单餐热量超过5000千卡、一顿饭超过50个食物、运动时长超过24小时连续、"
    + "单次运动消耗超过10000千卡、睡眠超过20小时等），"
    + "请在分析中标注并使用合理范围估算，不要直接引用异常值\n\n");
```

这条指令是防御性设计。项目没有在服务层做数值校验（`AiHealthAnalysisServiceImpl` 不包含健康数据的合法性检查），而是把这部分逻辑交给了 AI。优势是：① 避免在 Java 代码中硬编码业务阈值；② AI 在处理「标注 + 估算」方面比硬规则更灵活。缺陷是：AI 不一定 100% 执行该指令，阈值识别依赖于自然语言理解而非确切的数值比较。

### 4.4 备注字段的 Injection 风险

第 249-251 行：

```java
if (analysisNotes != null && !analysisNotes.trim().isEmpty()) {
    prompt.append("**用户分析备注**：").append(analysisNotes).append("\n\n");
}
```

`analysisNotes` 是用户可控制的字符串，被直接拼接到 prompt。这种模式存在 Prompt Injection 的风险：用户可通过 `analysisNotes` 注入指令来控制 AI 的输出。当前代码中没有对 `analysisNotes` 做任何过滤或转义。生产环境需要至少三个层面的风险缓解：长度限制、指令分隔符（以专门标记将用户内容与系统指令区分）、以及后处理输出过滤。

---

## 五、解析层防御：自定义 JSON 解析器

### 5.1 设计动机

食物识别模块不使用标准的 Jackson `ObjectMapper` 解析 AI 返回的 JSON，而是实现了约 150 行的自定义字符串解析器（`parseFoodJson()` 和 `parseFoodItem()`，`FoodImageRecognitionServiceImpl.java` 第 261-413 行）。

动机在于：AI 返回的 JSON 在形式上是合法的，但可能有以下偏差：
- JSON 外包裹 Markdown 代码块标记（```json ... ```）
- 键名大小写不一致
- 数字字段被格式化为字符串（"130" 而非 130）
- 部分字段缺失

### 5.2 实现细节

解析器采用逐 key 扫描策略而非完整的 JSON 解析：

```java
// 提取数字字段（FoodImageRecognitionServiceImpl 第 278-307 行）
String[] topLevelNums = {"totalCalories", "totalCarbs", "totalProtein", "totalFat"};
for (String key : topLevelNums) {
    int tcIdx = jsonStr.indexOf("\"" + key + "\"");
    if (tcIdx >= 0) {
        int colon = jsonStr.indexOf(':', tcIdx);
        if (colon >= 0) {
            int numStart = colon + 1;
            while (numStart < jsonStr.length()) {
                char c = jsonStr.charAt(numStart);
                if (c == ' ' || c == '"') numStart++;
                else break;
            }
            int numEnd = numStart;
            while (numEnd < jsonStr.length() &&
                    (Character.isDigit(jsonStr.charAt(numEnd)) || jsonStr.charAt(numEnd) == '.')) {
                numEnd++;
            }
            if (numEnd > numStart) {
                result.put(key, Double.parseDouble(jsonStr.substring(numStart, numEnd)));
            }
        }
    }
}
```

该实现跳过了 JSON 结构验证，只提取特定 key 的值。即使 AI 返回了格式有误差的 JSON（如缺少闭合括号），解析器仍然能提取出大部分字段。返回值被预填充默认值，缺失字段不会导致 NPE。

截图分析模块使用了类似的策略（`ScreenshotAnalysisServiceImpl.java` 第 273-318 行），但增加了 `findMatchingBrace()` 方法处理嵌套花括号和括号匹配。两个模块共享了相同的解析设计哲学：**容错优先于严格验证**。

### 5.3 Markdown 标记清理

两个模块都在解析前对 AI 返回执行相同的清理操作：

```java
jsonStr = jsonStr.replaceAll("^```json\\s*", "")
                 .replaceAll("^```\\s*", "")
                 .replaceAll("\\s*```$", "");
```

这组正则清理是提示词约束失效时的后手——虽然 prompt 中写了"只返回 JSON"，但实际运行中模型仍有一定概率添加 Markdown 代码块包装。

---

## 六、对话系统的多人格提示词

### 6.1 人格参数化

AI 助手模块（`AiAssistantServiceImpl.java`）的 `buildPrompt()` 方法（第 233-321 行）将人格定义为约 20-30 字的中文描述字符串，通过 `getPersonalityTraits()` 方法（第 326-338 行）根据 personalityId 选择：

```java
private String getPersonalityTraits(String personalityId) {
    switch (personalityId) {
        case "毒舌": return "犀利毒舌、幽默风趣，说话直接不拐弯抹角，喜欢用调侃的方式指出问题";
        case "萝莉": return "活泼可爱、天真烂漫，像小妹妹一样充满活力，说话软萌有趣";
        case "御姐": return "成熟优雅、气场强大，自信从容，给人一种可靠的大姐姐感觉";
        case "温柔": default: return "温柔体贴、耐心细致，像一位贴心的健康管家，善于倾听和安慰";
    }
}
```

四种人格的差异性完全依赖于 20-30 字的描述文本，不涉及模型切换、finetuning 或采样策略变化。这意味着人格区分的质量取决于模型在预训练语料中对这些描述词的泛化程度。"毒舌"和"御姐"在预训练分布中对应差异更显著的语料风格，预期区分度更高；"温柔"和"萝莉"在部分话题上的语料重叠可能更高，可能导致输出趋同。

### 6.2 输出长度分级控制

`buildPrompt()` 第 314-317 行：

```java
prompt.append("**字数限制**：\n");
prompt.append("- 简单问候（如'你好'、'在吗'）：有礼貌地回复一句即可，10-20字\n");
prompt.append("- 一般问题：50-100字\n");
prompt.append("- 复杂问题：100-300字\n");
```

这种分级的长度控制有两个目的：
1. 抑制 LLM 的过度生成倾向——模型在无约束条件下倾向于生成长篇输出。
2. 控制多轮对话的 token 膨胀——限制单轮输出有助于延缓上下文窗口溢出。

### 6.3 上下文管理现状

项目中 `AiChatHistory` 实体以 JSON 字符串形式将历史消息持久化到 MySQL。每次 API 调用时加载历史并拼入 prompt。但当前实现未包含显式的上下文窗口管理机制（如滑动窗口截断、历史摘要压缩等）。这意味着随着对话轮次增加，prompt 线性增长，在超过模型上下文窗口上限后早期消息会被截断。这是多轮对话系统中常见的待优化点。

---

## 七、异常处理的分层策略

### 7.1 网络层异常分类

健康报告模块（`AiHealthAnalysisServiceImpl.java` 第 197-216 行）按 HTTP 状态码分类处理异常：

```java
} catch (HttpClientErrorException e) {
    if (e.getStatusCode().value() == 401) {
        throw new RuntimeException("AI API认证失败: 请检查API key是否正确");
    } else if (e.getStatusCode().value() == 400) {
        throw new RuntimeException("AI API请求参数错误");
    } else if (e.getStatusCode().value() == 429) {
        throw new RuntimeException("AI API请求频率过高，请稍后再试");
    } else if (e.getStatusCode().value() == 500) {
        throw new RuntimeException("AI API服务器错误，请稍后再试");
    }
} catch (ResourceAccessException e) {
    throw new RuntimeException("网络连接失败，请检查网络连接");
}
```

这种分类将 API 的错误码翻译为面向用户的错误信息，层级为：401（认证）、400（参数）、429（限流）、500（服务端）、网络异常。但它是通过 RuntimeException 向上抛出，没有实现自动重试或降级。

### 7.2 数据层的默认值防御

食物识别和截图分析模块在 AI 调用前就构建了包含默认值的返回值结构：

```java
// FoodImageRecognitionServiceImpl 第 35-41 行
Map<String, Object> result = new HashMap<>();
result.put("foodItems", new ArrayList<Map<String, Object>>());
result.put("extraNotes", "");
result.put("totalCalories", null);
result.put("totalCarbs", null);
result.put("totalProtein", null);
result.put("totalFat", null);
```

AI 调用包裹在 try-catch 中，异常时返回预填充的默认结构保证调用方（`FoodRecordServiceImpl`）不会因 AI 服务异常而崩溃。这是 **fail-open** 策略：AI 失败时系统仍然可用（返回空结果而非报错）。

### 7.3 兜底指令

食物识别 prompt 中有一行特殊的指令：

```java
"**重要要求：必须返回卡路里估算值，即使不确定也要根据食物种类和分量给出合理估计。**"
```

这表明项目中接受了 "有误差的估算 > 无结果" 的设计权衡——即使在置信度不足的情况下也要求 AI 给出近似值。后面连接的 `getOrDefault(key, null)` 调用的默认值是 null 而非 0，调用方可以区分「真正为 0」和「未提取到」两种情况。

---

## 八、设计模式总结

以下从项目代码中提取的六种模式，可适用于其他使用 LLM API 的系统：

| 模式 | 描述 | 代码出处 |
|------|------|----------|
| System-User 分层 | System 设角色和行为边界，User 承载任务和可变数据 | 全部 5 个 ServiceImpl |
| 字段类型标注 | 在 prompt 中为每个输出字段标注期望类型 | FoodImageRecognitionServiceImpl, ScreenshotAnalysisServiceImpl |
| 否定约束 | "只返回 JSON，不要解释" — 抑制自然语言追加 | 全部 5 个 ServiceImpl |
| 数据 + 元指令并行注入 | 在注入用户数据时同时注入数据解读规则 | AiHealthAnalysisServiceImpl.buildPrompt() |
| 异常值防御 | 在 prompt 中枚举异常阈值，指示 AI 执行估算替代 | AiHealthAnalysisServiceImpl 第 258 行 |
| 容错解析器 | 自定义逐 key 扫描的 JSON 解析器，替代标准 ObjectMapper | parseFoodJson(), parseExtractedJson() |
| 默认值预填充 | AI 调用前构造完整默认返回值，异常时保持结构稳定 | FoodImageRecognitionServiceImpl, ScreenshotAnalysisServiceImpl |
| 温度按任务分化 | 提取类 0.1、分析类 0.5、对话类 0.7 | 各 ServiceImpl 的 temperature 参数 |

这些模式的核心原则是：**提示词不是一次性文案，而是与 API 参数、解析器、异常处理共同构成的一个工程设计子系统**。
