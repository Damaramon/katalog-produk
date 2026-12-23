import React, { useEffect, useRef, useState } from 'react'
import { api } from './api'
import ProductDialog from './ProductDialog'

const rupiah = new Intl.NumberFormat('id-ID', {
  style: 'currency', currency: 'IDR', minimumFractionDigits: 2, trailingZeroDisplay: 'stripIfInteger'
})
const tgl = new Intl.DateTimeFormat('id-ID', { day: 'numeric', month: 'short', year: 'numeric' })

export default function Products({ email, refresh }) {
  const filter = useRef(null)
  const [q, setQ] = useState({ page: 1 })
  const [data, setData] = useState(null)
  const [busy, setBusy] = useState(true)
  const [error, setError] = useState('')
  const [dialog, setDialog] = useState(null)
  const [msg, setMsg] = useState('')
  const adaFilter = Boolean(q.name || q.minPrice || q.maxPrice)
  const jmlPage = data ? Math.ceil(data.total / data.size) : 0

  useEffect(() => {
    const ctrl = new AbortController()
    setBusy(true)
    setError('')
    api('products?' + new URLSearchParams(q), { signal: ctrl.signal })
      .then(res => {
        if (ctrl.signal.aborted) return
        if (!res.items.length && q.page > 1) {
          setQ({ ...q, page: Math.max(1, Math.ceil(res.total / res.size)) })
        } else {
          setData(res)
        }
      })
      .catch(err => {
        if (!ctrl.signal.aborted) {
          setError(err.message)
          setData(null)
        }
      })
      .finally(() => { if (!ctrl.signal.aborted) setBusy(false) })
    return () => ctrl.abort()
  }, [q])

  useEffect(() => {
    if (!msg) return
    const timer = setTimeout(() => setMsg(''), 2800)
    return () => clearTimeout(timer)
  }, [msg])

  function cari(e) {
    e.preventDefault()
    const params = { page: 1 }
    for (const [key, val] of new FormData(filter.current)) {
      if (val.trim()) params[key] = val.trim()
    }
    setQ(params)
  }

  function reset() {
    filter.current.reset()
    setQ({ page: 1 })
  }

  function done(message) {
    if (dialog.item.id) setQ({ ...q })
    else reset()
    setMsg(message)
    setDialog(null)
  }

  async function logout() {
    try {
      await api('auth/logout', { method: 'POST' })
      await refresh()
    } catch (err) {
      setError(err.message)
    }
  }

  return <>
    <header>
      <div className="wrap bar">
        <div className="brand">Rak</div>
        <div className="account">
          <span className="email">{email}</span>
          <button className="link" onClick={logout}>Keluar</button>
        </div>
      </div>
    </header>
    <main className="wrap catalog">
      <div className="bar title">
        <h1>Daftar produk</h1>
        <button className="primary" onClick={() => setDialog({ item: {} })}>Tambah produk</button>
      </div>

      <section className="panel" aria-label="Katalog">
        <form className="filter" ref={filter} onSubmit={cari}>
          <input className="search" type="search" aria-label="Nama produk" name="name" placeholder="Cari nama produk" maxLength="120" />
          <input aria-label="Harga minimum" name="minPrice" type="number" min="0" max="999999999999.99"
                 step="0.01" placeholder="Harga min (Rp)" />
          <input aria-label="Harga maksimum" name="maxPrice" type="number" min="0" max="999999999999.99"
                 step="0.01" placeholder="Harga maks (Rp)" />
          <button type="submit" className="apply">Terapkan</button>
          <button type="button" onClick={reset} className="link">Reset</button>
        </form>
        {error && <div className="error" role="alert">{error}</div>}
        {busy && <div className="empty" role="status">Memuat produk…</div>}
        {!busy && data && (data.items.length ? <>
          <table>
            <thead>
              <tr><th>Produk</th><th>Harga</th><th>Ditambahkan</th><th>Aksi</th></tr>
            </thead>
            <tbody>
              {data.items.map(item => <tr key={item.id}>
                <td className="product">
                  <b>{item.name}</b>
                  {item.description && <p>{item.description}</p>}
                </td>
                <td className="price">{rupiah.format(item.price)}</td>
                <td className="date">{tgl.format(new Date(item.createdAt))}</td>
                <td>
                  <div className="buttons">
                    <button className="link" aria-label={'Edit ' + item.name}
                            onClick={() => setDialog({ item })}>Edit</button>
                    <button className="link remove" aria-label={'Hapus ' + item.name}
                            onClick={() => setDialog({ item, hapus: true })}>Hapus</button>
                  </div>
                </td>
              </tr>)}
            </tbody>
          </table>
          <div className="bar pagination">
            <span>{(q.page - 1) * data.size + 1}–{Math.min(q.page * data.size, data.total)} dari {data.total} produk</span>
            <div className="buttons">
              <button disabled={q.page === 1} onClick={() => setQ({ ...q, page: q.page - 1 })}>
                Sebelumnya
              </button>
              <span>{q.page} / {jmlPage}</span>
              <button disabled={q.page >= jmlPage} onClick={() => setQ({ ...q, page: q.page + 1 })}>
                Berikutnya
              </button>
            </div>
          </div>
        </> : <div className="empty">
          <h2>{adaFilter ? 'Produk tidak ditemukan' : 'Belum ada produk'}</h2>
          {adaFilter ? <button className="link" onClick={reset}>Hapus filter</button> :
            <p>Klik Tambah produk untuk mengisi katalog.</p>}
        </div>)}
      </section>
      {dialog && <ProductDialog {...dialog} close={() => setDialog(null)} done={done} />}
      {msg && <div role="status" className="toast">{msg}</div>}
    </main>
  </>
}
