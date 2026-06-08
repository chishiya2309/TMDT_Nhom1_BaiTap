import { FormEvent, useEffect, useMemo, useState } from 'react';
import {
  BadgeCheck,
  Check,
  CreditCard,
  LogOut,
  PackageCheck,
  ShieldAlert,
  ShoppingBag,
  Sparkles,
  Truck,
  UserPlus,
  WalletCards,
  X
} from 'lucide-react';
import { api } from './api';
import type { Dashboard, Order, PaymentMethod, Product, User } from './types';

const TOKEN_KEY = 'mini-ecommerce-token';

const demoAccounts = [
  { username: 'buyer', label: 'Buyer thường' },
  { username: 'subscriber', label: 'Hội viên freeship' },
  { username: 'newbuyer', label: 'Buyer mới' },
  { username: 'limited', label: 'BNPL thấp' },
  { username: 'admin', label: 'Admin' }
];

const paymentMethods: Array<{ value: PaymentMethod; label: string }> = [
  { value: 'COD', label: 'COD' },
  { value: 'CARD', label: 'Thẻ' },
  { value: 'BNPL', label: 'BNPL' }
];

function formatMoney(value: number) {
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
    maximumFractionDigits: 0
  }).format(value);
}

function originLabel(origin: Product['origin']) {
  return origin === 'INTERNATIONAL' ? 'Quốc tế' : 'Trong nước';
}

function storeTypeLabel(storeType: Product['storeType']) {
  return storeType === 'PREMIUM' ? 'Premium' : 'Freemium';
}

function orderStatusLabel(status: Order['status']) {
  if (status === 'APPROVED') return 'Đã duyệt';
  if (status === 'CANCELLED') return 'Đã hủy';
  return 'Chờ duyệt';
}

function computePreview(user: User, product: Product, paymentMethod: PaymentMethod) {
  const importTax = product.origin === 'INTERNATIONAL' ? Math.round(product.price * 0.1) : 0;
  const shippingFee = user.hasShippingSubscription ? 0 : 30000;
  const subtotal = product.price + importTax + shippingFee;
  const bnplFee = paymentMethod === 'BNPL' ? Math.round(subtotal * 0.03) : 0;
  return {
    importTax,
    shippingFee,
    bnplFee,
    total: subtotal + bnplFee,
    deliveryDays: product.origin === 'INTERNATIONAL' ? 10 : 2
  };
}

export default function App() {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [user, setUser] = useState<User | null>(null);
  const [products, setProducts] = useState<Product[]>([]);
  const [loadingUser, setLoadingUser] = useState(Boolean(token));
  const [error, setError] = useState('');

  useEffect(() => {
    api.products()
      .then(setProducts)
      .catch((err) => setError(err.message));
  }, []);

  useEffect(() => {
    if (!token) {
      setLoadingUser(false);
      return;
    }

    setLoadingUser(true);
    api.me(token)
      .then(setUser)
      .catch(() => {
        localStorage.removeItem(TOKEN_KEY);
        setToken(null);
        setUser(null);
      })
      .finally(() => setLoadingUser(false));
  }, [token]);

  function handleAuth(nextToken: string, nextUser: User) {
    localStorage.setItem(TOKEN_KEY, nextToken);
    setToken(nextToken);
    setUser(nextUser);
    setError('');
  }

  function logout() {
    localStorage.removeItem(TOKEN_KEY);
    setToken(null);
    setUser(null);
  }

  if (loadingUser) {
    return <main className="shell centered">Đang tải...</main>;
  }

  return (
    <main className="shell">
      {error && <div className="toast error">{error}</div>}
      {!user || !token ? (
        <AuthPanel onAuth={handleAuth} products={products.slice(0, 3)} />
      ) : user.role === 'ADMIN' ? (
        <AdminView token={token} user={user} onLogout={logout} />
      ) : (
        <BuyerView token={token} user={user} products={products} onLogout={logout} />
      )}
    </main>
  );
}

