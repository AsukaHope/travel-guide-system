// 轻量富文本清洗：攻略正文按契约使用 v-html 渲染，渲染前去掉脚本与事件属性
const BLOCKED_TAGS = 'script,style,iframe,object,embed,form,link,meta,base'

function isUnsafeUrl(value) {
  const compact = String(value || '').replace(/[\u0000-\u0020]+/g, '').toLowerCase()
  return /^(javascript:|vbscript:|data:text\/html)/.test(compact)
}

export function sanitizeHtml(html) {
  if (!html) return ''
  if (typeof window === 'undefined' || typeof window.DOMParser === 'undefined') {
    return String(html)
  }
  const doc = new window.DOMParser().parseFromString(
    `<div id="__tg_rich_root">${html}</div>`,
    'text/html'
  )
  const root = doc.getElementById('__tg_rich_root')
  if (!root) return ''

  root.querySelectorAll(BLOCKED_TAGS).forEach((el) => el.remove())

  root.querySelectorAll('*').forEach((el) => {
    Array.from(el.attributes).forEach((attr) => {
      const name = attr.name.toLowerCase()
      const value = attr.value || ''
      if (name.startsWith('on')) {
        el.removeAttribute(attr.name)
      } else if ((name === 'href' || name === 'src' || name === 'xlink:href') && isUnsafeUrl(value)) {
        el.removeAttribute(attr.name)
      } else if (name === 'style' && /expression\s*\(|javascript:|-moz-binding/i.test(value)) {
        el.removeAttribute(attr.name)
      }
    })
  })

  return root.innerHTML
}
