import { CarFront, Menu, X } from 'lucide-react';
import { useState, type ReactNode } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../useAuth';
import { authApi } from '../api';

export function Layout({ children }: { children: ReactNode }) {
  const [open, setOpen] = useState(false);
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    try {
      await authApi.logout();
    } finally {
      logout();
      navigate('/login');
    }
  }

  return (
    <div className="app-shell">
      <header className="site-header">
        <Link className="brand" to="/" aria-label="Wheelo home">
          <span className="brand-mark"><CarFront size={22} /></span>
          <span>Wheelo</span>
        </Link>
        <button className="menu-button" type="button" aria-label="Toggle navigation" onClick={() => setOpen(!open)}>
          {open ? <X /> : <Menu />}
        </button>
        <nav className={open ? 'nav-links open' : 'nav-links'} aria-label="Main navigation">
          <Link to="/" onClick={() => setOpen(false)}>Home</Link>
          <Link to="/new-cars" onClick={() => setOpen(false)}>New cars</Link>
          <Link to="/used-cars" onClick={() => setOpen(false)}>Used cars</Link>
          <Link to="/compare" onClick={() => setOpen(false)}>Compare</Link>
          <Link to="/emi-calculator" onClick={() => setOpen(false)}>EMI</Link>
          <Link to="/ai-assistant" onClick={() => setOpen(false)}>Assistant</Link>
          <Link to="/experiences" onClick={() => setOpen(false)}>Experiences</Link>
          {user ? (
            <>
              {user.roles.includes('DEALER') && <Link to="/dealer/dashboard" onClick={() => setOpen(false)}>Dealer</Link>}
              {user.roles.includes('ADMIN') && <Link to="/admin" onClick={() => setOpen(false)}>Admin</Link>}
              <Link to="/profile" onClick={() => setOpen(false)}>Profile</Link>
              <button className="nav-button" type="button" onClick={handleLogout}>Log out</button>
            </>
          ) : (
            <>
              <Link to="/dealer/register" onClick={() => setOpen(false)}>Sell with us</Link>
              <Link to="/login" onClick={() => setOpen(false)}>Log in</Link>
              <Link className="nav-register" to="/register" onClick={() => setOpen(false)}>Create account</Link>
            </>
          )}
        </nav>
      </header>
      <main>{children}</main>
      <footer className="site-footer">
        <div className="footer-grid">
          <section>
            <h2>About Wheelo</h2>
            <Link to="/new-cars">New cars</Link>
            <Link to="/used-cars">Used cars</Link>
            <Link to="/compare">Compare cars</Link>
            <Link to="/emi-calculator">EMI calculator</Link>
          </section>
          <section>
            <h2>Connect with us</h2>
            <Link to="/enquiry">Feedback</Link>
            <Link to="/enquiry">Contact us</Link>
            <Link to="/dealer/register">Advertise with us</Link>
            <Link to="/dealer/register">Become a partner dealer</Link>
          </section>
          <section>
            <h2>Others</h2>
            <Link to="/used-cars">Pre-owned cars</Link>
            <Link to="/emi-calculator">Car finance</Link>
            <Link to="/compare">Car comparisons</Link>
            <Link to="/ai-assistant">Wheelo assistant</Link>
          </section>
          <section>
            <h2>Experience Wheelo</h2>
            <div className="footer-actions">
              <Link className="footer-action" to="/new-cars">Browse new cars</Link>
              <Link className="footer-action" to="/used-cars">Browse used cars</Link>
            </div>
          </section>
        </div>
        <div className="footer-bottom">
          <div className="brand footer-brand"><span className="brand-mark"><CarFront size={20} /></span><span>Wheelo</span></div>
          <p>© 2026 Wheelo Marketplace</p>
        </div>
      </footer>
    </div>
  );
}
