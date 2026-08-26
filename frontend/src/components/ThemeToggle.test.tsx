import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ThemeToggle } from './ThemeToggle'

/** In-memory storage stub — the runtime's own localStorage varies by environment. */
function stubStorage(initial: Record<string, string> = {}) {
  const store = new Map(Object.entries(initial))
  vi.stubGlobal('localStorage', {
    getItem: (key: string) => store.get(key) ?? null,
    setItem: (key: string, value: string) => store.set(key, value),
    removeItem: (key: string) => store.delete(key),
  })
  return store
}

function stubSystemTheme(dark: boolean) {
  vi.stubGlobal(
    'matchMedia',
    vi.fn(() => ({ matches: dark, addEventListener: () => {}, removeEventListener: () => {} })),
  )
}

beforeEach(() => {
  delete document.documentElement.dataset.theme
})

afterEach(() => vi.unstubAllGlobals())

describe('ThemeToggle', () => {
  it('follows the system preference on first visit', () => {
    stubStorage()
    stubSystemTheme(true)

    render(<ThemeToggle />)

    expect(document.documentElement.dataset.theme).toBe('dark')
    expect(screen.getByRole('button', { name: 'Светлая тема' })).toBeInTheDocument()
  })

  it('switches to the light theme and remembers the choice', async () => {
    const store = stubStorage()
    stubSystemTheme(true)
    render(<ThemeToggle />)

    await userEvent.click(screen.getByRole('button', { name: 'Светлая тема' }))

    expect(document.documentElement.dataset.theme).toBe('light')
    expect(store.get('delivery-calculator-theme')).toBe('light')
    expect(screen.getByRole('button', { name: 'Тёмная тема' })).toBeInTheDocument()
  })

  it('restores a stored choice over the system preference', () => {
    stubStorage({ 'delivery-calculator-theme': 'light' })
    stubSystemTheme(true)

    render(<ThemeToggle />)

    expect(document.documentElement.dataset.theme).toBe('light')
  })

  it('still renders when storage is unavailable', () => {
    vi.stubGlobal('localStorage', {
      getItem: () => {
        throw new Error('blocked')
      },
      setItem: () => {
        throw new Error('blocked')
      },
    })
    stubSystemTheme(false)

    render(<ThemeToggle />)

    expect(document.documentElement.dataset.theme).toBe('light')
  })
})
