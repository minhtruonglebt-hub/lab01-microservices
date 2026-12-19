import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate, useParams } from 'react-router-dom';
import { catalogService } from '../services/catalogService';
import { orderService } from '../services/orderService';

export const money = n => new Intl.NumberFormat('vi-VN', {style:'currency', currency:'VND'}).format(n || 0);
const icons = ['⚽','👟','👕','🧤','🎒','🏆'];

function ProductCard({ product, index, add }) {
  return <article className="card">
    <Link className="product-image" to={'/products/' + product.id}>
      <span className="product-icon">{icons[index % icons.length]}</span>
      <span className="stock">{product.quantity > 0 ? 'CÒN HÀNG' : 'HẾT HÀNG'}</span>
      <span className="image-num">#{product.id}</span>
    </Link>
    <div className="product-info"><div className="product-meta">{product.brandName || 'SÂN CỎ'}</div>
      <h3><Link to={'/products/' + product.id}>{product.name}</Link></h3>
      <div className="buy-row"><b>{money(product.price)}</b>
        <button disabled={!product.quantity || !product.active} onClick={() => add(product)} aria-label={'Thêm ' + product.name + ' vào giỏ'}>+</button>
      </div>
    </div>
  </article>;
}

export function HomePage({ products, add }) {
  return <main><section className="hero"><div className="hero-copy">
    <div className="eyebrow">● BẮT NHỊP TRẬN ĐẤU</div><h1>Chơi hết mình.<br/><i>Mặc đúng chất.</i></h1>
    <p>Đồ thể thao chuẩn sân cỏ cho những người không ngừng tiến lên.</p>
    <Link className="primary" to="/products">KHÁM PHÁ SẢN PHẨM <span>↗</span></Link>
    <div className="stats"><div><b>100%</b><small>CHÍNH HÃNG</small></div><div><b>24h</b><small>GIAO HÀNG</small></div><div><b>30 ngày</b><small>ĐỔI TRẢ</small></div></div>
  </div><div className="hero-art"><div className="orbit"/><div className="hero-ball">⚽</div>
    <span className="sticker">PLAY<br/>YOUR<br/><b>GAME.</b></span><span className="hero-tag">EST. 2024<br/>VIETNAM</span></div></section>
  <section className="ticker"><span>⚽ FOOTBALL CULTURE</span><i>✳</i><span>⚡ PLAY WITH PURPOSE</span><i>✳</i><span>🏁 BUILT FOR THE GAME</span></section>
  <section className="catalog"><div className="section-title"><div><span className="eyebrow">BỘ SƯU TẬP</span><h2>Sản phẩm <i>nổi bật.</i></h2></div>
    <Link className="secondary" to="/products">Xem tất cả</Link></div>
    <div className="grid">{products.filter(p => p.active).slice(0, 4).map((p, i) => <ProductCard key={p.id} product={p} index={i} add={add}/>)}</div>
  </section></main>;
}

export function ProductsPage({ products, categories, add }) {
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState('');
  const visible = products.filter(p => p.active && (!category || String(p.categoryId) === category)
    && p.name.toLowerCase().includes(query.trim().toLowerCase()));
  return <main className="catalog page-content"><div className="section-title"><div><span className="eyebrow">CỬA HÀNG</span><h2>Danh sách <i>sản phẩm.</i></h2></div>
    <span className="count">{visible.length} SẢN PHẨM</span></div>
    <div className="filters"><div className="search"><span>⌕</span><input placeholder="Tìm sản phẩm..." value={query} onChange={e => setQuery(e.target.value)}/></div>
      <button className={!category ? 'filter active' : 'filter'} onClick={() => setCategory('')}>Tất cả</button>
      {categories.map(c => <button key={c.id} className={category === String(c.id) ? 'filter active' : 'filter'} onClick={() => setCategory(String(c.id))}>{c.name}</button>)}
    </div>
    <div className="grid">{visible.map((p, i) => <ProductCard key={p.id} product={p} index={i} add={add}/>)}</div>
    {!visible.length && <p className="empty">Không có sản phẩm phù hợp.</p>}
  </main>;
}

