// Telegram username the CTA deep-links to (without @). Supplied by the owner
// as the current contact; override per environment via VITE_TELEGRAM_USERNAME.
export const TELEGRAM_USERNAME: string =
  import.meta.env.VITE_TELEGRAM_USERNAME ?? 'matrosovcmtn'
