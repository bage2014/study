/**
 * 把 study-exam（软考高级 · 系统架构设计师）备考仓库导入本站软考题库，并重建 manifest.json。
 *
 * 用法：
 *   node scripts/import-exam-bank.mjs [源目录]
 *
 * 约定：
 * - 文件名扁平化为「目录-文件名」，作为文章 slug（避免不同目录下的 README 冲突）
 * - 一级标题提升为 front matter 的 title，正文从 ## 开始
 * - 站内相对 .md 链接改写为 #/exam/<slug>，点击后走前端路由
 * - 所有文章 access 统一为 public（全站免费、无需登录）
 */
import { existsSync, mkdirSync, readdirSync, readFileSync, statSync, writeFileSync } from 'node:fs'
import { basename, dirname, join, relative, sep } from 'node:path'
import { fileURLToPath } from 'node:url'

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..')
const CONTENT_DIR = join(ROOT, 'content/exam')
const DEFAULT_SOURCE = '/Users/bage/bage/github/study/study-exam'
const MODULE_PATH = '/exam'

/** 分类规则：按仓库内相对路径匹配，先命中先生效 */
const CATEGORY_RULES = [
  [/^README\.md$/, 'overview'],
  [/^docs\/spec\/exam-overview/, 'overview'],
  [/^docs\//, 'planning'],
  [/^notes\/0[34]-|^notes\/cheatsheet-architecture-styles|^notes\/cheatsheet-quality-tactics|^notes\/cheatsheet-design-patterns/, 'architecture'],
  [/^notes\/(0[012]|08|09|10)-|^notes\/cheatsheet-english-glossary/, 'engineering'],
  [/^notes\/0[56]-/, 'emerging'],
  [/^notes\/11-/, 'papers'],
  [/^notes\/0[07]-/, 'essay'],
  [/^essays\//, 'essay'],
  [/^past-papers\//, 'papers']
]

const CATEGORY_META = {
  overview: { tags: ['软考', '考试说明', '系统架构设计师'] },
  planning: { tags: ['备考规划', '学习计划'] },
  architecture: { tags: ['软件架构', '质量属性', '建模'] },
  engineering: { tags: ['软件工程', '计算机基础', '计算题'] },
  emerging: { tags: ['新兴技术', '信息安全', '可靠性'] },
  papers: { tags: ['真题', '案例分析', '模拟题'] },
  essay: { tags: ['论文', '项目案例', '模板'] }
}

const args = process.argv.slice(2)
const sourceDir = args.find((item) => !item.startsWith('--')) || DEFAULT_SOURCE

function quote(value) {
  return `"${String(value).replace(/\\/g, '\\\\').replace(/"/g, '\\"')}"`
}

function walk(dir) {
  return readdirSync(dir, { withFileTypes: true }).flatMap((entry) => {
    if (entry.name.startsWith('.')) return []
    const full = join(dir, entry.name)
    if (entry.isDirectory()) return walk(full)
    return entry.name.endsWith('.md') ? [full] : []
  })
}

/** 仓库内相对路径统一成正斜杠，作为链接解析与分类匹配的基准 */
function toPosix(value) {
  return value.split(sep).join('/')
}

function slugFor(relPath) {
  return toPosix(relPath)
    .replace(/\.md$/i, '')
    .toLowerCase()
    .replace(/[^a-z0-9\u4e00-\u9fa5]+/g, '-')
    .replace(/^-|-$/g, '')
}

function stripMarkdown(text) {
  return text
    .replace(/```[\s\S]*?```/g, ' ')
    .replace(/`[^`]*`/g, ' ')
    .replace(/!\[[^\]]*\]\([^)]*\)/g, ' ')
    .replace(/\[([^\]]*)\]\([^)]*\)/g, '$1')
    .replace(/<[^>]+>/g, ' ')
    .replace(/[#>*_~|]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
}

function readTitle(body, fallback) {
  const match = /^#\s+(.+)$/m.exec(body)
  return match ? match[1].trim() : fallback
}

function removeFrontMatter(raw) {
  return raw.replace(/^---\r?\n[\s\S]*?\r?\n---\r?\n?/, '')
}

/** 去掉一级标题与自带的「## 目录」，标题交给 front matter */
function cleanBody(raw) {
  const lines = removeFrontMatter(raw).replace(/^\uFEFF/, '').replace(/\r\n/g, '\n').split('\n')

  const h1 = lines.findIndex((line) => /^#\s+/.test(line))
  if (h1 !== -1) lines.splice(h1, 1)

  const tocStart = lines.findIndex((line) => /^##\s*目录\s*$/.test(line.trim()))
  if (tocStart !== -1) {
    let tocEnd = tocStart + 1
    while (tocEnd < lines.length && !/^#{1,2}\s+\S/.test(lines[tocEnd])) tocEnd += 1
    lines.splice(tocStart, tocEnd - tocStart)
  }

  const body = lines.join('\n').replace(/\n{3,}/g, '\n\n').trim()
  return body || '## 待补充\n\n该主题的整理还在完善中。'
}

/** 站内相对 .md 链接改写为前端 hash 路由，避免渲染后 404 */
function rewriteLinks(body, relPath, slugMap) {
  return body.replace(/\[([^\]]*)\]\(([^)\s]+?\.md)(#[^)]*)?\)/g, (match, text, target, anchor = '') => {
    if (/^[a-z][a-z0-9+.-]*:/i.test(target) || target.startsWith('/')) return match
    const resolved = toPosix(relative(sourceDir, join(sourceDir, dirname(relPath), target)))
    let slug = slugMap.get(resolved)
    // 个别源文件相对层级写错，这里按文件名兜底匹配唯一目标
    if (!slug) {
      const needle = target.replace(/^(\.\.?\/)+/, '')
      const fallback = [...slugMap.keys()].find((key) => key === needle || key.endsWith(`/${needle}`))
      slug = fallback ? slugMap.get(fallback) : ''
    }
    return slug ? `[${text}](#${MODULE_PATH}/${slug}${anchor})` : match
  })
}

/** 摘要优先取正文开头的引用块（多为考试信息），否则取第一段普通文本 */
function extractSummary(body, title) {
  const quoted = []
  const plain = []
  let collectingPlain = false

  for (const line of body.split('\n')) {
    const text = line.trim()
    if (!text) {
      if (quoted.length || collectingPlain) break
      continue
    }
    if (/^(#{1,6}\s|```|\||!\[|<)/.test(text)) {
      if (quoted.length || collectingPlain) break
      continue
    }
    if (text.startsWith('>')) {
      const content = stripMarkdown(text.replace(/^>\s?/, ''))
      if (content) quoted.push(content)
      if (quoted.length >= 2) break
      continue
    }
    if (/^([-*+]\s|\d+\.\s)/.test(text)) {
      if (quoted.length || collectingPlain) break
      continue
    }
    collectingPlain = true
    plain.push(text)
    if (plain.length >= 3) break
  }

  let summary = stripMarkdown((quoted.length ? quoted : plain).join(' '))
  if (summary.length < 16) {
    summary = `${title}：软考系统架构设计师三科备考要点整理。`
  }
  return summary.length > 96 ? `${summary.slice(0, 96)}…` : summary
}

function categoryFor(relPath) {
  const matched = CATEGORY_RULES.find(([pattern]) => pattern.test(relPath))
  return matched ? matched[1] : 'engineering'
}

function buildManifest(files, slugMap) {
  return files
    .map((file) => {
      const relPath = toPosix(relative(sourceDir, file))
      const raw = readFileSync(file, 'utf8')
      const body = rewriteLinks(cleanBody(raw), relPath, slugMap)
      const title = readTitle(removeFrontMatter(raw), basename(file, '.md'))
      const category = categoryFor(relPath)
      const meta = CATEGORY_META[category] || CATEGORY_META.engineering
      const plain = stripMarkdown(body)
      const chars = plain.replace(/\s+/g, '').length
      const slug = slugMap.get(relPath)
      const date = statSync(file).mtime.toISOString().slice(0, 10)

      return {
        relPath,
        slug,
        body,
        entry: {
          file: `${slug}.md`,
          slug,
          title,
          titleEn: '',
          summary: extractSummary(body, title),
          summaryEn: '',
          category,
          tags: meta.tags,
          date,
          // 真题与论文属于进阶内容，速记表与规划属于基础内容
          level: category === 'papers' || category === 'essay' ? 'advanced' : 'basic',
          access: 'public',
          readTime: Math.min(60, Math.max(1, Math.round(chars / 350)))
        }
      }
    })
    .sort(
      (a, b) =>
        String(b.entry.date).localeCompare(String(a.entry.date)) ||
        String(a.entry.title).localeCompare(String(b.entry.title), 'zh-CN')
    )
}

function main() {
  if (!existsSync(sourceDir)) {
    throw new Error(`源目录不存在：${sourceDir}`)
  }
  mkdirSync(CONTENT_DIR, { recursive: true })

  const files = walk(sourceDir).sort()
  const slugMap = new Map(files.map((file) => [toPosix(relative(sourceDir, file)), slugFor(relative(sourceDir, file))]))
  const items = buildManifest(files, slugMap)

  for (const item of items) {
    const frontMatter = [
      '---',
      `title: ${quote(item.entry.title)}`,
      `summary: ${quote(item.entry.summary)}`,
      `category: ${item.entry.category}`,
      `tags: [${item.entry.tags.join(', ')}]`,
      `date: ${item.entry.date}`,
      `level: ${item.entry.level}`,
      'access: public',
      '---',
      '',
      ''
    ].join('\n')
    writeFileSync(join(CONTENT_DIR, `${item.slug}.md`), frontMatter + item.body + '\n', 'utf8')
  }

  const manifest = items.map((item) => item.entry)
  writeFileSync(join(CONTENT_DIR, 'manifest.json'), `${JSON.stringify(manifest, null, 2)}\n`, 'utf8')
  console.log(`导入完成：${manifest.length} 篇；manifest 已重建`)
}

main()
