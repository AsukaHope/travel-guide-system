// 无外网图片依赖的封面占位：渐变 + emoji（同一 seed 得到稳定的结果）

// 哆啦A梦风格封面渐变：蓝白为主，点缀项圈红与铃铛黄
const GRADIENTS = [
  'linear-gradient(135deg, #0a6fc4 0%, #4ec3ff 100%)',
  'linear-gradient(135deg, #1b9df0 0%, #8bdcff 100%)',
  'linear-gradient(135deg, #e63946 0%, #ff8a9a 100%)',
  'linear-gradient(135deg, #ffb020 0%, #ffe08a 100%)',
  'linear-gradient(135deg, #2f6fed 0%, #56ccf2 100%)',
  'linear-gradient(135deg, #0f8fe6 0%, #6ad3ff 100%)',
  'linear-gradient(135deg, #405de6 0%, #7f9cff 100%)',
  'linear-gradient(135deg, #00a6d6 0%, #7be0ff 100%)',
  'linear-gradient(135deg, #e63946 0%, #ffb020 100%)',
  'linear-gradient(135deg, #0a6fc4 0%, #38b6ff 100%)'
]

const EMOJIS = [
  '🧭', '🏞️', '⛰️', '🏖️', '🏯', '🌊', '🌴', '🌸', '🍁', '❄️',
  '🌋', '🏰', '🎡', '🛶', '🌅', '🗺️', '🏜️', '🌉', '🕌', '🐬', '🚵', '🎑', '🚪', '🔔'
]

export function hashCode(input) {
  const text = String(input ?? '')
  let hash = 0
  for (let i = 0; i < text.length; i += 1) {
    hash = (hash * 31 + text.charCodeAt(i)) >>> 0
  }
  return hash
}

export function placeholderGradient(seed) {
  return GRADIENTS[hashCode(seed || '任意门') % GRADIENTS.length]
}

export function placeholderEmoji(seed) {
  return EMOJIS[hashCode(seed || '任意门') % EMOJIS.length]
}

/** 默认头像背景（昵称首字） */
export function avatarBackground(seed) {
  return placeholderGradient(seed || '旅行者')
}

export { GRADIENTS as coverGradients }
