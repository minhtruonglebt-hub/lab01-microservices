import { Link, NavLink, Outlet } from 'react-router-dom';

export function Brand() {
  return <Link className="brand" to="/"><span className="brandball">✳</span>
    <span>SÂN CỎ<span className="lime">SPORT</span><small>GEAR UP. PLAY ON.</small></span></Link>;
}

export function Footer() {
  return <footer><Brand/><span>ĐỒ THỂ THAO CHO NGƯỜI SỐNG CÙNG TRẬN ĐẤU.</span><span>© 2026 SÂN CỎ SPORT</span></footer>;
}

export default function ClientLayout({ cartCount }) {
  return <><header className="top"><Brand/><nav>
    <NavLink to="/" end>Trang chủ</NavLink><NavLink to="/products">Sản phẩm</NavLink>
    <NavLink to="/admin">Quản lý</NavLink>
  </nav><Link className="cartpill" to="/cart">Giỏ hàng <b>{cartCount}</b></Link></header>
  <Outlet/><Footer/></>;
}
