export function validUsername(value: string): boolean {
  return /^[a-z0-9_]{3,40}$/.test(value.trim())
}
function wellFormed(value: string): boolean {
  for (const character of value) {
    const code = character.codePointAt(0) ?? 0
    if (code >= 0xd800 && code <= 0xdfff) return false
  }
  return true
}
export function validPassword(value: string): boolean {
  return wellFormed(value) && [...value].length >= 8 && new TextEncoder().encode(value).length <= 72
}
export function validDisplayName(value: string): boolean {
  const text = value.trim()
  return wellFormed(text) && [...text].length >= 1 && [...text].length <= 64
}
