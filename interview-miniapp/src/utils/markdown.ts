import MarkdownIt from 'markdown-it'

export interface MarkdownBlock {
  type: 'markdown' | 'code'
  content: string
  language?: string
}

export interface AnswerSection {
  title: string
  markdown: string
}

const SECTION_TITLES = ['回答重点', '扩展知识', '面试官追问', '补充问答']
const FENCE_PATTERN = /^\s*(```|~~~)\s*([\w+-]*)\s*$/

const md = new MarkdownIt({
  html: false,
  linkify: false,
  breaks: true,
  typographer: false,
})

md.renderer.rules.image = (tokens, index, options, _env, self) => {
  tokens[index].attrSet('loading', 'lazy')
  return self.renderToken(tokens, index, options)
}

md.renderer.rules.link_open = (tokens, index, options, _env, self) => {
  const href = String(tokens[index].attrGet('href') ?? '')
  if (!/^https?:\/\//i.test(href)) {
    tokens[index].attrSet('href', '')
  }
  return self.renderToken(tokens, index, options)
}

export function renderMarkdown(source: string): string {
  return md.render(source)
}

export function splitCodeBlocks(source: string): MarkdownBlock[] {
  const lines = source.split(/\r?\n/)
  const blocks: MarkdownBlock[] = []
  let markdownLines: string[] = []
  let codeLines: string[] = []
  let language = ''
  let inCode = false

  function flushMarkdown(): void {
    const content = markdownLines.join('\n').trim()
    if (content) {
      blocks.push({ type: 'markdown', content })
    }
    markdownLines = []
  }

  lines.forEach((line) => {
    const fence = line.match(FENCE_PATTERN)
    if (fence) {
      if (!inCode) {
        flushMarkdown()
        inCode = true
        language = fence[2] ?? ''
        codeLines = []
      } else {
        blocks.push({ type: 'code', content: codeLines.join('\n'), language })
        inCode = false
        codeLines = []
      }
      return
    }
    if (inCode) {
      codeLines.push(line)
    } else {
      markdownLines.push(line)
    }
  })

  if (inCode) {
    blocks.push({ type: 'code', content: codeLines.join('\n'), language })
  } else {
    flushMarkdown()
  }
  return blocks
}

export function splitAnswerSections(source: string): AnswerSection[] {
  const lines = source.replace(/\r\n/g, '\n').split('\n')
  const sections: Array<{ title: string; lines: string[] }> = []
  const preamble: string[] = []
  let current: { title: string; lines: string[] } | null = null
  let inCode = false

  lines.forEach((line) => {
    if (FENCE_PATTERN.test(line)) {
      inCode = !inCode
    }
    const heading = !inCode ? line.match(/^###\s+(.+?)\s*$/) : null
    const matchedTitle = heading
      ? SECTION_TITLES.find((title) => heading[1].startsWith(title))
      : undefined
    if (matchedTitle) {
      if (current) {
        sections.push(current)
      }
      current = { title: matchedTitle, lines: [] }
      return
    }
    if (current) {
      current.lines.push(line)
    } else {
      preamble.push(line)
    }
  })

  if (current) {
    sections.push(current)
  }

  const nonEmpty = sections.filter((section) => section.lines.join('').trim())
  if (nonEmpty.length === 0) {
    return [{ title: '回答重点', markdown: source.trim() }]
  }

  const intro = preamble.join('\n').trim()
  if (intro) {
    nonEmpty[0].lines.unshift(intro)
  }
  return nonEmpty.map((section) => ({
    title: section.title,
    markdown: section.lines.join('\n').trim(),
  }))
}
