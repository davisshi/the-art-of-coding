# RAG 工作机制详解——一个高质量知识库背后的技术全流程
马克的技术工作坊

https://www.youtube.com/watch?v=WWdlme1EAGI&t=537s

[马克的技术工作坊](https://www.youtube.com/@%E9%A9%AC%E5%85%8B%E7%9A%84%E6%8A%80%E6%9C%AF%E5%B7%A5%E4%BD%9C%E5%9D%8A) 的视频 **[RAG 工作机制详解——一个高质量知识库背后的技术全流程](http://www.youtube.com/watch?v=WWdlme1EAGI)** 系统拆解了检索增强生成（Retrieval-Augmented Generation, RAG）的原理与端到端链路，重点说明如何构建高质量的企业知识库或智能客服 [[00:00](https://www.youtube.com/watch?v=WWdlme1EAGI&t=0)]。

### 为什么需要 RAG

直接把整本产品手册塞进大语言模型（LLM）在长文档场景下不可行，主要受三点限制 [[01:43](https://www.youtube.com/watch?v=WWdlme1EAGI&t=103)]：

* **上下文窗口限制**：超出窗口会导致“读了后面忘了前面”，准确率下降 [[01:57](https://www.youtube.com/watch?v=WWdlme1EAGI&t=117)]。
* **推理成本高**：每次提问都携带长文本会推高 Token 费用 [[02:17](https://www.youtube.com/watch?v=WWdlme1EAGI&t=137)]。
* **响应变慢**：输入越长，模型输出延迟越高 [[02:27](https://www.youtube.com/watch?v=WWdlme1EAGI&t=147)]。

RAG 的核心思路是先检索出少量相关片段，再连同问题一起交给大模型生成答案 [[00:16](https://www.youtube.com/watch?v=WWdlme1EAGI&t=16)]。

---

### 核心五步拆解

#### 1. 提问前：数据准备阶段

* **分片（Chunking）** [[04:18](https://www.youtube.com/watch?v=WWdlme1EAGI&t=258)]：将长文档拆成更小的文本片段，常见方式包括按字数（如 1000 字）、段落、章节或页码切分 [[04:31](https://www.youtube.com/watch?v=WWdlme1EAGI&t=271)]。
* **索引（Indexing）** [[04:52](https://www.youtube.com/watch?v=WWdlme1EAGI&t=292)]：通过专门的 Embedding 模型（选型可参考 MTEB 排行榜）把片段转为高维向量 [[04:55](https://www.youtube.com/watch?v=WWdlme1EAGI&t=295)]，并将**向量与原始文本**一起存入向量数据库（因为最终送给大模型的是原始文本） [[08:26](https://www.youtube.com/watch?v=WWdlme1EAGI&t=506)]。

#### 2. 提问后：在线问答阶段

* **召回（Retrieval）** [[09:39](https://www.youtube.com/watch?v=WWdlme1EAGI&t=579)]：将用户问题向量化后，在向量数据库中计算相似度（常见如余弦相似度、欧氏距离、点积），做粗筛召回一批候选片段（如 Top 10 或 Top 15/20），特点是成本低、速度快、准确率相对有限 [[09:48](https://www.youtube.com/watch?v=WWdlme1EAGI&t=588)]。
* **重排（Reranking）** [[13:08](https://www.youtube.com/watch?v=WWdlme1EAGI&t=788)]：使用 Cross-Encoder 等模型对召回结果做精排（如从 10 条中挑出最相关的 3 条）；作者用“简历初筛（召回）+ 面试精挑（重排）”来类比两阶段配合的必要性 [[14:14](https://www.youtube.com/watch?v=WWdlme1EAGI&t=854)]。
* **生成（Generation）** [[15:08](https://www.youtube.com/watch?v=WWdlme1EAGI&t=908)]：把精排后的片段与用户问题拼装后发给大模型，生成最终回答 [[15:15](https://www.youtube.com/watch?v=WWdlme1EAGI&t=915)]。

---

### 整体闭环回顾

视频最后将全链路串成“离线建库（分片 → Embedding → 向量库）”与“在线检索生成（问题向量化 → 召回 Top-K → 重排精选 → LLM 生成）”两部分，帮助建立完整的工程心智 [[15:30](https://www.youtube.com/watch?v=WWdlme1EAGI&t=930)]。


![RAG的整体流程.png](../resources/images/RAG%E7%9A%84%E6%95%B4%E4%BD%93%E6%B5%81%E7%A8%8B.png)

![RAG的整体流程-准备部分(提问前).png](../resources/images/RAG%E7%9A%84%E6%95%B4%E4%BD%93%E6%B5%81%E7%A8%8B-%E5%87%86%E5%A4%87%E9%83%A8%E5%88%86%28%E6%8F%90%E9%97%AE%E5%89%8D%29.png)

![索引.png](../resources/images/%E7%B4%A2%E5%BC%95.png)