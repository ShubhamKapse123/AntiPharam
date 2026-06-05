import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { orderService } from '../api/orderService';
import { ShoppingCart, Eye, Clock, CheckCircle, XCircle } from 'lucide-react';
import styles from './Orders.module.scss';
import { SagaStep } from '../types';

const Orders = () => {
  const { data: orders, isLoading } = useQuery({
    queryKey: ['orders'],
    queryFn: () => orderService.getOrders()
  });

  const [selectedOrderId, setSelectedOrderId] = useState<number | null>(null);

  const { data: sagaSteps, isLoading: isLoadingSaga } = useQuery({
    queryKey: ['sagaSteps', selectedOrderId],
    queryFn: () => selectedOrderId ? orderService.getOrderSagaSteps(selectedOrderId) : Promise.resolve([]),
    enabled: !!selectedOrderId
  });

  return (
    <div className="animate-fade-in">
      <div className={styles.header}>
        <div>
          <h1 className="text-gradient">Order Management</h1>
          <p>Track orders and monitor Saga orchestrator workflow.</p>
        </div>
      </div>

      <div className={styles.layout}>
        <div className={`glass-panel ${styles.ordersList}`}>
          <h3>All Orders</h3>
          {isLoading ? (
            <div className="text-center text-muted" style={{ padding: '2rem' }}>Loading orders...</div>
          ) : (
            <div className={styles.list}>
              {orders?.map(order => (
                <div 
                  key={order.id} 
                  className={`${styles.orderCard} ${selectedOrderId === order.id ? styles.selected : ''}`}
                  onClick={() => setSelectedOrderId(order.id)}
                >
                  <div className={styles.orderHeader}>
                    <span className={styles.orderNo}><ShoppingCart size={14}/> {order.orderNo}</span>
                    <span className={`${styles.badge} ${styles['badge-' + order.status.toLowerCase()]}`}>
                      {order.status}
                    </span>
                  </div>
                  <div className={styles.orderDetails}>
                    <span>Patient: {order.patientId}</span>
                    <span className={styles.amount}>${order.totalAmount}</span>
                  </div>
                </div>
              ))}
              {(!orders || orders.length === 0) && (
                <div className="text-center text-muted" style={{ padding: '2rem' }}>No orders found.</div>
              )}
            </div>
          )}
        </div>

        <div className={`glass-panel ${styles.sagaMonitor}`}>
          <h3>Saga Execution Monitor</h3>
          {!selectedOrderId ? (
            <div className={styles.emptyState}>
              <Eye size={48} className={styles.emptyIcon} />
              <p>Select an order to view its saga execution steps</p>
            </div>
          ) : isLoadingSaga ? (
             <div className="text-center text-muted" style={{ padding: '2rem' }}>Loading saga steps...</div>
          ) : (
            <div className={styles.timeline}>
              {sagaSteps?.map((step, index) => (
                <div key={step.id} className={styles.timelineItem}>
                  <div className={styles.timelineConnector}>
                    <div className={`${styles.timelineDot} ${styles['dot-' + step.status.toLowerCase()]}`}>
                      {step.status === 'COMPLETED' ? <CheckCircle size={14} /> : 
                       step.status === 'FAILED' ? <XCircle size={14} /> : 
                       <Clock size={14} />}
                    </div>
                    {index < sagaSteps.length - 1 && <div className={styles.timelineLine}></div>}
                  </div>
                  <div className={styles.timelineContent}>
                    <div className={styles.stepHeader}>
                      <h4>{step.stepName}</h4>
                      <span className={`${styles.stepBadge} ${styles['badge-' + step.status.toLowerCase()]}`}>
                        {step.status}
                      </span>
                    </div>
                    <div className={styles.stepDetails}>
                      <span>Started: {new Date(step.startedAt).toLocaleString()}</span>
                      {step.completedAt && <span>Completed: {new Date(step.completedAt).toLocaleString()}</span>}
                    </div>
                    {step.errorMessage && (
                      <div className={styles.errorMessage}>{step.errorMessage}</div>
                    )}
                  </div>
                </div>
              ))}
              {(!sagaSteps || sagaSteps.length === 0) && (
                <div className="text-center text-muted">No saga steps recorded for this order.</div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default Orders;
