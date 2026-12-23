import React, { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { api } from './api'
import Products from './Products'

function Login({ refresh, expired }) {
  const [daftar, setDaftar] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState(expired ? 'Sesi sudah habis. Silakan masuk lagi.' : '')

  async function submit(e) {
    e.preventDefault()
    const form = new FormData(e.currentTarget)
    const data = { email: form.get('email').trim(), password: form.get('password') }
    setBusy(true)
    setError('')
    try {
      if (daftar) await api('auth/register', { method: 'POST', data })
      await api('auth/login', { method: 'POST', data: new URLSearchParams(data) })
      await refresh()
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  return <main className="login">
    <form className="login-card" onSubmit={submit}>
      <div className="brand">Rak</div>
      <h1>{daftar ? 'Buat akun' : 'Masuk ke katalog'}</h1>
      <label>Email
        <input name="email" type="email" autoComplete="email" placeholder="nama@email.com" maxLength="254" required />
      </label>
      <label>Password
        <input name="password" type="password" autoComplete={daftar ? 'new-password' : 'current-password'}
               placeholder={daftar ? 'Minimal 8 karakter' : 'Masukkan password'} required minLength="8" maxLength="72" />
      </label>
      {error && <div className="error" role="alert">{error}</div>}
      <button className="primary" disabled={busy}>
        {busy ? 'Sebentar…' : daftar ? 'Daftar' : 'Masuk'}
      </button>
      <div className="switch">
        {daftar ? 'Sudah punya akun?' : 'Belum punya akun?'}{' '}
        <button className="link" type="button" disabled={busy} onClick={() => {
          setDaftar(!daftar)
          setError('')
        }}>{daftar ? 'Masuk' : 'Daftar'}</button>
      </div>
    </form>
  </main>
}

function App() {
  const [session, setSession] = useState(null)
  const [failed, setFailed] = useState(false)

  async function refresh(expired = false) {
    setFailed(false)
    try {
      const info = await api('auth/session')
      setSession({ ...info, expired })
    } catch {
      setFailed(true)
    }
  }

  useEffect(() => {
    refresh()
    function onExpired() {
      setSession(null)
      refresh(true)
    }
    window.addEventListener('session-expired', onExpired)
    return () => window.removeEventListener('session-expired', onExpired)
  }, [])

  if (failed) return <main className="login"><button onClick={() => refresh()}>Koneksi gagal. Coba lagi</button></main>
  if (!session) return <div className="login" role="status">Memuat…</div>
  if (!session.email) return <Login refresh={refresh} expired={session.expired} />
  return <Products key={session.email} email={session.email} refresh={refresh} />
}

createRoot(document.getElementById('root')).render(<App />)
