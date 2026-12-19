import { Link, NavLink, Outlet } from 'react-router-dom';
import { Brand, Footer } from './ClientLayout';

export default function AdminLayout() {
  return <><header className="top"><Brand/><nav>
    <NavLink to="/admin" end>Quản trị</NavLink><Link to="/">Về cửa hàng</Link>
  </nav><Link className="cartpill" to="/products">Xem sản phẩm</Link></header>
  <Outlet/><Footer/></>;
}
