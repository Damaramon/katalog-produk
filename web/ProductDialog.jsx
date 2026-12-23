import React, { useEffect, useRef, useState } from 'react'
import { api } from './api'

export default function ProductDialog({ item, hapus, close, done }) {
  const ref = useRef(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const edit = Boolean(item.id)

  useEffect(() => {
    ref.current.showModal()
  }, [])

  async function submit(e) {
    e.preventDefault()
    const data = Object.fromEntries(new FormData(e.currentTarget))
    if (!hapus && !data.name.trim()) return setError('Isi nama produk dulu.')
    const method = hapus ? 'DELETE' : edit ? 'PUT' : 'POST'
    setBusy(true)
    setError('')
    try {
      await api(edit ? 'products/' + item.id : 'products', { method, data: hapus ? undefined : data })
      done(hapus ? 'Produk dihapus' : edit ? 'Perubahan disimpan' : 'Produk ditambahkan')
    } catch (err) {
      setError(err.message)
      setBusy(false)
    }
  }

  return <dialog ref={ref} aria-labelledby="judul" onCancel={e => busy ? e.preventDefault() : close()}>
    <form onSubmit={submit}>
      <h2 id="judul">{hapus ? 'Hapus produk?' : edit ? 'Edit produk' : 'Tambah produk'}</h2>
      {hapus ? <p><b>{item.name}</b> akan dihapus dari katalog. Tindakan ini tidak bisa dibatalkan.</p> : <>
        <label>Nama produk
          <input name="name" defaultValue={item.name} maxLength="120" placeholder="Contoh: Kopi Susu" required />
        </label>
        <label>Harga (Rp)
          <input name="price" type="number" step="0.01" min="0" max="999999999999.99"
                 defaultValue={item.price} placeholder="0" required />
        </label>
        <label>Deskripsi <small>(opsional)</small>
          <textarea name="description" rows="4" defaultValue={item.description} maxLength="1000"
                    placeholder="Ukuran, varian, atau detail lainnya" />
        </label>
      </>}
      {error && <div className="error" role="alert">{error}</div>}
      <div className="actions">
        <button type="button" disabled={busy} onClick={close}>Batal</button>
        <button className={hapus ? 'danger' : 'primary'} disabled={busy}>
          {busy ? 'Sebentar…' : hapus ? 'Hapus' : 'Simpan'}
        </button>
      </div>
    </form>
  </dialog>
}
