import { renderMarkdown, parseFrontMatter } from '../utils/markdown.js'
import { estimateReadTime } from '../utils/format.js'

const CONTENT_BASE = new URL('content/interview/', document.baseURI)

let indexPromise = null
const articleCache = new Map()

async function fetchText(url) {
  const response = await fetch(url, { cache: 'no-cache' })
  if (!response.ok) {
    throw new Error(`请求失败：${url.pathname || url} (${response.status})`)
  }
  return response.text()
}

/**
 * 读取内容文件。静态单文件构建会用 article-content.js 注入 globalThis.__ARTICLE_CONTENT__，
 * 此时走内联数据，避免 file:// 下 fetch 被浏览器拦截。
 */
function readContent(name) {
  const embedded = globalThis.__ARTICLE_CONTENT__
  if (embedded && typeof embedded[name] === 'string') {
    return Promise.resolve(embedded[name])
  }
  return fetchText(new URL(name, CONTENT_BASE))
}

function toArray(value) {
  if (Array.isArray(value)) return value
  if (typeof value === 'string' && value.trim()) {
    return value.split(',').map((item) => item.trim()).filter(Boolean)
  }
  return []
}

function createArticle(file, raw) {
  const { data, body } = parseFrontMatter(raw)
  const rendered = renderMarkdown(body)
  const slug = file.replace(/\.md$/i, '')
  const title = data.title || slug
  const summary = data.summary || rendered.plain.slice(0, 120)
  const tags = toArray(data.tags)

  return {
    slug,
    file,
    title,
    titleEn: data.title_en || '',
    summary,
    summaryEn: data.summary_en || '',
    category: data.category || 'java',
    tags,
    date: data.date || '',
    level: data.level === 'advanced' ? 'advanced' : 'basic',
    access: data.access === 'member' ? 'member' : 'public',
    readTime: estimateReadTime(rendered.plain),
    headings: rendered.headings,
    html: rendered.html,
    searchText: [title, data.title_en, summary, data.summary_en, tags.join(' '), rendered.plain]
      .join(' ')
      .toLowerCase()
  }
}

async function loadArticleFile(file) {
  if (articleCache.has(file)) {
    return articleCache.get(file)
  }
  const promise = readContent(file).then((raw) => createArticle(file, raw))
  articleCache.set(file, promise)
  return promise
}

async function buildIndex() {
  const manifest = JSON.parse(await readContent('manifest.json'))
  const files = Array.isArray(manifest) ? manifest : manifest.articles || []
  if (!files.length) return []

  const articles = await Promise.all(files.map((file) => loadArticleFile(file)))
  return articles.filter(Boolean).sort((a, b) => String(b.date).localeCompare(String(a.date)))
}

/** 加载全部面试文章，内部做一次请求缓存 */
export function loadArticles() {
  if (!indexPromise) {
    indexPromise = buildIndex().catch((error) => {
      indexPromise = null
      throw error
    })
  }
  return indexPromise
}
