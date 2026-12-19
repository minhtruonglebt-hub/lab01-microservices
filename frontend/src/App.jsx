import { useEffect, useState } from 'react';
import { Navigate, Route, Routes, useParams } from 'react-router-dom';
import ClientLayout from './layouts/ClientLayout';
import AdminLayout from './layouts/AdminLayout';
import { HomePage, ProductsPage, ProductDetail, CartPage, OrderSuccess } from './pages/ClientPages';
import AdminPanel from './AdminPanel';
import { catalogService } from './services/catalogService';

const adminSections = ['dashboard', 'products', 'categories', 'brands', 'images', 'orders', 'notifications'];

function AdminRoute(props) {
  const { section = 'dashboard' } = useParams();
  if (!adminSections.includes(section)) return <Navigate to="/admin" replace/>;
  return <AdminPanel {...props} section={section}/>;
}

function App() {
  const [products, setProducts] = useState([]);
  const [categories, setCategories] = useState([]);
  const [brands, setBrands] = useState([]);
  const [notice, setNotice] = useState('');
  const [cart, setCart] = useState(() => {
    try { const saved = JSON.parse(localStorage.getItem('sport-cart') || '[]'); return Array.isArray(saved) ? saved : []; }
    catch { return []; }
  });

  async function loadCatalog() {
    try {
      const [p, c, b] = await Promise.all([
        catalogService.products.list(), catalogService.categories.list(), catalogService.brands.list()
      ]);
      setProducts(p); setCategories(c); setBrands(b);
    } catch { setNotice('Không kết nối được Product Service.'); }
  }
  useEffect(() => { loadCatalog(); }, []);
  useEffect(() => {
    try { localStorage.setItem('sport-cart', JSON.stringify(cart)); } catch { /* Storage may be unavailable. */ }
  }, [cart]);

  function add(product) {
    if (!product.active || product.quantity < 1) { setNotice('Sản phẩm hiện không bán.'); return; }
    const existing = cart.find(i => i.id === product.id);
    if (existing && existing.qty >= product.quantity) { setNotice('Đã đạt số lượng tồn kho.'); return; }
    setCart(items => {
      const found = items.find(i => i.id === product.id);
      return found ? items.map(i => i.id === product.id ? {...i, qty: Math.min(i.qty + 1, product.quantity)} : i)
        : [...items, {...product, qty: 1}];
    });
    setNotice('Đã thêm vào giỏ hàng');
  }
  function changeQty(id, qty) {
    setCart(items => items.map(i => i.id === id ? {...i, qty: Math.max(1, Math.min(Math.floor(Number(qty)) || 1, i.quantity))} : i));
  }
  const adminProps = { products, categories, brands, reloadCatalog: loadCatalog, notify: setNotice };

  return <>
    {notice && <div className="notice" role="status">{notice}<button aria-label="Đóng" onClick={() => setNotice('')}>×</button></div>}
    <Routes>
      <Route element={<ClientLayout cartCount={cart.reduce((n, i) => n + i.qty, 0)}/>}>
        <Route index element={<HomePage products={products} add={add}/>}/>
        <Route path="products" element={<ProductsPage products={products} categories={categories} add={add}/>}/>
        <Route path="products/:id" element={<ProductDetail add={add}/>}/>
        <Route path="cart" element={<CartPage cart={cart} changeQty={changeQty} remove={id => setCart(c => c.filter(i => i.id !== id))}
          clear={() => setCart([])} notify={setNotice}/>}/>
        <Route path="order-success/:id" element={<OrderSuccess/>}/>
      </Route>
      <Route path="admin" element={<AdminLayout/>}>
        <Route index element={<AdminPanel {...adminProps} section="dashboard"/>}/>
        <Route path=":section" element={<AdminRoute {...adminProps}/>}/>
      </Route>
      <Route path="*" element={<main className="page-content"><h1>Không tìm thấy trang</h1><a href="/">Về cửa hàng</a></main>}/>
    </Routes>
  </>;
}

export default App;
