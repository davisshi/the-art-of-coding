# 使用Python构建RAG系统

在这期 [马克的技术工作坊](https://www.youtube.com/@%E9%A9%AC%E5%85%8B%E7%9A%84%E6%8A%80%E6%9C%AF%E5%B7%A5%E4%BD%9C%E5%9D%8A) 的视频（[使用Python构建RAG系统 —— 用代码还原 RAG系统的每个细节](http://www.youtube.com/watch?v=D8mqIMeZ4fQ)）中，作者用 Python + Jupyter Notebook 从零还原了 RAG（检索增强生成）系统的完整流程，并附带了仓库代码说明 [[00:00](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=0)] [[01:41](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=101)]。

This video's code is available at [https://github.com/MarkTechStation/VideoCode](https://github.com/MarkTechStation/VideoCode).

### 核心流程回顾

作者将 RAG 分为**提问前的数据准备**（分片、索引）和**提问后的问答阶段**（召回、重排、生成）[[00:20](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=20)]。

### 环境与测试准备

* **工具与依赖**：使用 `uv` 管理环境与依赖，配合 Jupyter Notebook 交互调试；核心包包括 `sentence-transformers`（加载 embedding 与 cross-encoder 模型）、`chromadb`（向量数据库）、`google-genai`（调用 Gemini Flash）以及 `python-dotenv`（加载 API Key）[[01:52](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=112)] [[03:36](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=216)]。
* **测试文档**：准备了一篇虚构的短文（讲哆啦A梦/杜梦大熊与超级赛亚人联手对抗黑暗势力），按行切分后共得到 **10 个片段**，便于验证检索是否真正命中文档内容 [[04:05](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=245)] [[06:03](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=363)] [[06:29](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=389)]。

### 代码实现五步走

1. **分片（Chunking）**：编写按行拆分文档的函数，输出编号与文本片段，确认切分结果符合预期 [[05:27](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=327)] [[06:21](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=381)]。
2. **向量化与索引（Embedding & ChromaDB）**：用 `sentence-transformers` 为每个片段生成 **768 维**向量（首次运行需从 Hugging Face 下载约 400MB 模型），再写入 ChromaDB 集合（示例使用内存客户端，也说明了持久化存储方式）[[06:39](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=399)] [[07:30](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=450)] [[08:55](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=535)]。
3. **召回（Retrieve）**：将用户问题转为向量后查询向量库，取 top-k（演示中取 5 条）；作者指出纯向量召回虽能找回答案片段，但排序未必最靠前 [[11:02](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=662)] [[12:24](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=744)]。
4. **重排（Rerank）**：引入 Cross-Encoder 模型（同样约 400MB 级下载），将 `(query, chunk)` 配对打分并降序排列后取前 3 条，实测可将含答案的片段顶到第 1 名 [[12:48](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=768)] [[14:33](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=873)] [[14:44](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=884)]。
5. **生成（Generate）**：通过 `.env` 注入 Gemini API Key，把重排后的片段与问题拼成 prompt 送入 Gemini Flash 生成最终回答 [[15:00](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=900)] [[15:54](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=954)] [[16:30](https://www.youtube.com/watch?v=D8mqIMeZ4fQ&t=990)]。

![RAG的整体流程.png](../resources/images/RAG%E7%9A%84%E6%95%B4%E4%BD%93%E6%B5%81%E7%A8%8B.png)