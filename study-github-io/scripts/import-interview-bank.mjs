/**
 * 把 study-todo 里的 itv 面试资料导入本站面试题库，并重建 manifest.json。
 *
 * 用法：
 *   node scripts/import-interview-bank.mjs [源目录]
 *   node scripts/import-interview-bank.mjs --manifest-only
 *
 * 约定：
 * - 正文只保留 ## 及以下标题（一级标题由 front matter 的 title 承担）
 * - 自动去掉原文档顶部的「## 目录」，本站会按标题重新生成目录
 * - 所有文章 access 统一为 public（全站免费、无需登录）
 */
import { existsSync, readdirSync, readFileSync, statSync, writeFileSync } from 'node:fs'
import { basename, dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..')
const CONTENT_DIR = join(ROOT, 'content/interview')
const DEFAULT_SOURCE = 'D:/workspace-github/study/study-todo'

/** 只导入内容充实的文档，过短的占位文件跳过 */
const MIN_BYTES = 2000

const ENTRIES = [
  { file: 'README-itv-java.md', title: 'Java 核心技术', category: 'java', tags: ['Java', '集合', '基础'] },
  { file: 'README-itv-concurrent.md', title: 'Java 并发编程', category: 'java', tags: ['并发', 'JMM', '线程池'] },
  { file: 'README-itv-jvm.md', title: 'JVM 核心技术', category: 'java', tags: ['JVM', 'GC', '类加载'] },
  { file: 'README-itv-io.md', title: 'IO 流与网络 IO', category: 'java', tags: ['IO', 'NIO', '网络编程'] },
  { file: 'README-itv-patterns.md', title: '设计模式', category: 'java', tags: ['设计模式', '架构', 'SOLID'] },
  { file: 'README-itv-mat.md', title: 'MAT 内存分析', category: 'java', tags: ['MAT', '内存', '调优'] },
  { file: 'README-itv-maven.md', title: 'Maven 构建与依赖管理', category: 'java', tags: ['Maven', '构建', '依赖'] },

  { file: 'README-itv-spring.md', title: 'Spring 技术文档', category: 'spring', tags: ['Spring', 'IoC', 'AOP'] },
  { file: 'README-itv-mybatis.md', title: 'MyBatis 技术总结', category: 'spring', tags: ['MyBatis', 'ORM', 'SQL'] },

  { file: 'README-itv-mysql.md', title: 'MySQL 深度解析', category: 'database', tags: ['MySQL', '索引', '事务'] },

  { file: 'README-itv-redis.md', title: 'Redis 技术总结', category: 'middleware', tags: ['Redis', '缓存', '持久化'] },
  { file: 'README-itv-mq.md', title: '消息队列 MQ 深度解析', category: 'middleware', tags: ['MQ', '消息队列', 'Kafka'] },
  { file: 'README-itv-es.md', title: 'Elasticsearch 技术文档', category: 'middleware', tags: ['Elasticsearch', '检索', '倒排索引'] },
  { file: 'README-itv-zookeeper.md', title: 'ZooKeeper 技术总结', category: 'middleware', tags: ['ZooKeeper', '协调', '选举'] },
  { file: 'README-itv-nacos.md', title: 'Nacos 技术总结', category: 'middleware', tags: ['Nacos', '注册中心', '配置中心'] },
  { file: 'README-itv-sentinel.md', title: 'Sentinel 技术总结', category: 'middleware', tags: ['Sentinel', '限流', '熔断'] },
  { file: 'README-itv-circuit-breaker.md', title: '熔断与限流', category: 'middleware', tags: ['熔断', '限流', '稳定性'] },
  { file: 'README-itv-log.md', title: '日志技术总结', category: 'middleware', tags: ['日志', 'ELK', '排查'] },

  { file: 'README-itv-web.md', title: 'Web 技术总结', category: 'network', tags: ['Web', 'HTTP', 'Servlet'] },
  { file: 'README-itv-nginx.md', title: 'Nginx 技术总结', category: 'network', tags: ['Nginx', '反向代理', '负载均衡'] },
  { file: 'README-itv-tomcat.md', title: 'Tomcat 技术总结', category: 'network', tags: ['Tomcat', 'Servlet', '容器'] },

  { file: 'README-itv-spring-cloud.md', title: 'Spring Cloud 技术总结', category: 'distributed', tags: ['Spring Cloud', '微服务', '网关'] },
  { file: 'README-itv-dubbo.md', title: 'Dubbo 框架', category: 'distributed', tags: ['Dubbo', 'RPC', '服务治理'] },
  { file: 'README-itv-distribute-transaction.md', title: '分布式事务详解', category: 'distributed', tags: ['分布式事务', '一致性', 'CAP'], summary: '从 CAP 与 BASE 出发，梳理 2PC、TCC、Saga、本地消息表与事务消息的实现差异与适用场景。' },

  { file: 'README-itv-algorithm-structure.md', title: '算法与数据结构', category: 'algorithm', tags: ['算法', '数据结构', '复杂度'] },
  { file: 'README-itv-algorithm-top100.md', title: 'LeetCode Top 100 题解', category: 'algorithm', tags: ['LeetCode', '算法', '题解'] },
  { file: 'README-itv-algorithm-xxx.md', title: '大厂算法高频题汇总', category: 'algorithm', tags: ['算法', '面试', '真题'], summary: '覆盖大厂笔试与面试中的高频算法题，按专题整理解题思路、复杂度分析与 Java 实现。' },

  { file: 'README-itv-ai.md', title: 'AI 技术全指南', category: 'ai', tags: ['AI', '大模型', 'RAG'] },
  { file: 'README-itv-ai-tools.md', title: 'AI 工具使用技巧', category: 'ai', tags: ['AI', '工具', '效率'] },

  { file: 'README-itv-linux.md', title: 'Linux 技术总结', category: 'other', tags: ['Linux', '命令', '运维'] },
  { file: 'README-itv-security.md', title: 'Web 安全技术总结', category: 'other', tags: ['安全', 'XSS', 'CSRF'] },
  { file: 'README-itv-others.md', title: '面试杂项速查', category: 'other', tags: ['面试', '速查', '杂项'] },
  { file: 'README-itv-interview-advanced.md', title: '高级工程师面试补充', category: 'other', tags: ['面试', '进阶', '架构'] },
  { file: 'README-itv-graphic-reasoning.md', title: '图形推理专项突破', category: 'other', tags: ['图形推理', '行测', '逻辑'] },
  { file: 'README-itv-public-service-exam.md', title: '公务员考试知识点总结', category: 'other', tags: ['公考', '行测', '申论'] }
]

const args = process.argv.slice(2)
const manifestOnly = args.includes('--manifest-only')
const sourceDir = args.find((item) => !item.startsWith('--')) || DEFAULT_SOURCE

function quote(value) {
  return `"${String(value).replace(/\\/g, '\\\\').replace(/"/g, '\\"')}"`
}

function stripMarkdown(text) {
  return text
    .replace(/```[\s\S]*?```/g, ' ')
    .replace(/!\[[^\]]*\]\([^)]*\)/g, ' ')
    .replace(/\[([^\]]*)\]\([^)]*\)/g, '$1')
    .replace(/<[^>]+>/g, ' ')
    .replace(/[#>*`_~|]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
}

function extractSummary(body, title) {
  const paragraph = []
  for (const line of body.split('\n')) {
    const text = line.trim()
    if (!text) {
      if (paragraph.length) break
      continue
    }
    if (/^(#{1,6}\s|\||```|>|!\[|<|[-*+]\s|\d+\.\s)/.test(text)) {
      if (paragraph.length) break
      continue
    }
    paragraph.push(text)
  }

  let summary = stripMarkdown(paragraph.join(' ')).replace(/[：:]\s*$/, '')
  if (summary.length < 16) {
    summary = `${title}相关的高频面试题与知识要点整理，覆盖常见追问与对比。`
  }
  return summary.length > 96 ? `${summary.slice(0, 96)}…` : summary
}

function cleanBody(raw, title) {
  let lines = raw.replace(/^\uFEFF/, '').replace(/\r\n/g, '\n').split('\n')

  // 去掉一级标题，标题统一由 front matter 提供
  const h1 = lines.findIndex((line) => /^#\s+/.test(line))
  if (h1 !== -1) {
    lines.splice(h1, 1)
  }
  void title

  // 去掉原文档自带的目录
  const tocStart = lines.findIndex((line) => /^##\s*目录\s*$/.test(line.trim()))
  if (tocStart !== -1) {
    let tocEnd = tocStart + 1
    while (tocEnd < lines.length && !/^#{1,2}\s+\S/.test(lines[tocEnd])) tocEnd += 1
    lines.splice(tocStart, tocEnd - tocStart)
  }

  let body = lines.join('\n').replace(/\n{3,}/g, '\n\n').trim()
  if (!body) {
    body = `## 待补充\n\n该主题的整理还在完善中。`
  }
  return body
}

function readFrontMatter(raw) {
  const match = /^---\n([\s\S]*?)\n---\n?/.exec(raw)
  if (!match) return { data: {}, body: raw }

  const data = {}
  for (const line of match[1].split('\n')) {
    if (!line.trim()) continue
    const separator = line.indexOf(':')
    if (separator === -1) continue
    const key = line.slice(0, separator).trim()
    const value = line.slice(separator + 1).trim()
    if (value.startsWith('[') && value.endsWith(']')) {
      data[key] = value
        .slice(1, -1)
        .split(',')
        .map((item) => item.trim().replace(/^["']|["']$/g, ''))
        .filter(Boolean)
    } else {
      data[key] = value.replace(/^["']|["']$/g, '')
    }
  }
  return { data, body: raw.slice(match[0].length) }
}

function buildManifest() {
  const files = readdirSync(CONTENT_DIR).filter((file) => file.endsWith('.md'))
  const list = files.map((file) => {
    const raw = readFileSync(join(CONTENT_DIR, file), 'utf8')
    const { data, body } = readFrontMatter(raw)
    const plain = stripMarkdown(body)
    const chars = plain.replace(/\s+/g, '').length
    return {
      file,
      slug: basename(file, '.md'),
      title: data.title || basename(file, '.md'),
      titleEn: data.title_en || '',
      summary: data.summary || extractSummary(body, data.title || ''),
      summaryEn: data.summary_en || '',
      category: data.category || 'other',
      tags: Array.isArray(data.tags) ? data.tags : [],
      date: data.date || '2026-01-01',
      level: data.level === 'advanced' ? 'advanced' : 'basic',
      access: data.access === 'member' ? 'member' : 'public',
      // 超长文档按 60 分钟封顶，避免出现几百分钟的异常展示
      readTime: Math.min(60, Math.max(1, Math.round(chars / 350)))
    }
  })

  list.sort((a, b) => String(b.date).localeCompare(String(a.date)))
  writeFileSync(join(CONTENT_DIR, 'manifest.json'), `${JSON.stringify(list, null, 2)}\n`, 'utf8')
  return list
}

function importArticles() {
  if (!existsSync(sourceDir)) {
    throw new Error(`源目录不存在：${sourceDir}`)
  }

  let imported = 0
  for (const entry of ENTRIES) {
    const sourcePath = join(sourceDir, entry.file)
    if (!existsSync(sourcePath)) {
      console.warn(`跳过（源文件缺失）：${entry.file}`)
      continue
    }

    const bytes = statSync(sourcePath).size
    if (bytes < MIN_BYTES) {
      console.warn(`跳过（内容过短 ${bytes}B）：${entry.file}`)
      continue
    }

    const raw = readFileSync(sourcePath, 'utf8')
    const title = entry.title
    const body = cleanBody(raw, title)
    const summary = entry.summary || extractSummary(body, title)
    const date = statSync(sourcePath).mtime.toISOString().slice(0, 10)
    const level = bytes >= 40000 ? 'advanced' : 'basic'
    const slug = entry.file.replace(/^README-/, '').replace(/\.md$/, '')

    const frontMatter = [
      '---',
      `title: ${quote(title)}`,
      `summary: ${quote(summary)}`,
      `category: ${entry.category}`,
      `tags: [${entry.tags.join(', ')}]`,
      `date: ${date}`,
      `level: ${level}`,
      'access: public',
      '---',
      '',
      ''
    ].join('\n')

    writeFileSync(join(CONTENT_DIR, `${slug}.md`), frontMatter + body + '\n', 'utf8')
    imported += 1
  }

  console.log(`导入完成：${imported} 篇`)
}

if (!manifestOnly) {
  importArticles()
}

const manifest = buildManifest()
console.log(`manifest 已重建：${manifest.length} 篇文章`)