export function ProductDetail({ add }) {
  const { id } = useParams();
  const [product, setProduct] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => {
    let active = true; setProduct(null); setError('');
    catalogService.products.get(id).then(p => { if (active) setProduct(p); })
      .catch(() => { if (active) setError('Không tìm thấy sản phẩm hoặc không kết nối được dịch vụ.'); });
    return () => { active = false; };
  }, [id]);
  return <main className="page-content"><Link className="secondary" to="/products">← Danh sách sản phẩm</Link>
    {error && <p>{error}</p>}{!product && !error && <p>Đang tải...</p>}
    {product && <div className="detail-card"><div className="detail-icon">⚽</div><div>
      <span className="eyebrow">{product.categoryName} · {product.brandName}</span><h1>{product.name}</h1>
      <p>{product.description}</p><p><b>{money(product.price)}</b> · Tồn kho {product.quantity}</p>
      <button className="primary" disabled={!product.active || !product.quantity} onClick={() => add(product)}>Thêm vào giỏ</button>
    </div></div>}
  </main>;
}

export function CartPage({ cart, changeQty, remove, clear, notify }) {
  const [form, setForm] = useState({customerName:'', customerPhone:'', shippingAddress:''});
  const [busy, setBusy] = useState(false);
  const navigate = useNavigate();
  const total = cart.reduce((n, i) => n + i.price * i.qty, 0);
  async function checkout(e) {
    e.preventDefault(); if (!cart.length) return; setBusy(true);
    try {
      const order = await orderService.create({...form, items: cart.map(i => ({productId:i.id, quantity:i.qty}))});
      clear(); navigate('/order-success/' + order.id, {state: {total: order.totalAmount}});
    } catch (err) { notify(typeof err.response?.data?.message === 'string' ? err.response.data.message : 'Đặt hàng thất bại.'); }
    finally { setBusy(false); }
  }
  return <main className="checkout page-content"><div className="section-title"><div><span className="eyebrow">THANH TOÁN</span><h2>Giỏ <i>hàng.</i></h2></div></div>
    <div className="checkout-grid"><div className="cart-items">
      {cart.length ? cart.map(i => <div className="cart-item" key={i.id}><div className="cart-name"><b>{i.name}</b><small>{money(i.price)}</small></div>
        <input aria-label={'Số lượng ' + i.name} type="number" min="1" max={i.quantity} value={i.qty} onChange={e => changeQty(i.id, e.target.value)}/>
        <b>{money(i.price * i.qty)}</b><button onClick={() => remove(i.id)}>×</button>
      </div>) : <p className="empty">Giỏ hàng đang trống. <Link to="/products">Chọn sản phẩm</Link></p>}
      <div className="total"><span>TỔNG CỘNG</span><b>{money(total)}</b></div>
    </div><form className="checkout-form" onSubmit={checkout}><h3>Thông tin nhận hàng</h3>
      <input required maxLength="100" placeholder="Họ và tên" value={form.customerName} onChange={e => setForm({...form, customerName:e.target.value})}/>
      <input required maxLength="20" placeholder="Số điện thoại" value={form.customerPhone} onChange={e => setForm({...form, customerPhone:e.target.value})}/>
      <textarea required maxLength="255" placeholder="Địa chỉ giao hàng" value={form.shippingAddress} onChange={e => setForm({...form, shippingAddress:e.target.value})}/>
      <button className="primary wide" disabled={busy || !cart.length}>{busy ? 'Đang gửi...' : 'Đặt hàng →'}</button>
      <small>Giá và thông tin sản phẩm được xác thực từ máy chủ.</small>
    </form></div>
  </main>;
}

export function OrderSuccess() {
  const { id } = useParams();
  const { state } = useLocation();
  return <main className="page-content"><div className="record"><span className="eyebrow">ĐẶT HÀNG</span>
    <h1>Đặt hàng thành công</h1><p>Mã đơn hàng #{id}</p>
    {state?.total != null && <p>Tổng tiền {money(state.total)}</p>}
    <Link className="primary" to="/products">Tiếp tục mua sắm</Link>
  </div></main>;
}
