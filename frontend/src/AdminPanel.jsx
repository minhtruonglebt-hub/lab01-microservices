import { useEffect, useState } from 'react';
import { NavLink } from 'react-router-dom';
import { catalogService } from './services/catalogService';
import { orderService, notificationService } from './services/orderService';
import ImageManager from './ImageManager';
import './admin.css';

const money = n => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(n || 0);
const messageOf = (err, fallback) => {
  const message = err.response?.data?.message;
  return typeof message === 'string' ? message : fallback;
};
const statusLabels = {
  PENDING: 'Chờ xác nhận', CONFIRMED: 'Đã xác nhận', SHIPPING: 'Đang giao',
  COMPLETED: 'Hoàn thành', CANCELLED: 'Đã hủy'
};
const transitions = {
  PENDING: ['CONFIRMED', 'CANCELLED'], CONFIRMED: ['SHIPPING', 'CANCELLED'],
  SHIPPING: ['COMPLETED'], COMPLETED: [], CANCELLED: []
};
const dateText = value => value ? new Date(value).toLocaleString('vi-VN') : '—';

function ProductManager({ products, categories, brands, reloadCatalog, notify }) {
  const [edit, setEdit] = useState(null);
  const [busy, setBusy] = useState(false);

  async function save(e) {
    e.preventDefault();
    const form = e.currentTarget;
    const data = new FormData(form);
    const body = {
      name: data.get('name').trim(), description: data.get('description'),
      price: Number(data.get('price')), quantity: Number(data.get('quantity')),
      categoryId: Number(data.get('categoryId')), brandId: Number(data.get('brandId')),
      active: data.get('active') === 'on'
    };
    setBusy(true);
    try {
      if (edit) await catalogService.products.update(edit.id, body);
      else await catalogService.products.create(body);
      form.reset();
      setEdit(null);
      await reloadCatalog();
      notify('Đã lưu sản phẩm');
    } catch (err) { notify(messageOf(err, 'Không lưu được sản phẩm')); }
    finally { setBusy(false); }
  }

  async function remove(product) {
    if (!window.confirm('Xóa sản phẩm ' + product.name + '?')) return;
    try {
      await catalogService.products.remove(product.id);
      if (edit?.id === product.id) setEdit(null);
      await reloadCatalog();
      notify('Đã xóa sản phẩm');
    } catch (err) { notify(messageOf(err, 'Không xóa được sản phẩm')); }
  }

  return <>
    <form key={edit?.id || 'new'} className="admin-form" onSubmit={save}>
      <h3>{edit ? 'Cập nhật sản phẩm #' + edit.id : 'Thêm sản phẩm'}</h3>
      <label>Tên sản phẩm<input name="name" required maxLength="200" defaultValue={edit?.name || ''}/></label>
      <label>Mô tả<textarea name="description" maxLength="2000" defaultValue={edit?.description || ''}/></label>
      <div className="form-row">
        <label>Giá bán<input name="price" type="number" min="0.01" step="0.01" required defaultValue={edit?.price ?? ''}/></label>
        <label>Tồn kho<input name="quantity" type="number" min="0" required defaultValue={edit?.quantity ?? ''}/></label>
      </div>
      <div className="form-row">
        <label>Loại hàng<select name="categoryId" required defaultValue={edit?.categoryId || ''}>
          <option value="" disabled>Chọn loại hàng</option>
          {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select></label>
        <label>Thương hiệu<select name="brandId" required defaultValue={edit?.brandId || ''}>
          <option value="" disabled>Chọn thương hiệu</option>
          {brands.map(b => <option key={b.id} value={b.id}>{b.name}</option>)}
        </select></label>
      </div>
      <label className="check-label"><input name="active" type="checkbox" defaultChecked={edit?.active ?? true}/> Đang bán</label>
      <div className="actions"><button className="primary" disabled={busy}>{edit ? 'Lưu thay đổi' : 'Thêm sản phẩm'}</button>
        {edit && <button type="button" className="secondary" onClick={() => setEdit(null)}>Hủy</button>}</div>
    </form>
    <div className="admin-list">{products.map(p => <div className="admin-item" key={p.id}>
      <span>{p.name}<small>{p.categoryName} · {p.brandName} · Tồn {p.quantity} · {p.active ? 'Đang bán' : 'Ngừng bán'}</small></span>
      <b>{money(p.price)}</b><button className="secondary" onClick={() => { setEdit(p); window.scrollTo({top: 0, behavior: 'smooth'}); }}>Sửa</button>
      <button className="delete" onClick={() => remove(p)}>Xóa</button>
    </div>)}</div>
  </>;
}

function ReferenceManager({ kind, rows, reloadCatalog, notify }) {
  const [edit, setEdit] = useState(null);
  const [busy, setBusy] = useState(false);
  const label = kind === 'categories' ? 'loại hàng' : 'thương hiệu';
  async function save(e) {
    e.preventDefault();
    const form = e.currentTarget;
    const data = new FormData(form);
    const body = {name: data.get('name').trim(), description: data.get('description')};
    setBusy(true);
    try {
      if (edit) await catalogService[kind].update(edit.id, body);
      else await catalogService[kind].create(body);
      form.reset(); setEdit(null); await reloadCatalog(); notify('Đã lưu ' + label);
    } catch (err) { notify(messageOf(err, 'Không lưu được ' + label)); }
    finally { setBusy(false); }
  }
  async function remove(row) {
    if (!window.confirm('Xóa ' + row.name + '?')) return;
    try {
      await catalogService[kind].remove(row.id);
      if (edit?.id === row.id) setEdit(null);
      await reloadCatalog(); notify('Đã xóa ' + label);
    } catch (err) { notify(messageOf(err, 'Không xóa được ' + label)); }
  }
  return <>
    <form key={edit?.id || 'new'} className="admin-form" onSubmit={save}>
      <h3>{edit ? 'Sửa ' : 'Thêm '}{label}</h3>
      <label>Tên<input name="name" required maxLength="100" defaultValue={edit?.name || ''}/></label>
      <label>Mô tả<textarea name="description" maxLength="500" defaultValue={edit?.description || ''}/></label>
      <div className="actions"><button className="primary" disabled={busy}>Lưu</button>
        {edit && <button type="button" className="secondary" onClick={() => setEdit(null)}>Hủy</button>}</div>
    </form>
    <div className="admin-list">{rows.map(row => <div className="admin-item" key={row.id}>
      <span>{row.name}<small>{row.description || 'Không có mô tả'}</small></span>
      <button className="secondary" onClick={() => setEdit(row)}>Sửa</button>
      <button className="delete" onClick={() => remove(row)}>Xóa</button>
    </div>)}</div>
  </>;
}

function OrderEditor({ order, products, onCancel, onSaved, notify }) {
  const [form, setForm] = useState({
    customerId: order.customerId, customerName: order.customerName, customerPhone: order.customerPhone,
    shippingAddress: order.shippingAddress,
    items: order.items.map(i => ({productId: i.productId, quantity: i.quantity}))
  });
  const [busy, setBusy] = useState(false);
  const field = (name, value) => setForm(f => ({...f, [name]: value}));
  const item = (index, changes) => setForm(f => ({...f, items: f.items.map((i, n) => n === index ? {...i, ...changes} : i)}));
  async function save(e) {
    e.preventDefault(); setBusy(true);
    try { await orderService.update(order.id, form); onSaved(); notify('Đã cập nhật đơn hàng'); }
    catch (err) { notify(messageOf(err, 'Không cập nhật được đơn hàng')); }
    finally { setBusy(false); }
  }
  return <form className="admin-form order-editor" onSubmit={save}>
    <h3>Sửa đơn #{order.id}</h3>
    <label>Người nhận<input required maxLength="100" value={form.customerName} onChange={e => field('customerName', e.target.value)}/></label>
    <label>Số điện thoại<input required maxLength="20" value={form.customerPhone} onChange={e => field('customerPhone', e.target.value)}/></label>
    <label>Địa chỉ<textarea required maxLength="255" value={form.shippingAddress} onChange={e => field('shippingAddress', e.target.value)}/></label>
    {form.items.map((i, n) => <div className="form-row" key={n}>
      <label>Sản phẩm<select required value={i.productId} onChange={e => item(n, {productId: Number(e.target.value)})}>
        {products.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
      </select></label>
      <label>Số lượng<input type="number" min="1" required value={i.quantity} onChange={e => item(n, {quantity: Number(e.target.value)})}/></label>
      <button type="button" className="delete" disabled={form.items.length === 1} onClick={() => field('items', form.items.filter((_, index) => index !== n))}>Bỏ</button>
    </div>)}
    <div className="actions">
      <button type="button" className="secondary" disabled={!products.length} onClick={() => field('items', [...form.items, {productId: products[0].id, quantity: 1}])}>Thêm dòng</button>
      <button className="primary" disabled={busy}>Lưu đơn</button>
      <button type="button" className="secondary" onClick={onCancel}>Hủy sửa</button>
    </div>
  </form>;
}

function OrderManager({ products, notify }) {
  const [orders, setOrders] = useState([]);
  const [filter, setFilter] = useState('');
  const [editing, setEditing] = useState(null);
  const [expanded, setExpanded] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  async function load() {
    setLoading(true); setError('');
    try { setOrders(await orderService.list(filter ? {status: filter} : {})); }
    catch { setError('Không kết nối được Order Service.'); }
    finally { setLoading(false); }
  }
  useEffect(() => { load(); }, [filter]);
  async function changeStatus(id, status) {
    try { await orderService.changeStatus(id, status); await load(); notify('Đã cập nhật trạng thái'); }
    catch (err) { notify(messageOf(err, 'Không đổi được trạng thái')); }
  }
  async function remove(id) {
    if (!window.confirm('Xóa đơn #' + id + '?')) return;
    try { await orderService.remove(id); await load(); notify('Đã xóa đơn hàng'); }
    catch (err) { notify(messageOf(err, 'Không xóa được đơn hàng')); }
  }
  return <>
    <div className="panel-toolbar">
      <label>Lọc trạng thái<select value={filter} onChange={e => setFilter(e.target.value)}>
        <option value="">Tất cả</option>
        {Object.entries(statusLabels).map(([key, label]) => <option key={key} value={key}>{label}</option>)}
      </select></label>
      <button className="secondary" onClick={load}>Làm mới</button>
    </div>
    {editing && <OrderEditor key={editing.id} order={editing} products={products} notify={notify}
      onCancel={() => setEditing(null)} onSaved={() => { setEditing(null); load(); }}/>}
    {error && <p className="panel-error">{error}</p>}
    {loading && <p>Đang tải đơn hàng...</p>}
    {!loading && !error && !orders.length && <p className="empty">Chưa có đơn hàng phù hợp.</p>}
    <div className="records">{orders.map(order => <article className="record" key={order.id}>
      <div className="record-heading"><strong>Đơn #{order.id}</strong><span className="status-badge">{statusLabels[order.status] || order.status}</span></div>
      <p>{order.customerName} · {order.customerPhone}</p><p>{order.shippingAddress}</p>
      <div className="record-meta">{dateText(order.createdAt)} · <b>{money(order.totalAmount)}</b></div>
      <div className="actions">
        <button className="secondary" onClick={() => setExpanded(expanded === order.id ? null : order.id)}>{expanded === order.id ? 'Ẩn chi tiết' : 'Chi tiết'}</button>
        {order.status === 'PENDING' && <button className="secondary" onClick={() => { setEditing(order); window.scrollTo({top: 0, behavior: 'smooth'}); }}>Sửa</button>}
        {(transitions[order.status] || []).map(status => <button className="secondary" key={status} onClick={() => changeStatus(order.id, status)}>{statusLabels[status]}</button>)}
        {['PENDING', 'CANCELLED'].includes(order.status) && <button className="delete" onClick={() => remove(order.id)}>Xóa</button>}
      </div>
      {expanded === order.id && <ul className="order-items">{order.items.map(i => <li key={i.id}>{i.productName} × {i.quantity} · {money(i.subtotal)}</li>)}</ul>}
    </article>)}</div>
  </>;
}

function NotificationManager({ notify }) {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  async function load() {
    setLoading(true); setError('');
    try { setRows(await notificationService.list()); }
    catch { setError('Không kết nối được Notification Service.'); }
    finally { setLoading(false); }
  }
  useEffect(() => { load(); }, []);
  return <>
    <div className="panel-toolbar"><span>Thông báo từ đơn hàng qua RabbitMQ</span><button className="secondary" onClick={load}>Làm mới</button></div>
    {error && <p className="panel-error">{error}</p>}
    {loading && <p>Đang tải thông báo...</p>}
    {!loading && !error && !rows.length && <p className="empty">Chưa có thông báo.</p>}
    <div className="records">{rows.map(row => <article className="record" key={row.orderId}>
      <strong>{row.message}</strong><div className="record-meta">{dateText(row.createdAt)}</div>
    </article>)}</div>
  </>;
}

function Dashboard({ products, categories, brands }) {
  const [orderCount, setOrderCount] = useState(null);
  useEffect(() => { orderService.list().then(rows => setOrderCount(rows.length)).catch(() => setOrderCount('—')); }, []);
  const stats = [['Sản phẩm', products.length], ['Loại hàng', categories.length], ['Thương hiệu', brands.length], ['Đơn hàng', orderCount ?? '…']];
  return <div className="dashboard-grid">{stats.map(([label, value]) => <div className="record" key={label}>
    <span className="eyebrow">{label}</span><h2>{value}</h2></div>)}</div>;
}

export default function AdminPanel(props) {
  const { section } = props;
  const sections = [['dashboard','Tổng quan'], ['products','Sản phẩm'], ['orders','Đơn hàng'], ['categories','Loại hàng'],
    ['brands','Thương hiệu'], ['images','Ảnh sản phẩm'], ['notifications','Thông báo']];
  return <main className="admin">
    <div className="section-title"><div><span className="eyebrow">QUẢN TRỊ CỬA HÀNG</span><h2>Quản lý <i>nghiệp vụ.</i></h2></div></div>
    <nav className="admin-tabs" aria-label="Chức năng quản lý">{sections.map(([key, label]) =>
      <NavLink key={key} to={key === 'dashboard' ? '/admin' : '/admin/' + key} end
        className={({isActive}) => isActive ? 'filter active' : 'filter'}>{label}</NavLink>)}</nav>
    {section === 'dashboard' && <Dashboard {...props}/>}
    {section === 'products' && <ProductManager {...props}/>}
    {section === 'categories' && <ReferenceManager kind="categories" rows={props.categories} {...props}/>}
    {section === 'brands' && <ReferenceManager kind="brands" rows={props.brands} {...props}/>}
    {section === 'images' && <ImageManager products={props.products} notify={props.notify}/>}
    {section === 'orders' && <OrderManager products={props.products} notify={props.notify}/>}
    {section === 'notifications' && <NotificationManager notify={props.notify}/>}
  </main>;
}