function AuthPanel({ onAuth, products }: { onAuth: (token: string, user: User) => void; products: Product[] }) {
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [username, setUsername] = useState('buyer');
  const [password, setPassword] = useState('password123');
  const [name, setName] = useState('Người mua mới');
  const [hasShippingSubscription, setHasShippingSubscription] = useState(false);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSubmitting(true);
    setError('');

    try {
      const response = mode === 'login'
        ? await api.login(username, password)
        : await api.register(username, password, name, hasShippingSubscription);
      onAuth(response.token, response.user);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể đăng nhập');
    } finally {
      setSubmitting(false);
    }
  }

  function useDemo(usernameValue: string) {
    setMode('login');
    setUsername(usernameValue);
    setPassword('password123');
  }

  return (
    <section className="auth-layout">
      <div className="auth-panel">
        <div className="brand-row">
          <div className="brand-mark">
            <ShoppingBag size={24} />
          </div>
          <div>
            <h1>Mini TMĐT</h1>
            <p>Spring Boot + React + MongoDB</p>
          </div>
        </div>

        <div className="segmented">
          <button className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')} type="button">
            <WalletCards size={16} />
            Đăng nhập
          </button>
          <button className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')} type="button">
            <UserPlus size={16} />
            Đăng ký
          </button>
        </div>

        <form onSubmit={submit} className="form-stack">
          <label>
            Tài khoản
            <input value={username} onChange={(event) => setUsername(event.target.value)} />
          </label>
          <label>
            Mật khẩu
            <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} />
          </label>
          {mode === 'register' && (
            <>
              <label>
                Tên hiển thị
                <input value={name} onChange={(event) => setName(event.target.value)} />
              </label>
              <label className="check-row">
                <input
                  type="checkbox"
                  checked={hasShippingSubscription}
                  onChange={(event) => setHasShippingSubscription(event.target.checked)}
                />
                Có gói freeship
              </label>
            </>
          )}
          {error && <div className="inline-error">{error}</div>}
          <button className="primary-button" disabled={submitting} type="submit">
            <BadgeCheck size={18} />
            {submitting ? 'Đang xử lý' : mode === 'login' ? 'Vào hệ thống' : 'Tạo tài khoản'}
          </button>
        </form>

        <div className="demo-grid">
          {demoAccounts.map((account) => (
            <button type="button" key={account.username} onClick={() => useDemo(account.username)}>
              {account.label}
            </button>
          ))}
        </div>
      </div>

      <div className="preview-strip">
        {products.map((product) => (
          <article className="preview-product" key={product.id}>
            <img src={product.imageUrl} alt={product.name} />
            <div>
              <strong>{product.name}</strong>
              <span>{formatMoney(product.price)}</span>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}

function BuyerView({
  token,
  user,
  products,
  onLogout
}: {
  token: string;
  user: User;
  products: Product[];
  onLogout: () => void;
}) {
  const [selectedId, setSelectedId] = useState<string | null>(products[0]?.id ?? null);
  const [recommendations, setRecommendations] = useState<Product[]>([]);
  const [checkoutProduct, setCheckoutProduct] = useState<Product | null>(null);
  const [paymentMethod, setPaymentMethod] = useState<PaymentMethod>('COD');
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => {
    if (!selectedId && products.length > 0) {
      setSelectedId(products[0].id);
    }
  }, [products, selectedId]);

  useEffect(() => {
    if (!selectedId) return;
    api.recommendations(selectedId)
      .then(setRecommendations)
      .catch((err) => setError(err.message));
  }, [selectedId]);

  const selectedProduct = useMemo(
    () => products.find((product) => product.id === selectedId) ?? null,
    [products, selectedId]
  );

  const checkoutPreview = checkoutProduct ? computePreview(user, checkoutProduct, paymentMethod) : null;

  async function submitOrder() {
    if (!checkoutProduct) return;
    setSubmitting(true);
    setError('');
    setOrder(null);
    try {
      const response = await api.buyNow(token, checkoutProduct.id, paymentMethod);
      setOrder(response);
      setCheckoutProduct(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không thể tạo đơn');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section className="app-layout">
      <TopBar user={user} onLogout={onLogout} />

      {error && <div className="toast error">{error}</div>}
      {order && (
        <div className="toast success">
          Đơn {order.productName} đã tạo: {formatMoney(order.totalAmount)} · {orderStatusLabel(order.status)}
        </div>
      )}

      <div className="buyer-grid">
        <section className="feed-column">
          <div className="section-heading">
            <div>
              <h2>Sản phẩm</h2>
              <p>{user.hasShippingSubscription ? 'Hội viên freeship' : 'Phí ship 30.000đ/đơn'}</p>
            </div>
            <Sparkles size={22} />
          </div>

          <div className="product-feed">
            {products.map((product) => (
              <article
                className={`product-card ${selectedId === product.id ? 'selected' : ''}`}
                key={product.id}
                onClick={() => setSelectedId(product.id)}
              >
                <img src={product.imageUrl} alt={product.name} />
                <div className="product-body">
                  <div className="pill-row">
                    <span>{product.category}</span>
                    <span>{originLabel(product.origin)}</span>
                  </div>
                  <h3>{product.name}</h3>
                  <p>{product.sellerName} · {storeTypeLabel(product.storeType)}</p>
                  <div className="card-actions">
                    <strong>{formatMoney(product.price)}</strong>
                    <button
                      type="button"
                      className="buy-button"
                      onClick={(event) => {
                        event.stopPropagation();
                        setCheckoutProduct(product);
                        setPaymentMethod('COD');
                      }}
                    >
                      <ShoppingBag size={17} />
                      Mua ngay
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        </section>

        <aside className="side-panel">
          <div className="section-heading compact">
            <div>
              <h2>Tương tự</h2>
              <p>{selectedProduct?.name ?? 'Chọn sản phẩm'}</p>
            </div>
          </div>
          <div className="recommendation-list">
            {recommendations.map((product) => (
              <button className="recommendation" key={product.id} onClick={() => setSelectedId(product.id)}>
                <img src={product.imageUrl} alt={product.name} />
                <span>{product.name}</span>
                <strong>{formatMoney(product.price)}</strong>
              </button>
            ))}
            {recommendations.length === 0 && <p className="muted">Chưa có sản phẩm tương tự.</p>}
          </div>
        </aside>
      </div>

      {checkoutProduct && checkoutPreview && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="checkout-panel">
            <div className="modal-header">
              <div>
                <h2>Thanh toán</h2>
                <p>{checkoutProduct.name}</p>
              </div>
              <button className="icon-button" type="button" onClick={() => setCheckoutProduct(null)} title="Đóng">
                <X size={20} />
              </button>
            </div>

            <div className="payment-options">
              {paymentMethods.map((method) => (
                <button
                  type="button"
                  key={method.value}
                  className={paymentMethod === method.value ? 'active' : ''}
                  onClick={() => setPaymentMethod(method.value)}
                >
                  {method.value === 'BNPL' ? <WalletCards size={18} /> : <CreditCard size={18} />}
                  {method.label}
                </button>
              ))}
            </div>

            <div className="price-lines">
              <span>Giá gốc</span>
              <strong>{formatMoney(checkoutProduct.price)}</strong>
              <span>Thuế nhập khẩu</span>
              <strong>{formatMoney(checkoutPreview.importTax)}</strong>
              <span>Vận chuyển</span>
              <strong>{formatMoney(checkoutPreview.shippingFee)}</strong>
              <span>Phụ phí BNPL 3%</span>
              <strong>{formatMoney(checkoutPreview.bnplFee)}</strong>
              <span>Dự kiến giao</span>
              <strong>{checkoutPreview.deliveryDays} ngày</strong>
            </div>

            <div className="checkout-total">
              <span>Tổng thanh toán</span>
              <strong>{formatMoney(checkoutPreview.total)}</strong>
            </div>

            <button className="primary-button" type="button" onClick={submitOrder} disabled={submitting}>
              <PackageCheck size={18} />
              {submitting ? 'Đang tạo đơn' : 'Xác nhận mua'}
            </button>
          </div>
        </div>
      )}
    </section>
  );
}

function AdminView({ token, user, onLogout }: { token: string; user: User; onLogout: () => void }) {
  const [dashboard, setDashboard] = useState<Dashboard | null>(null);
  const [orders, setOrders] = useState<Order[]>([]);
  const [error, setError] = useState('');

  async function loadAdminData() {
    try {
      const [dashboardResponse, fraudResponse] = await Promise.all([
        api.dashboard(token),
        api.fraudOrders(token)
      ]);
      setDashboard(dashboardResponse);
      setOrders(fraudResponse);
      setError('');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không tải được dashboard');
    }
  }

  useEffect(() => {
    loadAdminData();
  }, []);

  async function handleOrder(orderId: string, action: 'approve' | 'cancel') {
    try {
      if (action === 'approve') {
        await api.approveOrder(token, orderId);
      } else {
        await api.cancelOrder(token, orderId);
      }
      await loadAdminData();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Không cập nhật được đơn');
    }
  }

  return (
    <section className="app-layout">
      <TopBar user={user} onLogout={onLogout} />
      {error && <div className="toast error">{error}</div>}

      <div className="admin-grid">
        <article className="metric">
          <ShoppingBag size={24} />
          <span>Hoa hồng</span>
          <strong>{formatMoney(dashboard?.totalCommission ?? 0)}</strong>
        </article>
        <article className="metric">
          <WalletCards size={24} />
          <span>Lãi BNPL</span>
          <strong>{formatMoney(dashboard?.totalBnplFees ?? 0)}</strong>
        </article>
        <article className="metric warning">
          <ShieldAlert size={24} />
          <span>Đơn gian lận</span>
          <strong>{dashboard?.fraudOrderCount ?? 0}</strong>
        </article>
      </div>

      <section className="fraud-panel">
        <div className="section-heading compact">
          <div>
            <h2>Danh sách gian lận</h2>
            <p>{orders.length} đơn chờ xử lý</p>
          </div>
          <ShieldAlert size={22} />
        </div>

        <div className="order-table">
          {orders.map((order) => (
            <article className="order-row" key={order.id}>
              <div>
                <strong>{order.productName}</strong>
                <span>{order.buyerName} · {order.paymentMethod} · {formatMoney(order.totalAmount)}</span>
              </div>
              <div className="row-actions">
                <button className="approve" type="button" onClick={() => handleOrder(order.id, 'approve')}>
                  <Check size={17} />
                  Duyệt
                </button>
                <button className="cancel" type="button" onClick={() => handleOrder(order.id, 'cancel')}>
                  <X size={17} />
                  Hủy
                </button>
              </div>
            </article>
          ))}
          {orders.length === 0 && <p className="muted">Không có đơn gian lận đang chờ.</p>}
        </div>
      </section>
    </section>
  );
}

function TopBar({ user, onLogout }: { user: User; onLogout: () => void }) {
  return (
    <header className="topbar">
      <div className="brand-row small">
        <div className="brand-mark">
          {user.role === 'ADMIN' ? <ShieldAlert size={21} /> : <ShoppingBag size={21} />}
        </div>
        <div>
          <h1>{user.role === 'ADMIN' ? 'Admin Dashboard' : 'Mini TMĐT'}</h1>
          <p>{user.name} · {user.role}</p>
        </div>
      </div>
      <div className="topbar-actions">
        {user.hasShippingSubscription && (
          <span className="member-badge">
            <Truck size={15} />
            Freeship
          </span>
        )}
        <button className="icon-button" type="button" onClick={onLogout} title="Đăng xuất">
          <LogOut size={20} />
        </button>
      </div>
    </header>
  );
}
