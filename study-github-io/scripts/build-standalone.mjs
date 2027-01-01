/**
 * 生成可离线打开的静态包：dist/
 *
 * 与源码版差异：
 * 1. 所有 ES Module 与 vendor 依赖被打成单个 IIFE（dist/app.js），不再需要 importmap / type=module；
 * 2. Markdown 文章与 manifest 内联为 dist/article-content.js，不再依赖 fetch；
 * 3. index.html 去掉 importmap，改用普通 script 引入。
 *
 * 用法：node scripts/build-standalone.mjs
 */
import { execSync } from 'node:child_process'
import { cpSync, mkdirSync, readFileSync, rmSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = join(dirname(fileURLToPath(import.meta.url)), '..')
const dist = join(root, 'dist')

/** 需要内联正文的模块，与 js/config/navigation.js 的 contentDir 保持一致 */
const CONTENT_MODULES = ['interview', 'exam']

const ESBUILD = 'npx --yes esbuild@0.21.5'
const vendor = (file) => join(root, 'vendor', file).replace(/\\/g, '/')
const aliases = [
  `vue=${vendor('vue.esm-browser.prod.js')}`,
  `vue-router=${vendor('vue-router.esm-browser.js')}`,
  `vue-i18n=${vendor('vue-i18n.esm-browser.prod.js')}`,
  `@vue/devtools-api=${vendor('devtools-api/index.js')}`,
  `marked=${vendor('marked.esm.js')}`
]

function buildBundle() {
  const aliasFlags = aliases.map((item) => `--alias:${item}`).join(' ')
  execSync(
    `${ESBUILD} js/main.js --bundle --format=iife --target=es2019 --minify ` +
      `--outfile=dist/app.js ${aliasFlags}`,
    { cwd: root, stdio: 'inherit' }
  )
}

function buildContent() {
  // 按模块分组内联，服务层用 __ARTICLE_CONTENT__[moduleId][fileName] 取值
  const payload = {}

  for (const moduleId of CONTENT_MODULES) {
    const dir = join(root, 'content', moduleId)
    const manifest = JSON.parse(readFileSync(join(dir, 'manifest.json'), 'utf8'))
    const entries = Array.isArray(manifest) ? manifest : manifest.articles || []
    const files = entries
      .map((item) => (typeof item === 'string' ? item : item.file))
      .filter(Boolean)

    payload[moduleId] = { 'manifest.json': JSON.stringify(manifest) }
    files.forEach((file) => {
      payload[moduleId][file] = readFileSync(join(dir, file), 'utf8')
    })
  }

  writeFileSync(
    join(dist, 'article-content.js'),
    `/* 由 scripts/build-standalone.mjs 生成，请勿手动修改 */\nglobalThis.__ARTICLE_CONTENT__ = ${JSON.stringify(payload)}\n`,
    'utf8'
  )
}

function buildHtml() {
  const source = readFileSync(join(root, 'index.html'), 'utf8')
  const html = source
    .replace(/\n\s*<script type="importmap">[\s\S]*?<\/script>/, '')
    .replace(
      '<script type="module" src="./js/main.js"></script>',
      '<script defer src="./article-content.js"></script>\n    <script defer src="./app.js"></script>'
    )

  if (html.includes('importmap') || html.includes('type="module"')) {
    throw new Error('index.html 转换失败，请检查构建脚本里的替换规则')
  }

  writeFileSync(join(dist, 'index.html'), html, 'utf8')
}

function copyAssets() {
  cpSync(join(root, 'assets/css'), join(dist, 'assets/css'), { recursive: true })
  cpSync(join(root, 'assets/images'), join(dist, 'assets/images'), { recursive: true })
  cpSync(join(root, 'assets/favicon.svg'), join(dist, 'assets/favicon.svg'))

  mkdirSync(join(dist, 'vendor'), { recursive: true })
  cpSync(
    join(root, 'vendor/highlight.min.js'),
    join(dist, 'vendor/highlight.min.js')
  )
  cpSync(
    join(root, 'vendor/highlight-github.min.css'),
    join(dist, 'vendor/highlight-github.min.css')
  )
}

rmSync(dist, { recursive: true, force: true })
mkdirSync(dist, { recursive: true })

buildBundle()
buildContent()
buildHtml()
copyAssets()

console.log('静态包已生成：dist/index.html（可直接双击打开）')
