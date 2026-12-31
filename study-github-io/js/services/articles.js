import { renderMarkdown, parseFrontMatter } from '../utils/markdown.js'

const CONTENT_BASE = new URL('content/interview/', document.baseURI)

let indexPromise = null
const detailCache = new Map()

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

function normalizeEntry(entry) {
  const tags = Array.isArray(entry.tags) ? entry.tags : []
  return {
    slug: entry.slug,
    file: entry.file,
    title: entry.title || entry.slug,
    titleEn: entry.titleEn || '',
    summary: entry.summary || '',
    summaryEn: entry.summaryEn || '',
    category: entry.category || 'other',
    tags,
    date: entry.date || '',
    level: entry.level === 'advanced' ? 'advanced' : 'basic',
    access: entry.access === 'member' ? 'member' : 'public',
    readTime: Number(entry.readTime) || 1,
    // 列表页只按标题、摘要、标签检索，正文在详情页按需加载
    searchText: [entry.title, entry.titleEn, entry.summary, entry.summaryEn, tags.join(' ')]
      .filter(Boolean)
      .join(' ')
      .toLowerCase()
  }
}

/** 加载文章索引（只含元信息，不解析正文） */
export function loadArticles() {
  if (!indexPromise) {
    indexPromise = readContent('manifest.json')
      .then((raw) => {
        const data = JSON.parse(raw)
        const list = Array.isArray(data) ? data : data.articles || []
        return list
          .map(normalizeEntry)
          .sort((a, b) => String(b.date).localeCompare(String(a.date)))
      })
      .catch((error) => {
        indexPromise = null
        throw error
      })
  }
  return indexPromise
}

/** 按需加载并渲染单篇文章（含正文 HTML 与标题目录） */
export function loadArticle(slug) {
  if (detailCache.has(slug)) {
    return detailCache.get(slug)
  }

  const promise = (async () => {
    const list = await loadArticles()
    const meta = list.find((item) => item.slug === slug)
    if (!meta) return null

    const raw = await readContent(meta.file)
    const { data, body } = parseFrontMatter(raw)
    const rendered = renderMarkdown(body)

    return {
      ...meta,
      title: data.title || meta.title,
      titleEn: data.title_en || meta.titleEn,
      summary: data.summary || meta.summary,
      summaryEn: data.summary_en || meta.summaryEn,
      html: rendered.html,
      headings: rendered.headings
    }
  })()

  detailCache.set(slug, promise)
  return promise
}
