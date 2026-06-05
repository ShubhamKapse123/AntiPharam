import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Pill, Activity, ShieldCheck } from 'lucide-react';
import { authService } from '../api/authService';
import { useAuthStore } from '../store/authStore';
import styles from './Login.module.scss';

const Login = () => {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  
  const navigate = useNavigate();
  const setAuth = useAuthStore((state) => state.setAuth);

  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsLoading(true);
    setError('');
    
    try {
      const data = await authService.login({ username, password });
      setAuth(data.user, data.accessToken);
      navigate('/dashboard');
    } catch (err: any) {
      setError(err.response?.data?.message || 'Invalid credentials');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className={styles.loginContainer}>
      <div className={styles.brandSection}>
        <div className={styles.brandLogo}>
          <Activity size={48} className={styles.iconPrimary} />
          <Pill size={48} className={styles.iconSecondary} />
        </div>
        <h1 className="text-gradient">AntiPharma</h1>
        <p>Enterprise Pharmaceutical Management</p>
        
        <div className={styles.features}>
          <div className={styles.featureItem}>
            <ShieldCheck size={24} /> <span>Secure Access</span>
          </div>
        </div>
      </div>

      <div className={styles.formSection}>
        <div className="glass-panel animate-fade-in">
          <h2>Welcome Back</h2>
          <p className={styles.subtitle}>Please enter your credentials</p>

          {error && <div className={styles.errorMessage}>{error}</div>}

          <form onSubmit={handleLogin}>
            <div className={styles.inputGroup}>
              <label htmlFor="username">Username</label>
              <input 
                id="username"
                type="text" 
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
                placeholder="admin / patient123"
              />
            </div>

            <div className={styles.inputGroup}>
              <label htmlFor="password">Password</label>
              <input 
                id="password"
                type="password" 
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                placeholder="••••••••"
              />
            </div>

            <button type="submit" disabled={isLoading} className={styles.loginBtn}>
              {isLoading ? 'Authenticating...' : 'Sign In'}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
};

export default Login;
