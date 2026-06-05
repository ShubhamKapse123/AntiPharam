import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { Activity, Package, DollarSign, Users } from 'lucide-react';
import styles from './Dashboard.module.scss';
import { catalogService } from '../api/catalogService';
import { orderService } from '../api/orderService';

const StatCard = ({ title, value, icon, trend }: { title: string, value: string, icon: React.ReactNode, trend?: string }) => (
  <div className={`glass-panel ${styles.statCard}`}>
    <div className={styles.statHeader}>
      <h3 className={styles.statTitle}>{title}</h3>
      <div className={styles.iconWrapper}>{icon}</div>
    </div>
    <div className={styles.statValue}>{value}</div>
    {trend && <div className={styles.statTrend}>{trend}</div>}
  </div>
);

const Dashboard = () => {
  // Use React Query to fetch some basic stats
  const { data: drugs } = useQuery({
    queryKey: ['drugs', 0, 1],
    queryFn: () => catalogService.getDrugs(0, 1)
  });

  const { data: orders } = useQuery({
    queryKey: ['orders'],
    queryFn: () => orderService.getOrders()
  });

  const totalRevenue = orders?.reduce((sum, order) => sum + (order.totalAmount || 0), 0) || 0;

  return (
    <div className="animate-fade-in">
      <div className={styles.header}>
        <h1 className="text-gradient">Platform Overview</h1>
        <p>Welcome to the AntiPharma Enterprise Dashboard.</p>
      </div>

      <div className={styles.statsGrid}>
        <StatCard 
          title="Total Orders" 
          value={orders?.length.toString() || '0'} 
          icon={<ShoppingCart size={24} />} 
          trend="+12% from last month"
        />
        <StatCard 
          title="Revenue" 
          value={`$${totalRevenue.toLocaleString()}`} 
          icon={<DollarSign size={24} />} 
          trend="+8.5% from last month"
        />
        <StatCard 
          title="Active Drugs" 
          value={drugs?.totalElements.toString() || '0'} 
          icon={<Pill size={24} />} 
        />
        <StatCard 
          title="System Health" 
          value="100%" 
          icon={<Activity size={24} />} 
          trend="All services operational"
        />
      </div>

      <div className={styles.contentGrid}>
        <div className={`glass-panel ${styles.recentOrders}`}>
          <h3>Recent Orders</h3>
          <table className={styles.table}>
            <thead>
              <tr>
                <th>Order ID</th>
                <th>Patient</th>
                <th>Status</th>
                <th>Total</th>
              </tr>
            </thead>
            <tbody>
              {orders?.slice(0, 5).map(order => (
                <tr key={order.id}>
                  <td>{order.orderNo}</td>
                  <td>{order.patientId}</td>
                  <td>
                    <span className={`${styles.badge} ${styles['badge-' + order.status.toLowerCase()]}`}>
                      {order.status}
                    </span>
                  </td>
                  <td>${order.totalAmount}</td>
                </tr>
              ))}
              {(!orders || orders.length === 0) && (
                <tr>
                  <td colSpan={4} className="text-center text-muted">No recent orders found.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
        
        <div className={`glass-panel ${styles.systemLogs}`}>
          <h3>Saga Event Log</h3>
          <div className={styles.logList}>
            <div className={styles.logItem}>
              <div className={styles.logDot + ' ' + styles.bgSuccess}></div>
              <div className={styles.logContent}>
                <span className={styles.logMsg}>Order #ORD-123 Payment Completed</span>
                <span className={styles.logTime}>Just now</span>
              </div>
            </div>
            <div className={styles.logItem}>
              <div className={styles.logDot + ' ' + styles.bgSuccess}></div>
              <div className={styles.logContent}>
                <span className={styles.logMsg}>Inventory Reserved (Batch X1)</span>
                <span className={styles.logTime}>2 mins ago</span>
              </div>
            </div>
            <div className={styles.logItem}>
              <div className={styles.logDot + ' ' + styles.bgWarning}></div>
              <div className={styles.logContent}>
                <span className={styles.logMsg}>Drug Sync Triggered (Fugu API)</span>
                <span className={styles.logTime}>1 hour ago</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

// Also adding icons missing from import above
import { ShoppingCart, Pill } from 'lucide-react';

export default Dashboard;
