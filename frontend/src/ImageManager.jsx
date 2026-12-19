import { useEffect, useState } from 'react';
import { catalogService } from './services/catalogService';

export default function ImageManager({ products, notify }) {
  const [productId, setProductId] = useState('');
  const [images, setImages] = useState([]);
  const [edit, setEdit] = useState(null);
  const [error, setError] = useState('');
  async function load(id) {
    if (!id) { setImages([]); return; }
    try { setImages(await catalogService.images.list(id)); setError(''); }
    catch { setError('Không tải được ảnh sản phẩm.'); }
  }
  useEffect(() => { setEdit(null); setImages([]); load(productId); }, [productId]);
  async function save(e) {
    e.preventDefault(); const form = e.currentTarget; const data = new FormData(form);
    const body = {imageUrl: data.get('imageUrl').trim(), primaryImage: data.get('primaryImage') === 'on'};
    try {
      if (edit) await catalogService.images.update(edit.id, body);
      else await catalogService.images.create(productId, body);
      form.reset(); setEdit(null); await load(productId); notify('Đã lưu ảnh');
    } catch (err) { notify(typeof err.response?.data?.message === 'string' ? err.response.data.message : 'Không lưu được ảnh'); }
  }
  async function remove(id) {
    if (!window.confirm('Xóa ảnh này?')) return;
    try { await catalogService.images.remove(id); setEdit(null); await load(productId); notify('Đã xóa ảnh'); }
    catch { notify('Không xóa được ảnh'); }
  }
  return <>
    <div className="panel-toolbar"><label>Chọn sản phẩm<select value={productId} onChange={e => setProductId(e.target.value)}>
      <option value="">Chọn sản phẩm</option>{products.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
    </select></label></div>
    {productId && <><form key={edit?.id || 'new'} className="admin-form" onSubmit={save}>
      <h3>{edit ? 'Sửa ảnh' : 'Thêm ảnh'}</h3>
      <label>URL ảnh<input name="imageUrl" required maxLength="500" defaultValue={edit?.imageUrl || ''}/></label>
      <label className="check-label"><input type="checkbox" name="primaryImage" defaultChecked={edit?.primaryImage || false}/> Ảnh chính</label>
      <div className="actions"><button className="primary">Lưu ảnh</button>
        {edit && <button type="button" className="secondary" onClick={() => setEdit(null)}>Hủy</button>}</div>
    </form>
    {error && <p className="panel-error">{error}</p>}
    <div className="admin-list">{images.map(i => <div className="admin-item" key={i.id}><span>{i.imageUrl}<small>{i.primaryImage ? 'Ảnh chính' : 'Ảnh phụ'}</small></span>
      <button className="secondary" onClick={() => setEdit(i)}>Sửa</button><button className="delete" onClick={() => remove(i.id)}>Xóa</button>
    </div>)}</div></>}
  </>;
}
