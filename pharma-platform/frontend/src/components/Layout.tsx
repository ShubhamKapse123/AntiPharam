import React from 'react';
import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { Pill, LayoutDashboard, ShoppingCart, Bell, LogOut, Moon, Sun, User as UserIcon } from 'lucide-react';
import { useAuthStore } from '../store/authStore';
import { useThemeStore } from '../store/themeStore';
import styles from './Layout.module.scss';

const Layout = () => {
  const navigate = useNavigate();
  const { user, logout } = useAuthStore();
  const { theme, toggleTheme } = useThemeStore();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className={styles.layout}>
      {/* Sidebar */}
      <aside className={styles.sidebar}>
        <div className={styles.brand}>
          <Pill className={styles.brandIcon} />
          <span>AntiPharma</span>
        </div>

        <nav className={styles.nav}>
          <NavLink to="/dashboard" className={({ isActive }) => isActive ? styles.active : ''}>
            <LayoutDashboard size={20} /> Dashboard
          </NavLink>
          <NavLink to="/catalog" className={({ isActive }) => isActive ? styles.active : ''}>
            <Pill size={20} /> Drug Catalog
          </NavLink>
          <NavLink to="/orders" className={({ isActive }) => isActive ? styles.active : ''}>
            <ShoppingCart size={20} /> Orders
          </NavLink>
        </nav>

        <div className={styles.userSection}>
          <div className={styles.userInfo}>
            <UserIcon size={18} />
            <div className={styles.userDetails}>
              <span className={styles.userName}>{user?.username}</span>
              <span className={styles.userRole}>{user?.role}</span>
            </div>
          </div>
          <button className={styles.logoutBtn} onClick={handleLogout}>
            <LogOut size={18} /> Logout
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className={styles.mainContent}>
        {/* Top Header */}
        <header className={styles.header}>
          <div className={styles.pageTitle}>
            {/* Title can be dynamic based on route, simplified for now */}
            <h2>Enterprise Portal</h2>
          </div>
          
          <div className={styles.headerActions}>
            <button className={styles.iconBtn} onClick={toggleTheme} title="Toggle Theme">
              {theme === 'light' ? <Moon size={20} /> : <Sun size={20} />}
            </button>
            <button className={styles.iconBtn} title="Notifications">
              <Bell size={20} />
              <span className={styles.badge}>3</span>
            </button>
          </div>
        </header>

        {/* Page Content */}
        <main className={styles.pageContainer}>
          <Outlet />
        </main>
      </div>
    </div>
  );
};

export default Layout;
