import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState, type ReactNode } from 'react'
import { useNavigate } from 'react-router-dom'
import { api, configureApiAuth } from './api'

export type Role = 'ADMIN' | 'STAFF' | string

type TokenResponse = {
  accessToken: string
  refreshToken: string
  user?: { name?: string; email?: string }
}

type AuthContextValue = {
  accessToken: string | null
  roles: Role[]
  userName: string
  login: (email: string, password: string) => Promise<Role[]>
  register: (name: string, email: string, password: string) => Promise<void>
  refreshAccessToken: () => Promise<string>
  logout: () => Promise<void>
}

const AuthContext = createContext<AuthContextValue | null>(null)

export function decodeTokenRoles(token: string): Role[] {
  try {
    const payload = token.split('.')[1]
    if (!payload) return []
    const base64 = payload.replace(/-/g, '+').replace(/_/g, '/')
    const normalized = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')
    const decoded = JSON.parse(atob(normalized)) as { roles?: unknown }
    const claim = decoded.roles
    const roles = Array.isArray(claim) ? claim : typeof claim === 'string' ? claim.split(/[,\s]+/) : []
    return roles
      .filter((role): role is string => typeof role === 'string')
      .map((role) => role.replace(/^ROLE_/, '').trim())
      .filter(Boolean)
  } catch {
    return []
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const navigate = useNavigate()
  const [accessToken, setAccessToken] = useState<string | null>(null)
  const [roles, setRoles] = useState<Role[]>([])
  const [userName, setUserName] = useState('')
  const accessTokenRef = useRef<string | null>(null)
  const refreshTokenRef = useRef<string | null>(null)

  const setTokens = useCallback((tokens: TokenResponse) => {
    accessTokenRef.current = tokens.accessToken
    refreshTokenRef.current = tokens.refreshToken
    setAccessToken(tokens.accessToken)
    setRoles(decodeTokenRoles(tokens.accessToken))
    if (tokens.user?.name) setUserName(tokens.user.name)
  }, [])

  const clearSession = useCallback(() => {
    accessTokenRef.current = null
    refreshTokenRef.current = null
    setAccessToken(null)
    setRoles([])
    setUserName('')
  }, [])

  const refreshAccessToken = useCallback(async () => {
    const tokens = await api.post<TokenResponse>('/auth/v1/refresh', {
      refreshToken: refreshTokenRef.current,
    })
    setTokens(tokens)
    return tokens.accessToken
  }, [setTokens])

  const login = useCallback(async (email: string, password: string) => {
    const tokens = await api.post<TokenResponse>('/auth/v1/login', { email, password })
    setTokens(tokens)
    return decodeTokenRoles(tokens.accessToken)
  }, [setTokens])

  const register = useCallback(async (name: string, email: string, password: string) => {
    await api.post('/auth/v1/register', { name, email, password })
    await login(email, password)
  }, [login])

  const logout = useCallback(async () => {
    try {
      await api.post('/auth/v1/logout')
    } finally {
      clearSession()
      navigate('/login', { replace: true })
    }
  }, [clearSession, navigate])

  useEffect(() => {
    configureApiAuth({
      getAccessToken: () => accessTokenRef.current,
      refreshAccessToken,
      onUnauthorized: () => {
        clearSession()
        navigate('/login', { replace: true })
      },
    })
    return () => configureApiAuth(null)
  }, [clearSession, navigate, refreshAccessToken])

  const value = useMemo(
    () => ({ accessToken, roles, userName, login, register, refreshAccessToken, logout }),
    [accessToken, roles, userName, login, register, refreshAccessToken, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const value = useContext(AuthContext)
  if (!value) throw new Error('useAuth must be used within AuthProvider')
  return value
}

export function defaultAppPath(roles: Role[]) {
  if (roles.length === 0) return '/get-started'
  return roles.includes('ADMIN') ? '/analytics' : '/patients'
}
