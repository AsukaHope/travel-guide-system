// 无外网图片依赖的封面占位：渐变 + emoji（同一 seed 得到稳定的结果）

const GRADIENTS = [
  'linear-gradient(135deg, #0f9b8e 0%, #57c7b8 100%)',
  'linear-gradient(135deg, #2f80ed 0%, #56ccf2 100%)',
  'linear-gradient(135deg, #f2994a 0%, #f2c94c 100%)',
  'linear-gradient(135deg, #8e2de2 0%, #4a00e0 100%)',
  'linear-gradient(135deg, #ff7a45 0%, #ffb199 100%)',
  'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
  'linear-gradient(135deg, #355c7d 0%, #6c5b7b 55%, #c06c84 100%)',
  'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  'linear-gradient(135deg, #f857a6 0%, #ff5858 100%)',
  'linear-gradient(135deg, #1d976c 0%, #93f9b9 100%)'
]

const EMOJIS = [
  '🧭', '🏞️', '⛰️', '🏖️', '🏯', '🌊', '🌴', '🌸', '🍁', '❄️',
  '🌋', '🏰', '🎡', '🛶', '🌅', '🗺️', '🏜️', '🌉', '🕌', '🐬', '🚵', '🎑'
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
  return GRADIENTS[hashCode(seed || '旅迹') % GRADIENTS.length]
}

export function placeholderEmoji(seed) {
  return EMOJIS[hashCode(seed || '旅迹') % EMOJIS.length]
}

/** 默认头像背景（昵称首字） */
export function avatarBackground(seed) {
  return placeholderGradient(seed || '旅行者')
}

export { GRADIENTS as coverGradients }
