import { marked } from 'marked'

const hljs = globalThis.hljs

marked.setOptions({ gfm: true, breaks: true })

/**
 * 解析 Markdown 文件头部的 front matter。
 * 支持 `key: value`、数组 `key: [a, b]`、带引号的字符串。
 */
export function parseFrontMatter(raw) {
  const match = /^---\r?\n([\s\S]*?)\r?\n---\r?\n?/.exec(raw)
  if (!match) {
    return { data: {}, body: raw }
  }
  const data = {}
  for (const line of match[1].split(/\r?\n/)) {
    if (!line.trim() || line.trim().startsWith('#')) continue
    const separator = line.indexOf(':')
    if (separator === -1) continue
    const key = line.slice(0, separator).trim()
    const value = line.slice(separator + 1).trim()
    data[key] = parseValue(value)
  }
  return { data, body: raw.slice(match[0].length) }
}

function parseValue(value) {
  const unquoted = value.replace(/^["']|["']$/g, '')
  if (value.startsWith('[') && value.endsWith(']')) {
    return value
      .slice(1, -1)
      .split(',')
      .map((item) => item.trim().replace(/^["']|["']$/g, ''))
      .filter(Boolean)
  }
  return unquoted
}

/** 去掉 Markdown 标记，用于搜索与字数统计 */
export function stripMarkdown(source) {
  return source
    .replace(/```[\s\S]*?```/g, ' ')
    .replace(/`[^`]*`/g, ' ')
    .replace(/!\[[^\]]*\]\([^)]*\)/g, ' ')
    .replace(/\[([^\]]*)\]\([^)]*\)/g, '$1')
    .replace(/^#{1,6}\s+/gm, '')
    .replace(/[*_>~|-]{1,}/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
}

function slugify(text) {
  return (
    String(text)
      .trim()
      .toLowerCase()
      .replace(/[^\w\u4e00-\u9fa5\s-]/g, '')
      .replace(/\s+/g, '-')
      .replace(/-+/g, '-')
      .replace(/^-|-$/g, '') || 'section'
  )
}

function highlightCode(codeEl) {
  const languageClass = Array.from(codeEl.classList).find((name) => name.startsWith('language-'))
  const language = languageClass ? languageClass.slice('language-'.length) : ''
  const source = codeEl.textContent

  if (!hljs) {
    return language || 'text'
  }
  try {
    if (language && hljs.getLanguage(language)) {
      codeEl.innerHTML = hljs.highlight(source, { language, ignoreIllegals: true }).value
      codeEl.classList.add('hljs')
      return language
    }
    const auto = hljs.highlightAuto(source)
    codeEl.innerHTML = auto.value
    codeEl.classList.add('hljs')
    return language || auto.language || 'text'
  } catch (error) {
    console.warn('[markdown] 代码高亮失败', error)
    return language || 'text'
  }
}

const COPY_ICON =
  '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" ' +
  'stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' +
  '<rect x="9" y="9" width="11" height="11" rx="2"></rect>' +
  '<path d="M15 5.5V5a2 2 0 0 0-2-2H5a2 2 0 0 0-2 2v8a2 2 0 0 0 2 2h.5"></path></svg>'

/**
 * 渲染 Markdown，同时完成：标题 id、目录提取、代码高亮、代码块工具条、表格容器。
 * 返回 { html, headings, plain }
 */
export function renderMarkdown(source) {
  const html = marked.parse(source)
  const doc = new DOMParser().parseFromString(html, 'text/html')

  const headings = []
  const usedSlugs = new Map()

  doc.body.querySelectorAll('h2, h3').forEach((heading) => {
    const text = heading.textContent.trim()
    const base = slugify(text)
    const count = usedSlugs.get(base) || 0
    usedSlugs.set(base, count + 1)
    const id = count === 0 ? base : `${base}-${count + 1}`
    heading.setAttribute('id', id)
    headings.push({ id, text, level: Number(heading.tagName.slice(1)) })
  })

  doc.body.querySelectorAll('table').forEach((table) => {
    const wrapper = doc.createElement('div')
    wrapper.className = 'table-wrap'
    table.replaceWith(wrapper)
    wrapper.appendChild(table)
  })

  doc.body.querySelectorAll('pre > code').forEach((codeEl) => {
    const pre = codeEl.parentElement
    const language = highlightCode(codeEl)

    const block = doc.createElement('div')
    block.className = 'code-block'

    const bar = doc.createElement('div')
    bar.className = 'code-block__bar'
    bar.innerHTML =
      `<span class="code-block__lang">${language}</span>` +
      `<button class="code-block__copy" type="button" data-copy-code aria-label="Copy code">${COPY_ICON}</button>`

    pre.replaceWith(block)
    block.append(bar, pre)
  })

  doc.body.querySelectorAll('a[href]').forEach((link) => {
    const href = link.getAttribute('href') || ''
    if (/^https?:\/\//i.test(href)) {
      link.setAttribute('target', '_blank')
      link.setAttribute('rel', 'noopener noreferrer')
    }
  })

  doc.body.querySelectorAll('img').forEach((img) => {
    img.setAttribute('loading', 'lazy')
  })

  return {
    html: doc.body.innerHTML,
    headings,
    plain: stripMarkdown(source)
  }
}
